package com.ganeum.server.global.exception

import org.springframework.http.HttpStatus
import org.springframework.http.ProblemDetail

enum class ErrorCode(val status: HttpStatus, val message: String) {
    INVALID_REQUEST(HttpStatus.BAD_REQUEST, "요청 형식이 올바르지 않습니다"),
    INVALID_WORD(HttpStatus.BAD_REQUEST, "한글 단어 1~20자만 입력할 수 있습니다"),
    ANSWER_MISMATCH(HttpStatus.FORBIDDEN, "정답이 아닙니다"),
    PUZZLE_NOT_FOUND(HttpStatus.NOT_FOUND, "없는 문제입니다"),
    PUZZLE_CLOSED(HttpStatus.GONE, "끝난 문제입니다"),
    UNKNOWN_WORD(HttpStatus.UNPROCESSABLE_CONTENT, "단어 목록에 없는 단어입니다"),
    RATE_LIMITED(HttpStatus.TOO_MANY_REQUESTS, "요청이 너무 많습니다"),
    PUZZLE_NOT_READY(HttpStatus.SERVICE_UNAVAILABLE, "오늘의 문제를 준비하고 있습니다"),
    ;

    fun toProblem(): ProblemDetail =
        ProblemDetail.forStatusAndDetail(status, message).apply { setProperty("code", name) }
}
