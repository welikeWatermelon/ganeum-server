package com.ganeum.server.puzzle.dto

import java.time.LocalDate
import java.time.OffsetDateTime

data class TodayResponse(val puzzleNo: Int, val date: LocalDate, val nextPuzzleAt: OffsetDateTime, val serverTime: OffsetDateTime)
