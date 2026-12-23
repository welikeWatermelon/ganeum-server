package com.ganeum.server.global.config

import com.ganeum.server.puzzle.domain.PuzzleCalendar
import com.ganeum.server.puzzle.repository.AnswerRepository
import com.ganeum.server.word.repository.WordVectorRepository
import java.nio.file.Path
import java.time.Clock
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

/** 파일과 설정값으로 만드는 빈. 나머지는 @Service, @Repository, @Component로 등록한다. */
@Configuration
class GameConfig(private val props: GameProperties) {
    @Bean
    fun clock(): Clock = Clock.systemUTC()

    @Bean
    fun wordVectorRepository(): WordVectorRepository = WordVectorRepository.load(Path.of(props.dataDir))

    @Bean
    fun answerRepository(vectors: WordVectorRepository): AnswerRepository =
        AnswerRepository.load(Path.of(props.answersPath), vectors)

    @Bean
    fun puzzleCalendar(clock: Clock) = PuzzleCalendar(props.launchDate, clock)
}
