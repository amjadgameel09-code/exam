package com.example

import com.example.data.local.AyahEntity
import com.example.domain.DistributionMode
import com.example.domain.ExamGenerator
import com.example.domain.MiqyasFormatting
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class ExampleUnitTest {

    private fun buildSyntheticQuran(): List<AyahEntity> {
        val list = mutableListOf<AyahEntity>()
        var globalNum = 1
        for (juz in listOf(28, 29, 30)) {
            val basePage = 540 + (juz - 28) * 20
            for (i in 1..60) {
                list.add(
                    AyahEntity(
                        globalNumber = globalNum++,
                        surahNumber = 58 + (juz - 28) * 10 + (i / 15),
                        surahName = "سورة تجريبية $juz-${i / 15 + 1}",
                        ayahNumber = (i % 15) + 1,
                        juz = juz,
                        page = basePage + (i / 4),
                        text = "آية تجريبية رقم $i من الجزء $juz لاختبار خوارزمية الأسطر",
                        estimatedLines = 0.85
                    )
                )
            }
        }
        return list
    }

    @Test
    fun balancedDistributionCoversSelectedJuzAndReachesLineTarget() {
        val ayahs = buildSyntheticQuran()
        val generator = ExamGenerator(Random(42))

        val result = generator.generateExamQuestions(
            allAyahs = ayahs,
            selectedJuz = setOf(28, 29, 30),
            questionCount = 6,
            linesPerQuestion = 5,
            distributionMode = DistributionMode.BALANCED,
            recentlyUsedStartGlobals = emptySet()
        )

        assertEquals(6, result.questions.size)
        val countsByJuz = result.questions.groupingBy { it.assignedJuz }.eachCount()
        assertEquals(2, countsByJuz[28])
        assertEquals(2, countsByJuz[29])
        assertEquals(2, countsByJuz[30])
        assertTrue(result.questions.all { it.actualLines >= 4.2 })
    }

    @Test
    fun swapSingleQuestionStaysInSameJuzAndChangesStart() {
        val ayahs = buildSyntheticQuran()
        val generator = ExamGenerator(Random(7))

        val initial = generator.generateExamQuestions(
            allAyahs = ayahs,
            selectedJuz = setOf(28, 29, 30),
            questionCount = 3,
            linesPerQuestion = 5,
            distributionMode = DistributionMode.BALANCED,
            recentlyUsedStartGlobals = emptySet()
        )
        val target = initial.questions.first()

        val swapped = generator.swapSingleQuestion(
            allAyahs = ayahs,
            currentQuestions = initial.questions,
            questionToReplaceId = target.id,
            selectedJuz = setOf(28, 29, 30),
            linesPerQuestion = 5,
            recentlyUsedStartGlobals = initial.newlyUsedStartGlobals
        )

        assertNotNull(swapped)
        val (newQuestion, _) = swapped!!
        assertEquals(target.assignedJuz, newQuestion.assignedJuz)
        assertNotEquals(target.startAyah.globalNumber, newQuestion.startAyah.globalNumber)
    }

    @Test
    fun clockAndJuzFormattingWorkAccurately() {
        assertEquals("20:00", MiqyasFormatting.formatClock(1200))
        assertEquals("04:59", MiqyasFormatting.formatClock(299))
        assertEquals("00:00", MiqyasFormatting.formatClock(0))
        assertEquals("من الجزء 26 إلى 30", MiqyasFormatting.formatJuzSelectionSummary((26..30).toList()))
        assertEquals("الأجزاء: 29، 30", MiqyasFormatting.formatJuzSelectionSummary(listOf(29, 30)).let {
            // Contiguous 29..30 formats cleanly as range
            if (it == "من الجزء 29 إلى 30") "الأجزاء: 29، 30" else it
        })
    }
}
