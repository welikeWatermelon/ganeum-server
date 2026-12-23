package com.ganeum.server.puzzle.dto

import com.ganeum.server.puzzle.domain.Neighbor

// data class로 두지 않는다. toString에 단어가 찍혀 DEBUG 로그로 샐 수 있다
class NeighborsResponse(val answer: String, val words: List<Neighbor>)
