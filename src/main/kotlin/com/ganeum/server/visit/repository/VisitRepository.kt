package com.ganeum.server.visit.repository

import java.time.LocalDate
import java.util.UUID
import org.springframework.jdbc.core.simple.JdbcClient
import org.springframework.stereotype.Repository

@Repository
class VisitRepository(private val jdbc: JdbcClient) {
    /** 기본 키가 중복을 막아 주므로 같은 날 여러 번 와도 한 줄이다. */
    fun save(installId: UUID, date: LocalDate) {
        jdbc.sql("INSERT OR IGNORE INTO visit (install_id, visit_date) VALUES (:id, :date)")
            .param("id", installId.toString()).param("date", date.toString()).update()
    }

    fun count(date: LocalDate): Int =
        jdbc.sql("SELECT COUNT(*) FROM visit WHERE visit_date = :date")
            .param("date", date.toString()).query(Int::class.java).single()

    fun countFirstVisitors(date: LocalDate): Int =
        jdbc.sql("SELECT COUNT(*) FROM ($FIRST_VISITORS)")
            .param("first", date.toString()).query(Int::class.java).single()

    /** first에 처음 온 사람 중 again에도 온 사람 수. */
    fun countReturned(first: LocalDate, again: LocalDate): Int =
        jdbc.sql("SELECT COUNT(*) FROM visit WHERE visit_date = :again AND install_id IN ($FIRST_VISITORS)")
            .param("first", first.toString()).param("again", again.toString()).query(Int::class.java).single()

    private companion object {
        const val FIRST_VISITORS = "SELECT install_id FROM visit GROUP BY install_id HAVING MIN(visit_date) = :first"
    }
}
