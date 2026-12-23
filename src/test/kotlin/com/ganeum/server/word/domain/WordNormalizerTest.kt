package com.ganeum.server.word.domain

import java.text.Normalizer
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.ValueSource

class WordNormalizerTest {
    @Test
    fun `풀어쓴 한글과 앞뒤 공백을 정리한다`() {
        val nfd = Normalizer.normalize("사랑", Normalizer.Form.NFD)
        assertThat(normalizeWord("  $nfd ")).isEqualTo("사랑")
    }

    @ParameterizedTest
    @ValueSource(strings = ["", " ", "love", "ㅋㅋ", "사 랑", "사랑1", "가가가가가가가가가가가가가가가가가가가가가"])
    fun `한글 1자에서 20자가 아니면 null이다`(raw: String) {
        assertThat(normalizeWord(raw)).isNull()
    }
}
