package com.ganeum.server.puzzle.dto

import java.time.LocalDate
import java.time.OffsetDateTime

// data class로 두지 않는다. toString에 단어가 찍혀 DEBUG 로그로 샐 수 있다
class TodayResponse(
    val puzzleNo: Int,
    val date: LocalDate,
    val nextPuzzleAt: OffsetDateTime,
    val serverTime: OffsetDateTime,
    val yesterdayAnswer: String?,
)
