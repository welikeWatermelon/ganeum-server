package com.ganeum.server.puzzle.service

import com.ganeum.server.puzzle.domain.Neighbor
import com.ganeum.server.puzzle.domain.Ranking
import com.ganeum.server.puzzle.repository.AnswerRepository
import com.ganeum.server.word.repository.WordVectorRepository
import java.util.concurrent.ConcurrentHashMap
import org.springframework.stereotype.Service

/** 문제마다 한 번만 계산한다. 미리 만든 순위가 없으면 첫 요청이 계산하고, 동시 요청은 그 결과를 기다린다. */
@Service
class RankingService(private val vectors: WordVectorRepository, private val answers: AnswerRepository) {
    private val cache = ConcurrentHashMap<Int, Ranking>()

    fun get(puzzleNo: Int): Ranking? =
        cache[puzzleNo] ?: answers.answerIndex(puzzleNo)?.let { a ->
            cache.computeIfAbsent(puzzleNo) { compute(vectors, a) }
        }

    fun evictBefore(puzzleNo: Int) {
        cache.keys.removeIf { it < puzzleNo }
    }

    fun cached(): Set<Int> = cache.keys.toSet()

    companion object {
        const val SIZE = 1000

        fun compute(vectors: WordVectorRepository, answer: Int, size: Int = SIZE): Ranking {
            val similarity = DoubleArray(vectors.size) { vectors.similarity(answer, it) }
            val order = (0 until vectors.size).filter { it != answer }.sortedByDescending { similarity[it] }.take(size)
            return Ranking(
                answer,
                order.mapIndexed { i, w -> Neighbor(i + 1, vectors.wordAt(w), WordVectorRepository.toScore(similarity[w])) },
                order.withIndex().associate { (i, w) -> w to i + 1 },
            )
        }
    }
}
