package com.ganeum.server.puzzle.domain

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

class RankingTest {
    private fun hint(answer: String, vararg from10th: String): Neighbor {
        val words = List(9) { "단어$it" } + from10th
        return Ranking(0, words.mapIndexed { i, w -> Neighbor(i + 1, w, 50.0) }, emptyMap()).hint(answer)
    }

    @Test
    fun `힌트는 10위 단어다`() {
        assertThat(hint("강", "바다", "하늘").word).isEqualTo("바다")
    }

    @Test
    fun `힌트에 정답이 들어 있거나 힌트가 정답의 일부면 다음 순위를 준다`() {
        val h = hint("바다", "바닷가", "겨울바다", "바", "파도")
        assertThat(h.word).isEqualTo("바닷가")
        val next = hint("바다", "겨울바다", "바", "파도")
        assertThat(next.word).isEqualTo("파도")
        assertThat(next.rank).isEqualTo(12)
    }

    @Test
    fun `모두 정답과 겹치면 10위를 준다`() {
        assertThat(hint("바다", "겨울바다", "밤바다").rank).isEqualTo(10)
    }
}
