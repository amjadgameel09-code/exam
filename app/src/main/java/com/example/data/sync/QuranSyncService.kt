package com.example.data.sync

import com.example.data.local.AyahDao
import com.example.data.local.AyahEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.util.concurrent.TimeUnit
import kotlin.math.max

enum class SyncStage {
    DOWNLOADING,
    PARSING,
    SAVING,
    COMPLETED
}

data class SyncProgress(
    val stage: SyncStage,
    val progress: Float,
    val detailText: String,
    val savedCount: Int = 0
)

class QuranSyncService(
    private val ayahDao: AyahDao,
    private val httpClient: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(25, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()
) {
    companion object {
        const val QURAN_API_URL = "https://api.alquran.cloud/v1/quran/quran-uthmani"
        const val EXPECTED_TOTAL_AYAHS = 6236
        private const val ESTIMATED_PAYLOAD_BYTES = 2_150_000L
        private const val BASMALAH_PREFIX = "بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ"
    }

    fun syncFullQuran(): Flow<SyncProgress> = flow {
        emit(
            SyncProgress(
                stage = SyncStage.DOWNLOADING,
                progress = 0.03f,
                detailText = "جاري الاتصال بخادم المصحف الموثق..."
            )
        )

        val request = Request.Builder()
            .url(QURAN_API_URL)
            .header("Accept", "application/json")
            .build()

        val jsonText = httpClient.newCall(request).execute().use { response ->
            if (!response.isSuccessful) {
                throw IOException("HTTP ${response.code}: فشل تحميل بيانات المصحف")
            }
            val body = response.body ?: throw IOException("استجابة فارغة من الخادم")
            val contentLength = body.contentLength().takeIf { it > 0 } ?: ESTIMATED_PAYLOAD_BYTES
            val output = ByteArrayOutputStream()
            val buffer = ByteArray(16 * 1024)
            var totalRead = 0L
            var lastEmitted = 0.03f

            body.byteStream().use { input ->
                while (true) {
                    val read = input.read(buffer)
                    if (read == -1) break
                    output.write(buffer, 0, read)
                    totalRead += read
                    val downloadFraction = (totalRead.toFloat() / contentLength.toFloat()).coerceIn(0f, 1f)
                    val mappedProgress = 0.05f + downloadFraction * 0.50f
                    if (mappedProgress - lastEmitted >= 0.03f) {
                        lastEmitted = mappedProgress
                        val kb = totalRead / 1024
                        emit(
                            SyncProgress(
                                stage = SyncStage.DOWNLOADING,
                                progress = mappedProgress,
                                detailText = "جاري تحميل المصحف الشريف (${kb} كيلوبايت)..."
                            )
                        )
                    }
                }
            }
            output.toString(Charsets.UTF_8.name())
        }

        emit(
            SyncProgress(
                stage = SyncStage.PARSING,
                progress = 0.60f,
                detailText = "جاري تحليل 114 سورة و6,236 آية وحساب أسطر المصحف..."
            )
        )

        val entities = parseAndComputeMushafLines(jsonText)
        if (entities.size < 6000) {
            throw IOException("بيانات المصحف غير مكتملة (${entities.size} آية)")
        }

        emit(
            SyncProgress(
                stage = SyncStage.SAVING,
                progress = 0.84f,
                detailText = "جاري حفظ ${entities.size} آية في قاعدة البيانات المحلية..."
            )
        )

        ayahDao.replaceAllAyahs(entities)

        emit(
            SyncProgress(
                stage = SyncStage.COMPLETED,
                progress = 1.0f,
                detailText = "تم حفظ المصحف الكامل بنجاح",
                savedCount = entities.size
            )
        )
    }.flowOn(Dispatchers.IO)

    internal fun parseAndComputeMushafLines(rawJson: String): List<AyahEntity> {
        val root = JSONObject(rawJson)
        val dataObj = root.getJSONObject("data")
        val surahsArray = dataObj.getJSONArray("surahs")

        data class RawAyah(
            val globalNumber: Int,
            val surahNumber: Int,
            val surahName: String,
            val ayahNumber: Int,
            val juz: Int,
            val page: Int,
            val text: String,
            val charWeight: Int
        )

        val rawAyahs = ArrayList<RawAyah>(EXPECTED_TOTAL_AYAHS)

        for (s in 0 until surahsArray.length()) {
            val surahObj = surahsArray.getJSONObject(s)
            val surahNumber = surahObj.getInt("number")
            val surahName = surahObj.getString("name").trim()
            val ayahsArray = surahObj.getJSONArray("ayahs")

            for (a in 0 until ayahsArray.length()) {
                val ayahObj = ayahsArray.getJSONObject(a)
                val globalNumber = ayahObj.getInt("number")
                val ayahNumber = ayahObj.getInt("numberInSurah")
                val juz = ayahObj.getInt("juz")
                val page = ayahObj.getInt("page")
                val rawText = ayahObj.getString("text").trim()

                // Strip prepended Basmalah from ayah 1 of surahs 2..114 (except 9) for clean text & accurate line weight
                val displayText = if (surahNumber != 1 && surahNumber != 9 && ayahNumber == 1) {
                    stripLeadingBasmalah(rawText)
                } else {
                    rawText
                }

                // Weight characters excluding combining diacritics so visual width matches Madinah Mushaf lines closely
                val baseChars = countBaseGlyphs(displayText)
                val charWeight = max(4, baseChars + 2) // +2 for verse end marker ﴿١﴾

                rawAyahs.add(
                    RawAyah(
                        globalNumber = globalNumber,
                        surahNumber = surahNumber,
                        surahName = surahName,
                        ayahNumber = ayahNumber,
                        juz = juz,
                        page = page,
                        text = displayText,
                        charWeight = charWeight
                    )
                )
            }
        }

        // Group by Madinah Mushaf page (1..604) to calculate exact proportional line length per ayah
        val pageGroups = rawAyahs.groupBy { it.page }
        val pageMeta = HashMap<Int, Pair<Double, Double>>(pageGroups.size)

        for ((pageNum, ayahsOnPage) in pageGroups) {
            val basePageLines = if (pageNum == 1 || pageNum == 2) 7.0 else 15.0
            val surahHeadersLines = if (pageNum == 1 || pageNum == 2) {
                0.0
            } else {
                ayahsOnPage
                    .filter { it.ayahNumber == 1 }
                    .sumOf { if (it.surahNumber == 9) 1.0 else 2.0 }
            }
            val availableLines = max(3.0, basePageLines - surahHeadersLines)
            val totalWeight = ayahsOnPage.sumOf { it.charWeight }.toDouble().coerceAtLeast(1.0)
            pageMeta[pageNum] = availableLines to totalWeight
        }

        return rawAyahs.map { raw ->
            val (availableLines, totalWeight) = pageMeta[raw.page] ?: (15.0 to 1.0)
            val estimatedLines = (raw.charWeight.toDouble() / totalWeight) * availableLines
            AyahEntity(
                globalNumber = raw.globalNumber,
                surahNumber = raw.surahNumber,
                surahName = raw.surahName,
                ayahNumber = raw.ayahNumber,
                juz = raw.juz,
                page = raw.page,
                text = raw.text,
                estimatedLines = estimatedLines
            )
        }
    }

    private fun stripLeadingBasmalah(text: String): String {
        val trimmed = text.trim()
        if (trimmed.startsWith(BASMALAH_PREFIX)) {
            val remainder = trimmed.removePrefix(BASMALAH_PREFIX).trim()
            if (remainder.isNotEmpty()) return remainder
        }
        // Fallback match ignoring minor Unicode normalization differences in the first 4 words
        val words = trimmed.split(Regex("\\s+"))
        if (words.size > 4 &&
            stripDiacritics(words[0]).contains("بسم") &&
            stripDiacritics(words[3]).contains("الرحيم")
        ) {
            return words.drop(4).joinToString(" ").trim()
        }
        return trimmed
    }

    private fun stripDiacritics(input: String): String {
        val sb = StringBuilder(input.length)
        for (ch in input) {
            val type = Character.getType(ch)
            if (type != Character.NON_SPACING_MARK.toInt() &&
                type != Character.COMBINING_SPACING_MARK.toInt()
            ) {
                sb.append(ch)
            }
        }
        return sb.toString()
    }

    private fun countBaseGlyphs(input: String): Int {
        var count = 0
        for (ch in input) {
            val type = Character.getType(ch)
            if (type != Character.NON_SPACING_MARK.toInt() &&
                type != Character.COMBINING_SPACING_MARK.toInt()
            ) {
                count++
            }
        }
        return count
    }
}
