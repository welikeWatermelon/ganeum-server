package com.ganeum.server.common

import org.springframework.http.HttpStatus
import org.springframework.http.ProblemDetail
import org.springframework.http.converter.HttpMessageNotReadableException
import org.springframework.web.bind.MissingRequestHeaderException
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException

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

class ApiException(val code: ErrorCode) : RuntimeException(code.name)

@RestControllerAdvice
class ApiExceptionHandler {
    @ExceptionHandler(ApiException::class)
    fun api(e: ApiException) = e.code.toProblem()

    // 원본 예외 메시지에는 요청 본문 일부가 들어갈 수 있어 응답과 로그에 쓰지 않는다
    @ExceptionHandler(HttpMessageNotReadableException::class, MethodArgumentTypeMismatchException::class, MissingRequestHeaderException::class)
    fun badRequest() = ErrorCode.INVALID_REQUEST.toProblem()
}
