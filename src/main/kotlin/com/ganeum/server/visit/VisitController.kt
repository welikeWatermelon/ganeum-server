package com.ganeum.server.visit

import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestHeader
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController
import java.util.UUID

@RestController
class VisitController(private val visits: VisitLog) {
    @PostMapping("/v1/visits")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun visit(@RequestHeader("X-Install-Id") installId: UUID) = visits.record(installId)
}
