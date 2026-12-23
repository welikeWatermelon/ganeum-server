package com.ganeum.server.puzzle.config

import com.ganeum.server.global.config.GameProperties
import com.ganeum.server.puzzle.domain.PuzzleCalendar
import com.ganeum.server.puzzle.repository.AnswerRepository
import com.ganeum.server.word.repository.WordVectorRepository
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import java.nio.file.Path
import java.time.Clock

@Configuration
class PuzzleConfig {
    @Bean
    fun answerRepository(props: GameProperties, vectors: WordVectorRepository): AnswerRepository =
        AnswerRepository.load(Path.of(props.answersPath), vectors)

    @Bean
    fun puzzleCalendar(props: GameProperties, clock: Clock) = PuzzleCalendar(props.launchDate, clock)
}
