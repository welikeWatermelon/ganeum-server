package com.ganeum.server.word.config

import com.ganeum.server.global.config.GameProperties
import com.ganeum.server.word.repository.WordVectorRepository
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import java.nio.file.Path

@Configuration
class WordConfig {
    @Bean
    fun wordVectorRepository(props: GameProperties): WordVectorRepository = WordVectorRepository.load(Path.of(props.dataDir))
}
