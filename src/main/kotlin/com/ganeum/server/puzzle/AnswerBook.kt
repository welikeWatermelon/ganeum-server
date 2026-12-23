package com.ganeum.server.puzzle

import com.ganeum.server.word.WordVectors
import com.ganeum.server.word.normalizeWord
import java.nio.file.Files
import java.nio.file.Path

/** 문제 번호별 정답. 오류 메시지와 toString에 단어를 절대 넣지 않는다. */
class AnswerBook private constructor(private val answers: Map<Int, Int>) {
    fun answerIndex(puzzleNo: Int): Int? = answers[puzzleNo]

    override fun toString() = "AnswerBook(${answers.size}개)"

    companion object {
        fun load(path: Path, vectors: WordVectors) = parse(Files.readAllLines(path), vectors)

        fun parse(lines: List<String>, vectors: WordVectors): AnswerBook {
            val answers = HashMap<Int, Int>()
            lines.forEachIndexed { i, raw ->
                val line = raw.removePrefix("\uFEFF").trim()
                if (line.isEmpty() || line.startsWith("#")) return@forEachIndexed
                val cells = line.split(",")
                val no = cells.first().trim().toIntOrNull()
                check(cells.size == 2 && no != null && no > 0) { "정답 파일 ${i + 1}번째 줄: '문제번호,단어' 형식이 아닙니다" }
                val word = checkNotNull(normalizeWord(cells[1])?.let(vectors::indexOf)) { "정답 파일 ${i + 1}번째 줄: 단어 목록에 없습니다" }
                check(answers.put(no, word) == null) { "정답 파일 ${i + 1}번째 줄: 문제 번호가 중복됩니다" }
            }
            return AnswerBook(answers)
        }
    }
}
