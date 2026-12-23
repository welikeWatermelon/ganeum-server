package com.ganeum.server.global.config

import java.time.LocalDate
import org.springframework.boot.context.properties.ConfigurationProperties

// 경로를 Path로 받으면 Spring이 "../"를 클래스패스 주소로 해석해 실패하므로 문자열로 받는다
@ConfigurationProperties("ganeum")
data class GameProperties(val dataDir: String, val answersPath: String, val launchDate: LocalDate)
