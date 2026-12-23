package com.malmoi.server.visit

import com.malmoi.server.puzzle.PuzzleCalendar
import java.nio.file.Files
import java.nio.file.Path
import java.sql.Connection
import java.sql.DriverManager
import java.time.Clock
import java.time.LocalDate
import java.util.UUID

/**
 * 재방문율을 재기 위한 익명 기록. 앱이 만든 무작위 ID와 날짜만 남긴다.
 * 표 하나를 서버 한 대가 쓰므로 DB 서버 없이 SQLite 파일로 충분하다.
 */
class VisitLog(path: Path, private val clock: Clock) {
    private val url = "jdbc:sqlite:$path"

    init {
        path.toAbsolutePath().parent?.let(Files::createDirectories)
        connect {
            createStatement().use {
                it.execute("PRAGMA journal_mode=WAL")
                it.execute("CREATE TABLE IF NOT EXISTS visit (install_id TEXT NOT NULL, visit_date TEXT NOT NULL, PRIMARY KEY (install_id, visit_date)) WITHOUT ROWID")
                it.execute("CREATE INDEX IF NOT EXISTS visit_by_date ON visit (visit_date)")
            }
        }
    }

    /** 기본 키가 중복을 막아 주므로 같은 날 여러 번 와도 한 줄이다. */
    fun record(installId: UUID) {
        val today = LocalDate.ofInstant(clock.instant(), PuzzleCalendar.ZONE)
        connect {
            prepareStatement("INSERT OR IGNORE INTO visit (install_id, visit_date) VALUES (?, ?)").use {
                it.setString(1, installId.toString())
                it.setString(2, today.toString())
                it.executeUpdate()
            }
        }
    }

    fun count(date: LocalDate): Int = connect {
        prepareStatement("SELECT COUNT(*) FROM visit WHERE visit_date = ?").use {
            it.setString(1, date.toString())
            it.executeQuery().use { rs -> rs.next(); rs.getInt(1) }
        }
    }

    /** 그날 처음 온 사람 중 다음 날 다시 온 비율. 처음 온 사람이 없으면 null. */
    fun nextDayRetention(date: LocalDate): Double? = connect {
        prepareStatement(
            """
            WITH first AS (SELECT install_id FROM visit GROUP BY install_id HAVING MIN(visit_date) = ?)
            SELECT COUNT(*), COUNT(v.install_id)
            FROM first LEFT JOIN visit v ON v.install_id = first.install_id AND v.visit_date = ?
            """.trimIndent(),
        ).use {
            it.setString(1, date.toString())
            it.setString(2, date.plusDays(1).toString())
            it.executeQuery().use { rs ->
                rs.next()
                if (rs.getInt(1) == 0) null else rs.getInt(2).toDouble() / rs.getInt(1)
            }
        }
    }

    private fun <T> connect(block: Connection.() -> T): T =
        DriverManager.getConnection(url).use {
            it.createStatement().use { s -> s.execute("PRAGMA busy_timeout=3000") }
            it.block()
        }
}
