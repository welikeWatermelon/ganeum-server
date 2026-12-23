package com.ganeum.server.puzzle.controller

import com.ganeum.server.MutableClock
import com.ganeum.server.seoul
import com.jayway.jsonpath.JsonPath
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.test.context.TestConfiguration
import org.springframework.boot.test.system.CapturedOutput
import org.springframework.boot.test.system.OutputCaptureExtension
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Primary
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.ResultActions
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status

@SpringBootTest(
    properties = [
        "ganeum.data-dir=src/test/resources/data",
        "ganeum.answers-path=src/test/resources/data/answers.csv",
        "ganeum.launch-date=2026-12-26",
        "spring.datasource.url=jdbc:sqlite::memory:",
        "ganeum.rate-limit.per-install=1000",
        "ganeum.rate-limit.per-ip=1000",
    ],
)
@AutoConfigureMockMvc
@ExtendWith(OutputCaptureExtension::class)
class PuzzleControllerTest(@Autowired val mvc: MockMvc, @Autowired val clock: MutableClock) {

    @TestConfiguration
    class Config {
        @Bean @Primary
        fun testClock() = MutableClock(seoul("2026-12-26T21:00:00"))
    }

    @BeforeEach
    fun reset() {
        clock.now = seoul("2026-12-26T21:00:00")
    }

    private fun send(path: String, body: String? = null): ResultActions =
        mvc.perform(post("/v1/puzzles/$path").apply { body?.let { contentType(MediaType.APPLICATION_JSON).content(it) } })

    private fun guess(no: Int, word: String) = send("$no/guesses", """{"word":"$word"}""")

    private fun ResultActions.fails(http: Int, code: String) =
        andExpect(status().`is`(http)).andExpect(jsonPath("$.code").value(code))

    @Test
    fun `오늘의 문제 정보에는 오늘 정답을 짐작할 값이 없다`() {
        mvc.perform(get("/v1/puzzles/today")).andExpect(status().isOk)
            .andExpect(jsonPath("$.puzzleNo").value(1))
            .andExpect(jsonPath("$.date").value("2026-12-26"))
            .andExpect(jsonPath("$.nextPuzzleAt").value("2026-12-27T00:00:00+09:00"))
            .andExpect(jsonPath("$.serverTime").value("2026-12-26T21:00:00+09:00"))
            .andExpect(jsonPath("$.yesterdayAnswer").value(null as String?))
            .andExpect(jsonPath("$.length()").value(5))
    }

    @Test
    fun `추측하면 점수와 순위를 준다`() {
        guess(1, "증오").andExpect(status().isOk)
            .andExpect(jsonPath("$.word").value("증오"))
            .andExpect(jsonPath("$.score").value(39.08))
            .andExpect(jsonPath("$.rank").isNumber)
            .andExpect(jsonPath("$.correct").value(false))
    }

    @Test
    fun `정답을 맞히면 100점이고 순위는 없다`() {
        guess(1, "사랑").andExpect(jsonPath("$.correct").value(true))
            .andExpect(jsonPath("$.score").value(100.0))
            .andExpect(jsonPath("$.rank").value(null as Any?))
    }

    @Test
    fun `자정에 문제가 바뀌고 어제 문제는 계속 채점된다`() {
        clock.now = seoul("2026-12-26T23:59:59")
        mvc.perform(get("/v1/puzzles/today")).andExpect(jsonPath("$.puzzleNo").value(1))
        guess(2, "바다").fails(404, "PUZZLE_NOT_FOUND")

        clock.now = seoul("2026-12-27T00:00:00")
        mvc.perform(get("/v1/puzzles/today")).andExpect(jsonPath("$.puzzleNo").value(2))
        guess(1, "증오").andExpect(jsonPath("$.score").value(39.08))
        guess(2, "꽈리고추").andExpect(jsonPath("$.score").value(53.23))
    }

    @Test
    fun `그제 문제는 닫힌다`() {
        clock.now = seoul("2026-12-28T00:00:00")
        guess(1, "증오").fails(410, "PUZZLE_CLOSED")
    }

    @Test
    fun `내일 문제와 없는 문제는 똑같이 답한다`() {
        val a = guess(2, "바다").fails(404, "PUZZLE_NOT_FOUND").andReturn().response.contentAsString
        val b = guess(999, "바다").fails(404, "PUZZLE_NOT_FOUND").andReturn().response.contentAsString
        assertThat(a.replace("/2/", "/N/")).isEqualTo(b.replace("/999/", "/N/"))
        guess(0, "바다").fails(404, "PUZZLE_NOT_FOUND")
    }

