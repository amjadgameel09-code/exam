package com.example.domain

import com.example.data.local.AyahEntity
import java.util.UUID
import kotlin.math.abs
import kotlin.random.Random

class ExamGenerator(private val random: Random = Random.Default) {

    data class GenerationResult(
        val questions: List<ExamQuestion>,
        val newlyUsedStartGlobals: Set<Int>
    )

    fun generateExamQuestions(
        allAyahs: List<AyahEntity>,
        selectedJuz: Set<Int>,
        questionCount: Int,
        linesPerQuestion: Int,
        distributionMode: DistributionMode,
        recentlyUsedStartGlobals: Set<Int>
    ): GenerationResult {
        if (allAyahs.isEmpty() || selectedJuz.isEmpty() || questionCount <= 0) {
            return GenerationResult(emptyList(), emptySet())
        }

        val sortedJuz = selectedJuz.sorted()
        val indexByGlobal = HashMap<Int, Int>(allAyahs.size)
        allAyahs.forEachIndexed { idx, ayah -> indexByGlobal[ayah.globalNumber] = idx }

        // Determine the target Juz per question slot
        val targetJuzList: List<Int> = when (distributionMode) {
            DistributionMode.BALANCED -> buildBalancedJuzSlots(sortedJuz, questionCount)
            DistributionMode.RANDOM -> List(questionCount) { -1 } // -1 means any selected Juz
        }

        val occupiedRanges = mutableListOf<IntRange>()
        val usedStartsThisModel = mutableSetOf<Int>()
        val generatedQuestions = mutableListOf<ExamQuestion>()

        for ((slotIdx, targetJuz) in targetJuzList.withIndex()) {
            val candidatePoolIndices = if (targetJuz != -1) {
                allAyahs.indices.filter { allAyahs[it].juz == targetJuz }
            } else {
                allAyahs.indices.filter { allAyahs[it].juz in selectedJuz }
            }

            if (candidatePoolIndices.isEmpty()) continue

            val picked = pickBestPassage(
                allAyahs = allAyahs,
                candidateIndices = candidatePoolIndices,
                selectedJuz = selectedJuz,
                linesPerQuestion = linesPerQuestion,
                recentlyUsedStartGlobals = recentlyUsedStartGlobals + usedStartsThisModel,
                occupiedRanges = occupiedRanges
            ) ?: continue

            val (startIdx, endIdx, actualLines) = picked
            val passage = allAyahs.subList(startIdx, endIdx + 1)
            val startAyah = passage.first()
            val endAyah = passage.last()

            occupiedRanges.add(startIdx..endIdx)
            usedStartsThisModel.add(startAyah.globalNumber)

            generatedQuestions.add(
                ExamQuestion(
                    id = UUID.randomUUID().toString(),
                    questionNumber = slotIdx + 1,
                    assignedJuz = startAyah.juz,
                    startAyah = startAyah,
                    endAyah = endAyah,
                    passageAyahs = passage,
                    actualLines = actualLines
                )
            )
        }

        // Order nicely by question number (in balanced mode preserve varied order or sort cleanly)
        val renumbered = generatedQuestions.mapIndexed { idx, q ->
            q.copy(questionNumber = idx + 1)
        }

        return GenerationResult(
            questions = renumbered,
            newlyUsedStartGlobals = usedStartsThisModel
        )
    }

    fun swapSingleQuestion(
        allAyahs: List<AyahEntity>,
        currentQuestions: List<ExamQuestion>,
        questionToReplaceId: String,
        selectedJuz: Set<Int>,
        linesPerQuestion: Int,
        recentlyUsedStartGlobals: Set<Int>
    ): Pair<ExamQuestion, Int>? {
        val targetQuestion = currentQuestions.firstOrNull { it.id == questionToReplaceId } ?: return null
        val indexByGlobal = HashMap<Int, Int>(allAyahs.size)
        allAyahs.forEachIndexed { idx, ayah -> indexByGlobal[ayah.globalNumber] = idx }

        // Strictly stay within the same Juz as the replaced question
        val sameJuz = targetQuestion.assignedJuz
        val candidatePoolIndices = allAyahs.indices.filter { allAyahs[it].juz == sameJuz }
        if (candidatePoolIndices.isEmpty()) return null

        val occupiedRanges = currentQuestions
            .filter { it.id != questionToReplaceId }
            .mapNotNull { q ->
                val s = indexByGlobal[q.startAyah.globalNumber]
                val e = indexByGlobal[q.endAyah.globalNumber]
                if (s != null && e != null) s..e else null
            }

        val excludedGlobals = recentlyUsedStartGlobals +
            currentQuestions.map { it.startAyah.globalNumber }

        val picked = pickBestPassage(
            allAyahs = allAyahs,
            candidateIndices = candidatePoolIndices,
            selectedJuz = selectedJuz,
            linesPerQuestion = linesPerQuestion,
            recentlyUsedStartGlobals = excludedGlobals,
            occupiedRanges = occupiedRanges
        ) ?: return null

        val (startIdx, endIdx, actualLines) = picked
        val passage = allAyahs.subList(startIdx, endIdx + 1)
        val startAyah = passage.first()
        val endAyah = passage.last()

        val replacement = ExamQuestion(
            id = UUID.randomUUID().toString(),
            questionNumber = targetQuestion.questionNumber,
            assignedJuz = startAyah.juz,
            startAyah = startAyah,
            endAyah = endAyah,
            passageAyahs = passage,
            actualLines = actualLines,
            isPassageExpanded = targetQuestion.isPassageExpanded,
            isCompleted = false
        )

        return replacement to startAyah.globalNumber
    }

