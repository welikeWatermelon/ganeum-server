package com.malmoi.server.common

import jakarta.servlet.FilterChain
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.boot.context.properties.ConfigurationProperties
import org.springframework.http.MediaType
import org.springframework.stereotype.Component
import org.springframework.web.filter.OncePerRequestFilter
import java.time.Clock
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicInteger

/** 통신사망에서는 여러 사람이 IP 하나를 같이 쓰므로 IP 한도를 기기 한도보다 넉넉하게 둔다. */
@ConfigurationProperties("malmoi.rate-limit")
data class RateLimitProperties(val perInstall: Int = 120, val perIp: Int = 600)

/** 1분 단위로 세는 단순한 제한. 서버가 한 대라 메모리에 두고, 1분이 지나면 통째로 비운다. */
@Component
class RateLimiter(private val clock: Clock) {
    private class Window(val minute: Long) {
        val counts = ConcurrentHashMap<String, AtomicInteger>()
    }

    @Volatile
    private var window = Window(-1)

    /** 허용하면 null, 막으면 기다릴 초. */
    fun tryAcquire(key: String, limit: Int): Int? {
        val seconds = clock.instant().epochSecond
        val current = windowOf(seconds / 60)
        val count = current.counts.computeIfAbsent(key) { AtomicInteger() }.incrementAndGet()
        return if (count <= limit) null else (60 - seconds % 60).toInt()
    }

    private fun windowOf(minute: Long): Window {
        window.let { if (it.minute == minute) return it }
        return synchronized(this) {
            if (window.minute != minute) window = Window(minute)
            window
        }
    }
}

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
