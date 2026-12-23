package com.ganeum.server.puzzle.domain

import com.ganeum.server.global.time.KOREA
import java.time.Clock
import java.time.LocalDate
import java.time.OffsetDateTime
import java.time.temporal.ChronoUnit

/** 문제 번호는 저장하지 않고 날짜로 계산한다. 자정에 돌아야 하는 작업이 없으니 실패할 일도 없다. */
class PuzzleCalendar(private val launchDate: LocalDate, private val clock: Clock) {
    fun now(): OffsetDateTime = clock.instant().atZone(KOREA).toOffsetDateTime()

    fun today(): LocalDate = clock.instant().atZone(KOREA).toLocalDate()

    fun numberOf(date: LocalDate): Int = ChronoUnit.DAYS.between(launchDate, date).toInt() + 1

    fun nextPuzzleAt(date: LocalDate): OffsetDateTime = date.plusDays(1).atStartOfDay(KOREA).toOffsetDateTime()
}