    private fun buildBalancedJuzSlots(sortedJuz: List<Int>, questionCount: Int): List<Int> {
        val result = mutableListOf<Int>()
        if (questionCount <= sortedJuz.size) {
            // Evenly sample across selected Juz with slight random jitter so consecutive models vary
            val shuffled = sortedJuz.shuffled(random)
            result.addAll(shuffled.take(questionCount))
        } else {
            val basePerJuz = questionCount / sortedJuz.size
            val remainder = questionCount % sortedJuz.size
            repeat(basePerJuz) {
                result.addAll(sortedJuz)
            }
            result.addAll(sortedJuz.shuffled(random).take(remainder))
        }
        return result.shuffled(random)
    }

    private fun pickBestPassage(
        allAyahs: List<AyahEntity>,
        candidateIndices: List<Int>,
        selectedJuz: Set<Int>,
        linesPerQuestion: Int,
        recentlyUsedStartGlobals: Set<Int>,
        occupiedRanges: List<IntRange>
    ): Triple<Int, Int, Double>? {
        val maxCandidateIdx = candidateIndices.maxOrNull() ?: return null
        val shuffledCandidates = candidateIndices.shuffled(random)

        // Tiered relaxation:
        // Tier 0: Not recently used + no overlap + doesn't spill outside selectedJuz + not right at tail of scope
        // Tier 1: Not recently used + no overlap + allows gentle spillover
        // Tier 2: No overlap (allows previously used if pool exhausted)
        // Tier 3: Any candidate in pool (fallback for tiny scope)
        for (tier in 0..3) {
            for (startIdx in shuffledCandidates) {
                val startAyah = allAyahs[startIdx]
                if (tier <= 1 && startAyah.globalNumber in recentlyUsedStartGlobals) continue

                val (endIdx, actualLines) = accumulateMushafLines(
                    allAyahs = allAyahs,
                    startIdx = startIdx,
                    targetLines = linesPerQuestion.toDouble()
                )

                val range = startIdx..endIdx

                // Avoid overlapping other questions in the same exam model (tiers 0..2)
                if (tier <= 2 && occupiedRanges.any { it.first <= range.last && range.first <= it.last }) {
                    continue
                }

                if (tier == 0) {
                    val endsInsideScope = allAyahs[endIdx].juz in selectedJuz
                    val hasBreathingRoom = endIdx < maxCandidateIdx || candidateIndices.size < 25
                    val reachedTarget = actualLines >= (linesPerQuestion * 0.72)
                    if (!endsInsideScope || !hasBreathingRoom || !reachedTarget) continue
                }

                return Triple(startIdx, endIdx, actualLines)
            }
        }

        // Ultimate fallback
        val fallbackStart = shuffledCandidates.first()
        val (fallbackEnd, lines) = accumulateMushafLines(allAyahs, fallbackStart, linesPerQuestion.toDouble())
        return Triple(fallbackStart, fallbackEnd, lines)
    }

    internal fun accumulateMushafLines(
        allAyahs: List<AyahEntity>,
        startIdx: Int,
        targetLines: Double
    ): Pair<Int, Double> {
        var idx = startIdx
        var accumulated = 0.0

        while (idx < allAyahs.size) {
            val ayah = allAyahs[idx]
            val nextSum = accumulated + ayah.estimatedLines

            // If we already have at least one ayah and adding the next long ayah would move us much farther from target, stop before it
            if (idx > startIdx && accumulated >= targetLines * 0.85) {
                val currentDiff = abs(targetLines - accumulated)
                val nextDiff = abs(targetLines - nextSum)
                if (nextDiff > currentDiff && accumulated >= targetLines - 0.5) {
                    return (idx - 1) to accumulated
                }
            }

            accumulated = nextSum
            if (accumulated >= targetLines - 0.15) {
                return idx to accumulated
            }
            idx++
        }

        val lastIdx = (allAyahs.size - 1).coerceAtLeast(startIdx)
        return lastIdx to accumulated
    }
}
