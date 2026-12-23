package com.terinit.rhythmicreader.data.export

import com.terinit.rhythmicreader.data.db.DailyReadingEvidenceEntity
import com.terinit.rhythmicreader.data.db.RecoverySessionEntity
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ResearchExporterTest {

    @Test
    fun exportsDailyEvidenceAndRecoverySessionsWithoutBookPaths() {
        val daily = ResearchExporter.toDailyRow(
            DailyReadingEvidenceEntity("2026-12-23", 3650L, 1_798_050_000_000L),
            qualifiedPages = 37,
        )
        val recovery = ResearchExporter.toRecoveryRow(
            RecoverySessionEntity(
                sessionId = "gate-ad-20261223-social-o4-reader",
                requiredActiveSeconds = 1800L,
                requiredQualifiedPages = 11,
                accumulatedActiveMs = 1_820_000L,
                status = "COMPLETE",
                createdAtEpochMs = 1_798_040_000_000L,
                completedAtEpochMs = 1_798_042_000_000L,
                expiresAtEpochMs = null,
                protocolVersion = 1,
            ),
            qualifiedPages = 12,
        )

        val json = ResearchExporter.toJson("1.3.2", 1_798_050_100_000L, listOf(daily), listOf(recovery))
        assertTrue(json.contains("\"schemaVersion\": 1"))
        assertTrue(json.contains("\"app\": \"rhythmic-reader\""))
        assertTrue(json.contains("\"verifiedActiveSeconds\": 3650"))
        assertTrue(json.contains("\"activeSeconds\": 1820"))
        assertFalse(json.contains("title"))
        assertFalse(json.contains("uri"))

        val csv = ResearchExporter.toCsv(listOf(daily))
        assertTrue(csv.contains("date_key,verified_active_seconds,qualified_pages,updated_at_ms"))
        assertTrue(csv.contains("2026-12-23,3650,37,1798050000000"))
    }
}
