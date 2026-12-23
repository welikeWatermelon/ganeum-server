package com.malmoi.server.puzzle

import com.malmoi.server.MutableClock
import com.malmoi.server.seoul
import com.malmoi.server.testVectors
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.springframework.scheduling.support.CronTrigger
import org.springframework.scheduling.support.SimpleTriggerContext
import java.time.LocalDate
import java.time.ZoneId

class RankingPreparerTest {
    private val clock = MutableClock(seoul("2026-12-27T23:00:00"))
    private val calendar = PuzzleCalendar(LocalDate.parse("2026-12-26"), clock)
    private val rankings = PuzzleRankings(testVectors, AnswerBook.parse(listOf("1,사랑", "2,깨소금", "3,커피"), testVectors))
    private val preparer = RankingPreparer(calendar, rankings)

    @Test
    fun `23시에 내일 순위까지 만들어 둔다`() {
        assertThat(preparer.prepare()).isTrue()
        assertThat(rankings.cached()).containsExactlyInAnyOrder(1, 2, 3)
    }

    @Test
    fun `다음 날에는 그제 순위를 지우고 내일 정답이 없으면 알린다`() {
        preparer.prepare()
        clock.now = seoul("2026-12-28T23:00:00")
        assertThat(preparer.prepare()).isFalse()
        assertThat(rankings.cached()).containsExactlyInAnyOrder(2, 3)
    }

    @Test
    fun `예약 시각은 한국 시간 23시다`() {
        val next = CronTrigger(RankingPreparer.CRON, ZoneId.of("Asia/Seoul"))
            .nextExecution(SimpleTriggerContext(seoul("2026-12-27T12:00:00"), seoul("2026-12-27T12:00:00"), seoul("2026-12-27T12:00:00")))
        assertThat(next).isEqualTo(seoul("2026-12-27T23:00:00"))
    }
}
