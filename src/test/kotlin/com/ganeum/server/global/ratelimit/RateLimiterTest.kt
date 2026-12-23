package com.ganeum.server.global.ratelimit

import com.ganeum.server.MutableClock
import com.ganeum.server.seoul
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

class RateLimiterTest {
    private val clock = MutableClock(seoul("2026-12-26T21:00:10"))
    private val limiter = RateLimiter(clock)

    @Test
    fun `1분에 정한 횟수까지만 허용하고 다음 1분에 풀린다`() {
        repeat(3) { assertThat(limiter.tryAcquire("a", 3)).isNull() }
        assertThat(limiter.tryAcquire("a", 3)).isEqualTo(50)
        assertThat(limiter.tryAcquire("b", 3)).isNull()
        clock.now = seoul("2026-12-26T21:01:00")
        assertThat(limiter.tryAcquire("a", 3)).isNull()
    }
}
