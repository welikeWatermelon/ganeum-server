package com.ganeum.server

import com.ganeum.server.word.repository.WordVectorRepository
import java.nio.file.Path
import java.time.Clock
import java.time.Instant
import java.time.ZoneId
import java.time.ZonedDateTime

val SEOUL: ZoneId = ZoneId.of("Asia/Seoul")
val TEST_DATA: Path = Path.of("src/test/resources/data")
val testVectors: WordVectorRepository by lazy { WordVectorRepository.load(TEST_DATA) }

fun seoul(text: String): Instant = ZonedDateTime.parse("$text+09:00").toInstant()

/** 자정 직전과 직후를 오가기 위한 시계. 일부러 UTC로 두어 서버 시간대에 기대지 않는지 확인한다. */
class MutableClock(var now: Instant) : Clock() {
    override fun getZone(): ZoneId = ZoneId.of("UTC")
    override fun withZone(zone: ZoneId): Clock = fixed(now, zone)
    override fun instant(): Instant = now
}
