package com.example.data.questions

import com.example.data.model.GameMode
import com.example.data.model.MathQuestion
import com.example.data.model.MathTopic
import com.example.data.model.RankTier
import kotlin.random.Random

object MathQuestionBank {
    val allQuestions: List<MathQuestion> = questionBankPart1 + questionBankPart2

    fun buildMatchQuestions(
        mode: GameMode,
        topic: MathTopic,
        gradeFilter: Int,
        playerLp: Int,
    ): List<MathQuestion> {
        val count = mode.questionCount
        val targetDiff = RankTier.recommendedDifficulty(playerLp)

        val basePool = allQuestions.filter { q ->
            val topicOk = topic == MathTopic.ALL || q.topic == topic
            val gradeOk = gradeFilter == 0 || q.grade == gradeFilter
            topicOk && gradeOk
        }.ifEmpty {
            if (topic != MathTopic.ALL) allQuestions.filter { it.topic == topic } else allQuestions
        }

        val prioritized = when (mode) {
            GameMode.SPEED -> basePool.sortedBy { it.difficulty }
            GameMode.RANKED -> basePool.sortedBy { kotlin.math.abs(it.difficulty - targetDiff) }
            GameMode.TOPIC -> basePool.shuffled(Random.Default)
        }

        val selected = if (mode == GameMode.TOPIC) {
            prioritized.take(count).toMutableList()
        } else {
            val easyMid = prioritized.take((count + 4).coerceAtMost(prioritized.size)).shuffled(Random.Default)
            easyMid.take(count).toMutableList()
        }

        if (selected.size < count) {
            val remaining = allQuestions.filterNot { candidate ->
                selected.any { it.id == candidate.id }
            }.shuffled(Random.Default)
            selected.addAll(remaining.take(count - selected.size))
        }

        return selected.map { shuffleOptions(it) }
    }

    fun pickReplacementQuestion(
        topic: MathTopic,
        gradeFilter: Int,
        excludedIds: Set<String>,
    ): MathQuestion {
        val pool = allQuestions.filter { q ->
            q.id !in excludedIds &&
                (topic == MathTopic.ALL || q.topic == topic) &&
                (gradeFilter == 0 || q.grade == gradeFilter)
        }.ifEmpty {
            allQuestions.filter { it.id !in excludedIds }.ifEmpty { allQuestions }
        }
        return shuffleOptions(pool.random(Random.Default))
    }

    private fun shuffleOptions(question: MathQuestion): MathQuestion {
        val indexed = question.options.mapIndexed { idx, text -> idx to text }.shuffled(Random.Default)
        val newCorrectIndex = indexed.indexOfFirst { it.first == question.correctIndex }.coerceAtLeast(0)
        return question.copy(
            options = indexed.map { it.second },
            correctIndex = newCorrectIndex,
        )
    }
}
