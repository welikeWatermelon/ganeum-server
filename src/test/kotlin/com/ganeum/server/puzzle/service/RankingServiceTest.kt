package com.ganeum.server.puzzle.service

import com.ganeum.server.testVectors
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

class RankingServiceTest {
    private val answer = testVectors.indexOf("커피")!!

    @Test
    fun `정답을 빼고 가까운 순으로 순위를 매긴다`() {
        val r = RankingService.compute(testVectors, answer, size = 5)
        assertThat(r.neighbors.map { it.rank }).containsExactly(1, 2, 3, 4, 5)
        assertThat(r.neighbors.first().word).isEqualTo("홍차")
        assertThat(r.neighbors.map { it.word }).doesNotContain("커피")
        assertThat(r.neighbors.map { it.score }).isSortedAccordingTo(Comparator.reverseOrder())
    }

    @Test
    fun `목록 밖 단어와 정답은 순위가 없다`() {
        val r = RankingService.compute(testVectors, answer, size = 1)
        assertThat(r.rankOf(testVectors.indexOf("홍차")!!)).isEqualTo(1)
        assertThat(r.rankOf(testVectors.indexOf("학교")!!)).isNull()
        assertThat(r.rankOf(answer)).isNull()
    }
}
