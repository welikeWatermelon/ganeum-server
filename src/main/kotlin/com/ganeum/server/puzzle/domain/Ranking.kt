package com.ganeum.server.puzzle.domain

/** 정답 하나에 대한 상위 단어 순위. */
class Ranking(val answer: Int, val neighbors: List<Neighbor>, private val ranks: Map<Int, Int>) {
    fun rankOf(word: Int): Int? = ranks[word]
}
