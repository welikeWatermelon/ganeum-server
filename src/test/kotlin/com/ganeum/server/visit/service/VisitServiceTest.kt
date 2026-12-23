package com.ganeum.server.visit.service

import com.ganeum.server.MutableClock
import com.ganeum.server.seoul
import com.ganeum.server.visit.repository.VisitRepository
import java.nio.file.Path
import java.time.LocalDate
import java.util.UUID
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import org.springframework.core.io.ClassPathResource
import org.springframework.jdbc.core.simple.JdbcClient
import org.springframework.jdbc.datasource.DriverManagerDataSource
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator

class VisitServiceTest {
    @TempDir
    lateinit var dir: Path

    private val clock = MutableClock(seoul("2026-12-26T23:59:00"))
    private val a = UUID.randomUUID()
    private val b = UUID.randomUUID()

    /** 실제 서버처럼 SQLite 파일을 열고 schema.sql로 표를 만든다. */
    private fun repository(): VisitRepository {
        val dataSource = DriverManagerDataSource("jdbc:sqlite:${dir.resolve("v.db")}")
        ResourceDatabasePopulator(ClassPathResource("schema.sql")).execute(dataSource)
        return VisitRepository(JdbcClient.create(dataSource))
    }

    @Test
    fun `하루에 한 번만 기록하고 한국 날짜로 나눈다`() {
        val repository = repository()
        val service = VisitService(repository, clock)
        repeat(3) { service.record(a) }
        clock.now = seoul("2026-12-27T00:01:00")
        service.record(a)
        assertThat(repository.count(LocalDate.parse("2026-12-26"))).isEqualTo(1)
        assertThat(repository.count(LocalDate.parse("2026-12-27"))).isEqualTo(1)
    }

    @Test
    fun `처음 온 사람 중 다음 날 다시 온 비율을 구한다`() {
        val service = VisitService(repository(), clock)
        service.record(a)
        service.record(b)
        clock.now = seoul("2026-12-27T12:00:00")
        service.record(a)
        assertThat(service.nextDayRetention(LocalDate.parse("2026-12-26"))).isEqualTo(0.5)
        assertThat(service.nextDayRetention(LocalDate.parse("2026-12-27"))).isNull()
    }

    @Test
    fun `서버를 다시 켜도 기록이 남는다`() {
        VisitService(repository(), clock).record(a)
        assertThat(repository().count(LocalDate.parse("2026-12-26"))).isEqualTo(1)
    }
}
