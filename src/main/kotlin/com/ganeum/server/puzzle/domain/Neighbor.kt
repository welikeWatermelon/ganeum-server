package com.ganeum.server.puzzle.domain

// data class로 두지 않는다. toString에 단어가 찍혀 DEBUG 로그로 샐 수 있다
class Neighbor(val rank: Int, val word: String, val score: Double)
