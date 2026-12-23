package com.ganeum.server.puzzle.dto

import com.ganeum.server.puzzle.domain.Neighbor
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import java.time.OffsetDateTime

/** Spring은 DEBUG 로그에 응답 객체의 toString을 찍는다. */
class ResponseToStringTest {
    @Test
    fun `응답 객체를 로그에 찍어도 단어가 보이지 않는다`() {
        val now = OffsetDateTime.parse("2026-12-27T00:00:00+09:00")
        val responses = listOf(
            TodayResponse(2, now.toLocalDate(), now.plusDays(1), now, "비밀정답"),
            GuessResponse("비밀정답", 100.0, null, true),
            HintResponse(10, "비밀정답"),
            NeighborsResponse("비밀정답", listOf(Neighbor(1, "비밀정답", 50.0))),
            Neighbor(1, "비밀정답", 50.0),
        )
        assertThat(responses).allSatisfy { assertThat(it.toString()).doesNotContain("비밀정답") }
    }
}