    @Test
    fun `정답이 준비되지 않은 날은 503이다`() {
        clock.now = seoul("2026-12-29T12:00:00")
        mvc.perform(get("/v1/puzzles/today")).andExpect(status().isServiceUnavailable)
            .andExpect(jsonPath("$.code").value("PUZZLE_NOT_READY"))
        clock.now = seoul("2026-12-25T12:00:00")
        mvc.perform(get("/v1/puzzles/today")).andExpect(jsonPath("$.code").value("PUZZLE_NOT_READY"))
    }

    @Test
    fun `잘못된 입력을 구분한다`() {
        guess(1, "없는단어").fails(422, "UNKNOWN_WORD")
        guess(1, "love").fails(400, "INVALID_WORD")
        send("1/guesses", "{}").fails(400, "INVALID_REQUEST")
        send("1/guesses", "{").fails(400, "INVALID_REQUEST")
    }

    @Test
    fun `방문 기록은 올바른 기기 ID만 받는다`() {
        mvc.perform(post("/v1/visits").header("X-Install-Id", "0b8f6f0e-3c1b-4a3e-9a51-0d2f5a1c7e11")).andExpect(status().isNoContent)
        mvc.perform(post("/v1/visits").header("X-Install-Id", "abc")).fails(400, "INVALID_REQUEST")
        mvc.perform(post("/v1/visits")).fails(400, "INVALID_REQUEST")
    }

    @Test
    fun `깨진 multipart 요청도 서버 오류가 되지 않는다`() {
        mvc.perform(post("/v1/puzzles/1/guesses").contentType("multipart/form-data").content("x"))
            .andExpect(status().isUnsupportedMediaType)
    }

    @Test
    fun `어제 정답은 자정이 지나야 알려준다`() {
        clock.now = seoul("2026-12-26T23:59:59")
        mvc.perform(get("/v1/puzzles/today")).andExpect(jsonPath("$.puzzleNo").value(1))
            .andExpect(jsonPath("$.yesterdayAnswer").value(null as String?))
        clock.now = seoul("2026-12-27T00:00:00")
        mvc.perform(get("/v1/puzzles/today")).andExpect(jsonPath("$.puzzleNo").value(2))
            .andExpect(jsonPath("$.yesterdayAnswer").value("사랑"))
    }

    @Test
    fun `정답을 알려주는 주소는 없다`() {
        send("1/give-up").andExpect(status().isNotFound)
    }

    @Test
    fun `힌트는 10위 단어 하나만 준다`() {
        val words = send("1/neighbors", """{"answer":"사랑"}""").andReturn().response.contentAsString
        val tenth = JsonPath.read<String>(words, "$.words[9].word")
        send("1/hint").andExpect(status().isOk)
            .andExpect(jsonPath("$.rank").value(10))
            .andExpect(jsonPath("$.word").value(tenth))
            .andExpect(jsonPath("$.length()").value(2))
        send("2/hint").fails(404, "PUZZLE_NOT_FOUND")
    }

    @Test
    fun `상위 단어는 정답을 아는 사람만 본다`() {
        send("1/neighbors", """{"answer":"증오"}""").fails(403, "ANSWER_MISMATCH")
        send("1/neighbors", """{"answer":"사랑"}""").andExpect(status().isOk)
            .andExpect(jsonPath("$.answer").value("사랑"))
            .andExpect(jsonPath("$.words.length()").value(19))
            .andExpect(jsonPath("$.words[0].rank").value(1))
    }

    @Test
    fun `맞히기 전 응답과 로그에는 정답이 없다`(output: CapturedOutput) {
        val answer = "사랑"
        val bodies = listOf(
            mvc.perform(get("/v1/puzzles/today")), guess(1, "증오"), guess(1, "친구"), guess(1, "없는단어"), guess(1, "x"),
            guess(2, "바다"), send("1/hint"), send("1/neighbors", """{"answer":"증오"}"""), send("1/guesses", "{"),
        ).map { it.andReturn().response.let { r -> r.contentAsString + r.headerNames.map(r::getHeaders) } }
        assertThat(bodies).allSatisfy { assertThat(it).doesNotContain(answer) }

        guess(1, answer)
        send("1/neighbors", """{"answer":"$answer"}""")
        send("1/guesses", """{"word":"$answer" """)
        assertThat(output.all).doesNotContain(answer)
    }
}
