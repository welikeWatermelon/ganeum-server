package com.ganeum.server.global.config

import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import java.time.Clock

/** 시각은 항상 이 Clock으로 읽는다. 테스트에서 자정 직전과 직후를 만들 수 있다. */
@Configuration
class ClockConfig {
    @Bean
    fun clock(): Clock = Clock.systemUTC()
}
