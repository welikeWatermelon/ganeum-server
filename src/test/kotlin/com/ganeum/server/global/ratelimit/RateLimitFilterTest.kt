package com.ganeum.server.global.ratelimit

import com.ganeum.server.MutableClock
import com.ganeum.server.seoul
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.springframework.mock.web.MockFilterChain
import org.springframework.mock.web.MockHttpServletRequest
import org.springframework.mock.web.MockHttpServletResponse

class RateLimitFilterTest {
    private val filter = RateLimitFilter(RateLimiter(MutableClock(seoul("2026-12-26T21:00:10"))), RateLimitProperties(perInstall = 2, perIp = 3))

    private fun call(install: String?, path: String = "/v1/puzzles/today"): MockHttpServletResponse {
        val req = MockHttpServletRequest("GET", path).apply { install?.let { addHeader("X-Install-Id", it) } }
        return MockHttpServletResponse().also { filter.doFilter(req, it, MockFilterChain()) }
    }

    @Test
    fun `기기별로 막고 429와 대기 시간을 알린다`() {
        repeat(2) { assertThat(call("a").status).isEqualTo(200) }
        val res = call("a")
        assertThat(res.status).isEqualTo(429)
        assertThat(res.getHeader("Retry-After")).isEqualTo("50")
        assertThat(res.contentType).startsWith("application/problem+json")
        assertThat(res.contentAsString).contains("\"code\":\"RATE_LIMITED\"")
    }

    @Test
    fun `기기 ID를 바꿔도 IP 한도에 걸리고 상태 확인은 제외한다`() {
        listOf("a", "b", "c").forEach { assertThat(call(it).status).isEqualTo(200) }
        assertThat(call("d").status).isEqualTo(429)
        assertThat(call(null, "/actuator/health").status).isEqualTo(200)
    }

    @Test
    fun `주소를 인코딩해도 제한을 피할 수 없다`() {
        repeat(2) { call("a") }
        assertThat(call("a", "/%761/puzzles/today").status).isEqualTo(429)
    }
}
