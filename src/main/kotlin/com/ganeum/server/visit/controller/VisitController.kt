package com.ganeum.server.visit.controller

import com.ganeum.server.visit.service.VisitService
import java.util.UUID
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestHeader
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController

@RestController
class VisitController(private val visitService: VisitService) {
    @PostMapping("/v1/visits")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun visit(@RequestHeader("X-Install-Id") installId: UUID) = visitService.record(installId)
}
