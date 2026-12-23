package com.ganeum.server.visit.service

import com.ganeum.server.puzzle.domain.PuzzleCalendar
import com.ganeum.server.visit.repository.VisitRepository
import java.time.Clock
import java.time.LocalDate
import java.util.UUID
import org.springframework.stereotype.Service

/** 재방문율을 재기 위한 익명 기록. 앱이 만든 무작위 ID와 날짜만 남긴다. */
@Service
class VisitService(private val visitRepository: VisitRepository, private val clock: Clock) {
    fun record(installId: UUID) =
        visitRepository.save(installId, LocalDate.ofInstant(clock.instant(), PuzzleCalendar.ZONE))

    /** 그날 처음 온 사람 중 다음 날 다시 온 비율. 처음 온 사람이 없으면 null. */
    fun nextDayRetention(date: LocalDate): Double? {
        val newcomers = visitRepository.countFirstVisitors(date)
        if (newcomers == 0) return null
        return visitRepository.countReturned(date, date.plusDays(1)).toDouble() / newcomers
    }
}
