package com.ganeum.server.puzzle.dto

// data class로 두지 않는다. toString에 단어가 찍혀 DEBUG 로그로 샐 수 있다
class GuessResponse(val word: String, val score: Double, val rank: Int?, val correct: Boolean)
