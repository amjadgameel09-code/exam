package com.example.data

import com.example.data.local.AyahDao
import com.example.data.local.AyahEntity
import com.example.data.local.ExamRecordDao
import com.example.data.local.ExamRecordEntity
import com.example.data.prefs.AppSettings
import com.example.data.prefs.SettingsRepository
import com.example.data.sync.QuranSyncService
import com.example.data.sync.SyncProgress
import com.example.domain.ActiveExam
import com.example.domain.DistributionMode
import com.example.domain.SavedAyahSnapshot
import com.example.domain.SavedExamRecord
import com.example.domain.SavedQuestionSnapshot
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class MiqyasRepository(
    private val ayahDao: AyahDao,
    private val examRecordDao: ExamRecordDao,
    private val syncService: QuranSyncService,
    private val settingsRepository: SettingsRepository
) {
    private val moshi: Moshi = Moshi.Builder().build()
    private val questionsListType = Types.newParameterizedType(
        List::class.java,
        SavedQuestionSnapshot::class.java
    )
    private val questionsAdapter = moshi.adapter<List<SavedQuestionSnapshot>>(questionsListType)

    val settingsFlow: Flow<AppSettings> = settingsRepository.settingsFlow

    val ayahCountFlow: Flow<Int> = ayahDao.observeAyahCount()

    val savedExamsFlow: Flow<List<SavedExamRecord>> = examRecordDao.observeAllRecords().map { entities ->
        entities.map { entity -> entity.toDomain() }
    }

    suspend fun getStoredAyahCount(): Int = ayahDao.getAyahCount()

    suspend fun loadAllAyahsFromLocalDb(): List<AyahEntity> = ayahDao.getAllAyahsOrdered()

    fun syncFullQuran(): Flow<SyncProgress> = syncService.syncFullQuran()

    suspend fun saveExamAttempt(
        exam: ActiveExam,
        elapsedSeconds: Int
    ): Long {
        val snapshots = exam.questions.map { q ->
            SavedQuestionSnapshot(
                questionNumber = q.questionNumber,
                assignedJuz = q.assignedJuz,
                startSurahName = q.startAyah.surahName,
                startAyahNumber = q.startAyah.ayahNumber,
                startPage = q.startAyah.page,
                startText = q.startAyah.text,
                endSurahName = q.endAyah.surahName,
                endAyahNumber = q.endAyah.ayahNumber,
                endPage = q.endAyah.page,
                endText = q.endAyah.text,
                actualLines = q.actualLines,
                isCompleted = q.isCompleted,
                passageAyahs = q.passageAyahs.map { a ->
                    SavedAyahSnapshot(
                        surahNumber = a.surahNumber,
                        surahName = a.surahName,
                        ayahNumber = a.ayahNumber,
                        juz = a.juz,
                        page = a.page,
                        text = a.text
                    )
                }
            )
        }

        val entity = ExamRecordEntity(
            studentName = exam.studentName.ifBlank { "طالب بدون اسم" },
            timestamp = System.currentTimeMillis(),
            selectedJuzCsv = exam.selectedJuz.sorted().joinToString(","),
            modelLabel = exam.modelLabel,
            linesPerQuestion = exam.linesPerQuestion,
            distributionMode = exam.distributionMode.name,
            questionsJson = questionsAdapter.toJson(snapshots),
            durationMinutes = exam.durationMinutes,
            elapsedSeconds = elapsedSeconds,
            completedCount = exam.completedCount
        )
        return examRecordDao.insertRecord(entity)
    }

    suspend fun deleteExamRecord(id: Long) {
        examRecordDao.deleteById(id)
    }

    suspend fun setDarkMode(enabled: Boolean) = settingsRepository.setDarkMode(enabled)
    suspend fun setColorTheme(theme: com.example.ui.theme.AppColorTheme) = settingsRepository.setColorTheme(theme)
    suspend fun setQuranFontSizeSp(value: Float) = settingsRepository.setQuranFontSizeSp(value)
    suspend fun setDefaultTimerMinutes(minutes: Int) = settingsRepository.setDefaultTimerMinutes(minutes)
    suspend fun setSoundEnabled(enabled: Boolean) = settingsRepository.setSoundEnabled(enabled)

    private fun ExamRecordEntity.toDomain(): SavedExamRecord {
        val parsedQuestions = runCatching {
            questionsAdapter.fromJson(questionsJson).orEmpty()
        }.getOrDefault(emptyList())
        val juzList = selectedJuzCsv
            .split(",")
            .mapNotNull { it.trim().toIntOrNull() }
            .sorted()
        val mode = runCatching { DistributionMode.valueOf(distributionMode) }
            .getOrDefault(DistributionMode.BALANCED)
        return SavedExamRecord(
            id = id,
            studentName = studentName,
            timestamp = timestamp,
            selectedJuz = juzList,
            modelLabel = modelLabel,
            linesPerQuestion = linesPerQuestion,
            distributionMode = mode,
            durationMinutes = durationMinutes,
            elapsedSeconds = elapsedSeconds,
            completedCount = completedCount,
            questions = parsedQuestions
        )
    }
}
