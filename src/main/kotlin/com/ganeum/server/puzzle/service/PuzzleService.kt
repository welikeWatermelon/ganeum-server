package com.ganeum.server.puzzle.service

import com.ganeum.server.global.exception.ApiException
import com.ganeum.server.global.exception.ErrorCode
import com.ganeum.server.puzzle.domain.PuzzleCalendar
import com.ganeum.server.puzzle.domain.Ranking
import com.ganeum.server.puzzle.dto.GiveUpResponse
import com.ganeum.server.puzzle.dto.GuessResponse
import com.ganeum.server.puzzle.dto.NeighborsResponse
import com.ganeum.server.puzzle.dto.TodayResponse
import com.ganeum.server.word.domain.normalizeWord
import com.ganeum.server.word.repository.WordVectorRepository
import org.springframework.stereotype.Service

@Service
class PuzzleService(
    private val calendar: PuzzleCalendar,
    private val rankings: RankingService,
    private val vectors: WordVectorRepository,
) {
    fun today(): TodayResponse {
        val now = calendar.now()
        val date = now.toLocalDate()
        val no = calendar.numberOf(date)
        if (no < 1 || rankings.get(no) == null) throw ApiException(ErrorCode.PUZZLE_NOT_READY)
        return TodayResponse(no, date, calendar.nextPuzzleAt(date), now)
    }

    fun guess(puzzleNo: Int, raw: String): GuessResponse {
        val ranking = openPuzzle(puzzleNo)
        val word = wordIndex(raw)
        return GuessResponse(
            word = vectors.wordAt(word),
            score = if (word == ranking.answer) 100.0 else vectors.score(ranking.answer, word),
            rank = ranking.rankOf(word),
            correct = word == ranking.answer,
        )
    }

    fun giveUp(puzzleNo: Int) = GiveUpResponse(vectors.wordAt(openPuzzle(puzzleNo).answer))

    /** 정답을 아는 것 자체가 열람 자격이라 토큰이나 세션을 두지 않는다. */
    fun neighbors(puzzleNo: Int, raw: String): NeighborsResponse {
        val ranking = openPuzzle(puzzleNo)
        if (wordIndex(raw) != ranking.answer) throw ApiException(ErrorCode.ANSWER_MISMATCH)
        return NeighborsResponse(vectors.wordAt(ranking.answer), ranking.neighbors)
    }

    /** 자정을 넘겨 풀던 사람을 위해 어제 문제까지 받는다. */
    private fun openPuzzle(puzzleNo: Int): Ranking {
        val today = calendar.numberOf(calendar.today())
        if (puzzleNo < 1 || puzzleNo > today) throw ApiException(ErrorCode.PUZZLE_NOT_FOUND)
        if (puzzleNo < today - 1) throw ApiException(ErrorCode.PUZZLE_CLOSED)
        return rankings.get(puzzleNo) ?: throw ApiException(ErrorCode.PUZZLE_NOT_READY)
    }

    private fun wordIndex(raw: String): Int {
        val word = normalizeWord(raw) ?: throw ApiException(ErrorCode.INVALID_WORD)
        return vectors.indexOf(word) ?: throw ApiException(ErrorCode.UNKNOWN_WORD)
    }
}
