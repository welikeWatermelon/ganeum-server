package com.ganeum.server.global.ratelimit

import java.time.Clock
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicInteger
import org.springframework.stereotype.Component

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
