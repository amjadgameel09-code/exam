package com.example.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "ayahs",
    indices = [
        Index(value = ["juz"]),
        Index(value = ["page"]),
        Index(value = ["surahNumber"])
    ]
)
data class AyahEntity(
    @PrimaryKey val globalNumber: Int,
    val surahNumber: Int,
    val surahName: String,
    val ayahNumber: Int,
    val juz: Int,
    val page: Int,
    val text: String,
    val estimatedLines: Double
)

@Entity(tableName = "exam_records")
data class ExamRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val studentName: String,
    val examTitle: String = "",
    val timestamp: Long,
    val selectedJuzCsv: String,
    val modelLabel: String,
    val linesPerQuestion: Int,
    val distributionMode: String,
    val totalMaxScore: Double = 0.0,
    val earnedScore: Double = 0.0,
    val percentage: Double = 0.0,
    val gradeLabel: String = "",
    val promptMistakes: Int = 0,
    val alertMistakes: Int = 0,
    val tajweedMistakes: Int = 0,
    val questionsJson: String,
    val durationMinutes: Int = 20,
    val elapsedSeconds: Int = 0,
    val completedCount: Int = 0
)
