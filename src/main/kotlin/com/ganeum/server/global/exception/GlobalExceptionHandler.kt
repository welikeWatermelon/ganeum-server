package com.ganeum.server.global.exception

import org.springframework.http.converter.HttpMessageNotReadableException
import org.springframework.web.bind.MissingRequestHeaderException
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException

@RestControllerAdvice
class GlobalExceptionHandler {
    @ExceptionHandler(ApiException::class)
    fun api(e: ApiException) = e.code.toProblem()

    // 원본 예외 메시지에는 요청 본문 일부가 들어갈 수 있어 응답과 로그에 쓰지 않는다
    @ExceptionHandler(HttpMessageNotReadableException::class, MethodArgumentTypeMismatchException::class, MissingRequestHeaderException::class)
    fun badRequest() = ErrorCode.INVALID_REQUEST.toProblem()
}
