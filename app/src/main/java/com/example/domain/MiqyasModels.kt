package com.example.domain

import com.example.data.local.AyahEntity
import com.squareup.moshi.JsonClass
import java.util.Locale
import kotlin.math.roundToInt

enum class DistributionMode {
    BALANCED,
    RANDOM
}

data class ExamQuestion(
    val id: String,
    val questionNumber: Int,
    val assignedJuz: Int,
    val startAyah: AyahEntity,
    val endAyah: AyahEntity,
    val passageAyahs: List<AyahEntity>,
    val actualLines: Double,
    val isPassageExpanded: Boolean = false,
    val isCompleted: Boolean = false
)

data class ActiveExam(
    val studentName: String,
    val selectedJuz: List<Int>,
    val linesPerQuestion: Int,
    val distributionMode: DistributionMode,
    val durationMinutes: Int,
    val modelNumber: Int,
    val modelLabel: String,
    val questions: List<ExamQuestion>,
    val currentQuestionIndex: Int = 0,
    val navigationDirection: Int = 1,
    val isFinished: Boolean = false,
    val isSaved: Boolean = false
) {
    val completedCount: Int get() = questions.count { it.isCompleted }
    val currentQuestion: ExamQuestion? get() = questions.getOrNull(currentQuestionIndex)
}

@JsonClass(generateAdapter = true)
data class SavedAyahSnapshot(
    val surahNumber: Int,
    val surahName: String,
    val ayahNumber: Int,
    val juz: Int,
    val page: Int,
    val text: String
)

@JsonClass(generateAdapter = true)
data class SavedQuestionSnapshot(
    val questionNumber: Int,
    val assignedJuz: Int,
    val startSurahName: String,
    val startAyahNumber: Int,
    val startPage: Int,
    val startText: String,
    val endSurahName: String,
    val endAyahNumber: Int,
    val endPage: Int,
    val endText: String,
    val actualLines: Double,
    val isCompleted: Boolean = false,
    val passageAyahs: List<SavedAyahSnapshot> = emptyList()
)

data class SavedExamRecord(
    val id: Long,
    val studentName: String,
    val timestamp: Long,
    val selectedJuz: List<Int>,
    val modelLabel: String,
    val linesPerQuestion: Int,
    val distributionMode: DistributionMode,
    val durationMinutes: Int,
    val elapsedSeconds: Int,
    val completedCount: Int,
    val questions: List<SavedQuestionSnapshot>
)

object MiqyasFormatting {
    fun formatDecimal(value: Double): String {
        val rounded = (value * 10.0).roundToInt() / 10.0
        return if (rounded % 1.0 == 0.0) {
            rounded.toInt().toString()
        } else {
            String.format(Locale.US, "%.1f", rounded)
        }
    }

    fun formatClock(totalSeconds: Int): String {
        val clamped = totalSeconds.coerceAtLeast(0)
        val minutes = clamped / 60
        val seconds = clamped % 60
        return String.format(Locale.US, "%02d:%02d", minutes, seconds)
    }

    fun formatElapsedLabel(elapsedSeconds: Int): String {
        val clamped = elapsedSeconds.coerceAtLeast(0)
        val mins = clamped / 60
        val secs = clamped % 60
        return when {
            mins == 0 -> "$secs ثانية"
            secs == 0 -> "$mins دقيقة"
            else -> String.format(Locale.US, "%02d:%02d د", mins, secs)
        }
    }

    fun formatJuzSelectionSummary(selectedJuz: List<Int>): String {
        if (selectedJuz.isEmpty()) return "لم يتم الاختيار"
        val sorted = selectedJuz.sorted()
        if (sorted.size == 30) return "كامل المصحف (1–30)"
        if (sorted == listOf(30)) return "جزء عمّ (30)"
        if (sorted == (1..15).toList()) return "النصف الأول (1–15)"
        if (sorted == (16..30).toList()) return "النصف الثاني (16–30)"
        val isContiguous = sorted.last() - sorted.first() + 1 == sorted.size
        return when {
            sorted.size == 1 -> "الجزء ${sorted.first()}"
            sorted.size == 2 -> "الأجزاء: ${sorted[0]}، ${sorted[1]}"
            isContiguous -> "من الجزء ${sorted.first()} إلى ${sorted.last()}"
            sorted.size <= 4 -> "الأجزاء: ${sorted.joinToString("، ")}"
            else -> "${sorted.size} أجزاء (${sorted.take(3).joinToString("، ")}...)"
        }
    }

    fun modelLabelFor(modelNumber: Int): String {
        val letters = listOf("أ", "ب", "ج", "د", "هـ", "و", "ز", "ح", "ط", "ي", "ك", "ل")
        val index = (modelNumber - 1).coerceAtLeast(0)
        return if (index < letters.size) {
            "نموذج ${letters[index]}"
        } else {
            "نموذج $modelNumber"
        }
    }

    fun toArabicIndicNumber(number: Int): String {
        val digits = charArrayOf('٠', '١', '٢', '٣', '٤', '٥', '٦', '٧', '٨', '٩')
        return number.toString().map { ch ->
            if (ch in '0'..'9') digits[ch - '0'] else ch
        }.joinToString("")
    }

    fun cleanVersePreview(text: String, maxWords: Int = 11): String {
        val words = text.trim().split(Regex("\\s+")).filter { it.isNotBlank() }
        return if (words.size <= maxWords) {
            words.joinToString(" ")
        } else {
            words.take(maxWords).joinToString(" ") + " ..."
        }
    }

    fun cleanVerseEndingPreview(text: String, maxWords: Int = 10): String {
        val words = text.trim().split(Regex("\\s+")).filter { it.isNotBlank() }
        return if (words.size <= maxWords) {
            words.joinToString(" ")
        } else {
            "... " + words.takeLast(maxWords).joinToString(" ")
        }
    }
}
