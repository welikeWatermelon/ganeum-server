package com.malmoi.server

import com.malmoi.server.common.RateLimitProperties
import com.malmoi.server.puzzle.AnswerBook
import com.malmoi.server.puzzle.PuzzleCalendar
import com.malmoi.server.puzzle.PuzzleRankings
import com.malmoi.server.visit.VisitLog
import com.malmoi.server.word.WordVectors
import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.context.properties.ConfigurationProperties
import org.springframework.boot.context.properties.EnableConfigurationProperties
import org.springframework.boot.runApplication
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.scheduling.annotation.EnableScheduling
import java.nio.file.Path
import java.time.Clock
import java.time.LocalDate

@SpringBootApplication
@EnableConfigurationProperties(GameProperties::class, RateLimitProperties::class)
class Application

fun main(args: Array<String>) {
    runApplication<Application>(*args)
}

// 경로를 Path로 받으면 Spring이 "../"를 클래스패스 주소로 해석해 실패하므로 문자열로 받는다
@ConfigurationProperties("malmoi")
data class GameProperties(val dataDir: String, val answersPath: String, val launchDate: LocalDate, val dbPath: String)

@Configuration
@EnableScheduling
class GameConfig(private val props: GameProperties) {
    @Bean
    fun clock(): Clock = Clock.systemUTC()

    @Bean
    fun wordVectors(): WordVectors = WordVectors.load(Path.of(props.dataDir))

    @Bean
    fun answerBook(vectors: WordVectors): AnswerBook = AnswerBook.load(Path.of(props.answersPath), vectors)

    @Bean
    fun puzzleCalendar(clock: Clock) = PuzzleCalendar(props.launchDate, clock)

    @Bean
    fun puzzleRankings(vectors: WordVectors, answers: AnswerBook) = PuzzleRankings(vectors, answers)

    @Bean
    fun visitLog(clock: Clock) = VisitLog(Path.of(props.dbPath), clock)
}
