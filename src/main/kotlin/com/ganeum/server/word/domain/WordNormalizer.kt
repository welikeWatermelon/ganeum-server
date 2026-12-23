package com.ganeum.server.word.domain

import java.text.Normalizer

private val PLAYABLE = Regex("[가-힣]{1,20}")

/** 아이폰에서 '사랑'이 자모로 풀려 올 수 있어 NFC로 합친다. 한글 1~20자가 아니면 null. */
fun normalizeWord(raw: String): String? =
    Normalizer.normalize(raw.trim(), Normalizer.Form.NFC).takeIf(PLAYABLE::matches)
