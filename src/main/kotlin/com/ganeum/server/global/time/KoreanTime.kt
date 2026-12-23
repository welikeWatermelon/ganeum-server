package com.ganeum.server.global.time

import java.time.ZoneId

/** 문제와 방문 기록 모두 한국 자정에 날짜가 바뀐다. */
val KOREA: ZoneId = ZoneId.of("Asia/Seoul")
