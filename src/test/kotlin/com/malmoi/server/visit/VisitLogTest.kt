package com.malmoi.server.visit

import com.malmoi.server.MutableClock
import com.malmoi.server.seoul
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.nio.file.Path
import java.time.LocalDate
import java.util.UUID

class VisitLogTest {
    @TempDir
    lateinit var dir: Path

    private val clock = MutableClock(seoul("2026-12-26T23:59:00"))
    private val a = UUID.randomUUID()
    private val b = UUID.randomUUID()

    @Test
    fun `하루에 한 번만 기록하고 한국 날짜로 나눈다`() {
        val log = VisitLog(dir.resolve("v.db"), clock)
        repeat(3) { log.record(a) }
        clock.now = seoul("2026-12-27T00:01:00")
        log.record(a)
        assertThat(log.count(LocalDate.parse("2026-12-26"))).isEqualTo(1)
        assertThat(log.count(LocalDate.parse("2026-12-27"))).isEqualTo(1)
    }

    @Test
    fun `처음 온 사람 중 다음 날 다시 온 비율을 구한다`() {
        val log = VisitLog(dir.resolve("v.db"), clock)
        log.record(a)
        log.record(b)
        clock.now = seoul("2026-12-27T12:00:00")
        log.record(a)
        assertThat(log.nextDayRetention(LocalDate.parse("2026-12-26"))).isEqualTo(0.5)
        assertThat(log.nextDayRetention(LocalDate.parse("2026-12-27"))).isNull()
    }

    @Test
    fun `서버를 다시 켜도 기록이 남는다`() {
        VisitLog(dir.resolve("v.db"), clock).record(a)
        assertThat(VisitLog(dir.resolve("v.db"), clock).count(LocalDate.parse("2026-12-26"))).isEqualTo(1)
    }
}
