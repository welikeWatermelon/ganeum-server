package com.ganeum.server.puzzle.controller

import com.ganeum.server.puzzle.dto.GuessRequest
import com.ganeum.server.puzzle.dto.NeighborsRequest
import com.ganeum.server.puzzle.service.PuzzleService
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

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
