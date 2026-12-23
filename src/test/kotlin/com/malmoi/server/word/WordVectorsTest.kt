package com.malmoi.server.word

import com.malmoi.server.testVectors
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource
import java.nio.file.Files
import java.nio.file.Path

class WordVectorsTest {
    @ParameterizedTest
    @CsvSource("사랑,증오,39.08", "행동,행동하다,17.76", "깨소금,꽈리고추,53.23")
    fun `기획 기준값과 점수가 같다`(a: String, b: String, expected: Double) {
        val v = testVectors
        assertThat(v.score(v.indexOf(a)!!, v.indexOf(b)!!)).isEqualTo(expected)
        assertThat(v.score(v.indexOf(b)!!, v.indexOf(a)!!)).isEqualTo(expected)
    }

    @Test
    fun `없는 단어는 null이다`() {
        assertThat(testVectors.indexOf("없는단어")).isNull()
    }

    @Test
    fun `단어 수와 벡터 크기가 다르면 서버를 띄우지 않는다`(@TempDir dir: Path) {
        Files.writeString(dir.resolve("words.txt"), "사랑\n증오\n")
        Files.write(dir.resolve("vectors.f32"), ByteArray(1200))
        assertThatThrownBy { WordVectors.load(dir) }.isInstanceOf(IllegalStateException::class.java)
    }
}
