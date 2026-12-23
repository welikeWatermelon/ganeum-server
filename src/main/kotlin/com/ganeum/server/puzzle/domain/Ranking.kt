package com.ganeum.server.puzzle.domain

/** 정답 하나에 대한 상위 단어 순위. */
class Ranking(val answer: Int, val neighbors: List<Neighbor>, private val ranks: Map<Int, Int>) {
    fun rankOf(word: Int): Int? = ranks[word]

    /** 10위 단어. '바다'의 힌트가 '겨울바다'면 정답을 알려주는 셈이라, 글자가 겹치면 그다음 순위를 쓴다. */
    fun hint(answerWord: String): Neighbor {
        val from10th = neighbors.drop(HINT_RANK - 1)
        return from10th.firstOrNull { answerWord !in it.word && it.word !in answerWord } ?: from10th.first()
    }

    private companion object {
        const val HINT_RANK = 10
    }
}
