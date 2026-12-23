package com.ganeum.server.puzzle.repository

import com.ganeum.server.testVectors
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.Test

class AnswerRepositoryTest {
    @Test
    fun `번호로 정답을 찾는다`() {
        val book = AnswerRepository.parse(listOf("# 설명", "", "1,사랑", "2, 커피 "), testVectors)
        assertThat(book.answerIndex(2)).isEqualTo(testVectors.indexOf("커피"))
        assertThat(book.answerIndex(3)).isNull()
    }

    @Test
    fun `잘못된 줄은 단어 없이 줄 번호로만 알린다`() {
        for (bad in listOf("2,비밀정답", "1,커피", "x,커피", "비밀정답")) {
            assertThatThrownBy { AnswerRepository.parse(listOf("1,사랑", bad), testVectors) }
                .hasMessageContaining("2번째 줄")
                .hasMessageNotContaining("비밀정답")
                .hasMessageNotContaining("커피")
        }
    }

    @Test
    fun `문자열로 바꿔도 정답이 보이지 않는다`() {
        assertThat(AnswerRepository.parse(listOf("1,사랑"), testVectors).toString()).doesNotContain("사랑")
    }
}
