package com.ganeum.server.global.ratelimit

import org.springframework.boot.context.properties.ConfigurationProperties

/** 통신사망에서는 여러 사람이 IP 하나를 같이 쓰므로 IP 한도를 기기 한도보다 넉넉하게 둔다. */
@ConfigurationProperties("ganeum.rate-limit")
data class RateLimitProperties(val perInstall: Int = 120, val perIp: Int = 600)
