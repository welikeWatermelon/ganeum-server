package com.malmoi.server.puzzle

import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import java.time.LocalDate
import java.time.OffsetDateTime

data class TodayResponse(val puzzleNo: Int, val date: LocalDate, val nextPuzzleAt: OffsetDateTime, val serverTime: OffsetDateTime)
// 단어가 든 요청과 응답은 data class로 두지 않는다. toString에 단어가 찍혀 DEBUG 로그로 샐 수 있다
class GuessResponse(val word: String, val score: Double, val rank: Int?, val correct: Boolean)
class GiveUpResponse(val answer: String)
class NeighborsResponse(val answer: String, val words: List<Neighbor>)

class GuessRequest(val word: String)
class NeighborsRequest(val answer: String)

@RestController
@RequestMapping("/v1/puzzles")
class PuzzleController(private val service: PuzzleService) {
    @GetMapping("/today")
    fun today() = service.today()

    @PostMapping("/{puzzleNo}/guesses")
    fun guess(@PathVariable puzzleNo: Int, @RequestBody body: GuessRequest) = service.guess(puzzleNo, body.word)

    @PostMapping("/{puzzleNo}/give-up")
    fun giveUp(@PathVariable puzzleNo: Int) = service.giveUp(puzzleNo)

    @PostMapping("/{puzzleNo}/neighbors")
    fun neighbors(@PathVariable puzzleNo: Int, @RequestBody body: NeighborsRequest) = service.neighbors(puzzleNo, body.answer)
}
