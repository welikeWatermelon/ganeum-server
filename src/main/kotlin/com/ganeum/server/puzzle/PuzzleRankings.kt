package com.ganeum.server.puzzle

import com.ganeum.server.word.WordVectors
import java.util.concurrent.ConcurrentHashMap

class Neighbor(val rank: Int, val word: String, val score: Double)

/** 정답 하나에 대한 상위 단어 순위. */
class Ranking private constructor(val answer: Int, val neighbors: List<Neighbor>, private val ranks: Map<Int, Int>) {
    fun rankOf(word: Int): Int? = ranks[word]

    companion object {
        const val SIZE = 1000

        fun compute(vectors: WordVectors, answer: Int, size: Int = SIZE): Ranking {
            val similarity = DoubleArray(vectors.size) { vectors.similarity(answer, it) }
            val order = (0 until vectors.size).filter { it != answer }.sortedByDescending { similarity[it] }.take(size)
            return Ranking(
                answer,
                order.mapIndexed { i, w -> Neighbor(i + 1, vectors.wordAt(w), WordVectors.toScore(similarity[w])) },
                order.withIndex().associate { (i, w) -> w to i + 1 },
            )
        }
    }
}

/** 문제마다 한 번만 계산한다. 미리 만든 순위가 없으면 첫 요청이 계산하고, 동시 요청은 그 결과를 기다린다. */
class PuzzleRankings(private val vectors: WordVectors, private val answers: AnswerBook) {
    private val cache = ConcurrentHashMap<Int, Ranking>()

    fun get(puzzleNo: Int): Ranking? =
        cache[puzzleNo] ?: answers.answerIndex(puzzleNo)?.let { a ->
            cache.computeIfAbsent(puzzleNo) { Ranking.compute(vectors, a) }
        }

    fun evictBefore(puzzleNo: Int) {
        cache.keys.removeIf { it < puzzleNo }
    }

    fun cached(): Set<Int> = cache.keys.toSet()
}
