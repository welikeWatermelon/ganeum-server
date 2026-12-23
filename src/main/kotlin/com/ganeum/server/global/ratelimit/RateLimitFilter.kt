package com.ganeum.server.global.ratelimit

import com.ganeum.server.global.exception.ErrorCode
import jakarta.servlet.FilterChain
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.http.MediaType
import org.springframework.stereotype.Component
import org.springframework.web.filter.OncePerRequestFilter

@Component
class RateLimitFilter(private val limiter: RateLimiter, private val limits: RateLimitProperties) : OncePerRequestFilter() {
    // requestURI는 디코딩 전 값이라 /%761/... 로 피할 수 있다. 상태 확인만 정확히 빼고 나머지는 모두 센다.
    override fun shouldNotFilter(request: HttpServletRequest) = request.requestURI == "/actuator/health"

    override fun doFilterInternal(request: HttpServletRequest, response: HttpServletResponse, chain: FilterChain) {
        val wait = limiter.tryAcquire("ip:${request.remoteAddr}", limits.perIp)
            ?: request.getHeader("X-Install-Id")?.take(64)?.let { limiter.tryAcquire("install:$it", limits.perInstall) }
        if (wait == null) return chain.doFilter(request, response)

        val code = ErrorCode.RATE_LIMITED
        response.status = code.status.value()
        response.setHeader("Retry-After", wait.toString())
        response.contentType = MediaType.APPLICATION_PROBLEM_JSON_VALUE
        response.characterEncoding = "UTF-8"
        response.writer.write("""{"status":${code.status.value()},"detail":"${code.message}","code":"${code.name}"}""")
    }
}
