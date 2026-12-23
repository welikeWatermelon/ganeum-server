package com.ganeum.server.global.config

import java.nio.file.Path
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.springframework.boot.context.properties.EnableConfigurationProperties
import org.springframework.boot.test.context.runner.ApplicationContextRunner

class GamePropertiesTest {
    @EnableConfigurationProperties(GameProperties::class)
    class Config

    @Test
    fun acceptsSiblingRelativePath() {
        ApplicationContextRunner().withUserConfiguration(Config::class.java)
            .withPropertyValues("ganeum.data-dir=../other/out", "ganeum.answers-path=../other/out/answers.csv", "ganeum.launch-date=2026-12-26")
            .run {
                assertThat(it).hasNotFailed()
                assertThat(Path.of(it.getBean(GameProperties::class.java).dataDir)).isEqualTo(Path.of("../other/out"))
            }
    }
}
