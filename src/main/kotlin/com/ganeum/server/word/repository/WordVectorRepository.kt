package com.ganeum.server.word.repository

import java.math.RoundingMode
import java.nio.ByteOrder
import java.nio.channels.FileChannel
import java.nio.file.Files
import java.nio.file.Path

/**
 * 단어 벡터 전체를 배열 하나에 이어 붙여 들고 있다.
 * 벡터 길이를 미리 1로 맞춰 두었기 때문에 내적이 곧 코사인 유사도다.
 */
class WordVectorRepository private constructor(private val words: List<String>, private val values: FloatArray) {
    private val index: Map<String, Int> = HashMap<String, Int>(words.size * 2).apply {
        words.forEachIndexed { i, w -> put(w, i) }
    }

    val size: Int get() = words.size

    init {
        check(index.size == words.size) { "words.txt에 중복된 단어가 있습니다" }
    }

    fun indexOf(word: String): Int? = index[word]

    fun wordAt(i: Int): String = words[i]

    fun similarity(a: Int, b: Int): Double {
        var sum = 0.0
        val x = a * DIM
        val y = b * DIM
        for (k in 0 until DIM) sum += values[x + k].toDouble() * values[y + k]
        return sum
    }

    fun score(a: Int, b: Int): Double = toScore(similarity(a, b))

    companion object {
        const val DIM = 300

        fun toScore(similarity: Double): Double =
            (similarity * 100).toBigDecimal().setScale(2, RoundingMode.HALF_UP).toDouble()

        fun load(dir: Path): WordVectorRepository {
            val words = Files.readAllLines(dir.resolve("words.txt")).filter { it.isNotBlank() }
            FileChannel.open(dir.resolve("vectors.f32")).use { ch ->
                check(ch.size() == words.size.toLong() * DIM * Float.SIZE_BYTES) {
                    "words.txt(${words.size}개)와 vectors.f32(${ch.size()}바이트)의 크기가 맞지 않습니다"
                }
                val values = FloatArray(words.size * DIM)
                ch.map(FileChannel.MapMode.READ_ONLY, 0, ch.size())
                    .order(ByteOrder.LITTLE_ENDIAN).asFloatBuffer().get(values)
                return WordVectorRepository(words, values)
            }
        }
    }
}
