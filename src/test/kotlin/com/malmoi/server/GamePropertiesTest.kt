package com.malmoi.server

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.springframework.boot.context.properties.EnableConfigurationProperties
import org.springframework.boot.test.context.runner.ApplicationContextRunner
import java.nio.file.Path

class GamePropertiesTest {
    @EnableConfigurationProperties(GameProperties::class)
    class Config

    @Test
    fun acceptsSiblingRelativePath() {
        ApplicationContextRunner().withUserConfiguration(Config::class.java)
            .withPropertyValues("malmoi.data-dir=../other/out", "malmoi.answers-path=../other/out/answers.csv", "malmoi.launch-date=2026-12-26", "malmoi.db-path=malmoi.db")
            .run {
                assertThat(it).hasNotFailed()
                assertThat(Path.of(it.getBean(GameProperties::class.java).dataDir)).isEqualTo(Path.of("../other/out"))
            }
    }
}
