package com.ganeum.server.puzzle.dto

import com.ganeum.server.puzzle.domain.Neighbor
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

/** Spring은 DEBUG 로그에 응답 객체의 toString을 찍는다. */
class ResponseToStringTest {
    @Test
    fun `응답 객체를 로그에 찍어도 단어가 보이지 않는다`() {
        val responses = listOf(
            GuessResponse("비밀정답", 100.0, null, true),
            GiveUpResponse("비밀정답"),
            NeighborsResponse("비밀정답", listOf(Neighbor(1, "비밀정답", 50.0))),
            Neighbor(1, "비밀정답", 50.0),
        )
        assertThat(responses).allSatisfy { assertThat(it.toString()).doesNotContain("비밀정답") }
    }
}
