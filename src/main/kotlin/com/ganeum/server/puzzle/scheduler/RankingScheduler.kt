package com.ganeum.server.puzzle.scheduler

import com.ganeum.server.puzzle.domain.PuzzleCalendar
import com.ganeum.server.puzzle.service.RankingService
import org.slf4j.LoggerFactory
import org.springframework.boot.context.event.ApplicationReadyEvent
import org.springframework.context.event.EventListener
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Component

/** 매일 23시와 서버가 켜질 때 어제, 오늘, 내일 순위를 만들어 둔다. 정답 누락을 자정 전에 알아채는 역할도 한다. */
@Component
class RankingScheduler(private val calendar: PuzzleCalendar, private val rankings: RankingService) {
    private val log = LoggerFactory.getLogger(javaClass)

    @EventListener(ApplicationReadyEvent::class)
    fun onReady() {
        prepare()
    }

    @Scheduled(cron = CRON, zone = "Asia/Seoul")
    fun nightly() {
        prepare()
    }

    /** 내일 문제까지 준비됐으면 true. */
    fun prepare(): Boolean {
        val today = calendar.numberOf(calendar.today())
        rankings.evictBefore(today - 1)
        rankings.get(today - 1)
        rankings.get(today)
        val ready = rankings.get(today + 1) != null
        if (ready) log.info("{}번 문제까지 순위 준비 완료", today + 1)
        else log.error("{}번 문제의 정답이 없습니다. 정답 파일을 확인하세요", today + 1)
        return ready
    }

    companion object {
        const val CRON = "0 0 23 * * *"
    }
}
