package com.terinit.rhythmicreader.data.export

import com.terinit.rhythmicreader.data.db.DailyReadingEvidenceEntity
import com.terinit.rhythmicreader.data.db.RecoverySessionEntity

data class ReaderDailyExportRow(
    val dateKey: String,
    val verifiedActiveSeconds: Long,
    val qualifiedPages: Int,
    val updatedAtEpochMs: Long,
)

data class ReaderRecoveryExportRow(
    val sessionId: String,
    val protocolVersion: Int,
    val status: String,
    val requiredActiveSeconds: Long,
    val requiredQualifiedPages: Int,
    val activeSeconds: Long,
    val qualifiedPages: Int,
    val createdAtEpochMs: Long,
    val completedAtEpochMs: Long?,
)

/**
 * Privacy-preserving local research export (JSON & CSV) for TER-RES-RHY-2027-001.
 * Excludes PDF file paths, document bytes, book titles, and annotations.
 */
object ResearchExporter {

    fun toDailyRow(entity: DailyReadingEvidenceEntity, qualifiedPages: Int) =
        ReaderDailyExportRow(
            dateKey = entity.dateKey,
            verifiedActiveSeconds = entity.verifiedActiveSeconds,
            qualifiedPages = qualifiedPages,
            updatedAtEpochMs = entity.updatedAtEpochMs,
        )

    fun toRecoveryRow(entity: RecoverySessionEntity, qualifiedPages: Int) =
        ReaderRecoveryExportRow(
            sessionId = entity.sessionId,
            protocolVersion = entity.protocolVersion,
            status = entity.status,
            requiredActiveSeconds = entity.requiredActiveSeconds,
            requiredQualifiedPages = entity.requiredQualifiedPages,
            activeSeconds = entity.accumulatedActiveMs / 1000L,
            qualifiedPages = qualifiedPages,
            createdAtEpochMs = entity.createdAtEpochMs,
            completedAtEpochMs = entity.completedAtEpochMs,
        )

    fun toJson(
        appVersion: String,
        exportedAtEpochMs: Long,
        dailyEvidence: List<ReaderDailyExportRow>,
        recoverySessions: List<ReaderRecoveryExportRow>,
    ): String {
        val sb = StringBuilder()
        sb.append("{\n")
        sb.append("  \"schemaVersion\": 1,\n")
        sb.append("  \"app\": \"rhythmic-reader\",\n")
        sb.append("  \"appVersion\": \"").append(jsonEscape(appVersion)).append("\",\n")
        sb.append("  \"exportedAt\": ").append(exportedAtEpochMs).append(",\n")
        sb.append("  \"dailyEvidence\": [\n")
        dailyEvidence.forEachIndexed { idx, row ->
            sb.append("    {\n")
            sb.append("      \"dateKey\": \"").append(jsonEscape(row.dateKey)).append("\",\n")
            sb.append("      \"verifiedActiveSeconds\": ").append(row.verifiedActiveSeconds).append(",\n")
            sb.append("      \"qualifiedPages\": ").append(row.qualifiedPages).append(",\n")
            sb.append("      \"updatedAtEpochMs\": ").append(row.updatedAtEpochMs).append("\n")
            sb.append("    }")
            if (idx < dailyEvidence.lastIndex) sb.append(',')
            sb.append('\n')
        }
        sb.append("  ],\n")
        sb.append("  \"recoverySessions\": [\n")
        recoverySessions.forEachIndexed { idx, row ->
            sb.append("    {\n")
            sb.append("      \"sessionId\": \"").append(jsonEscape(row.sessionId)).append("\",\n")
            sb.append("      \"protocolVersion\": ").append(row.protocolVersion).append(",\n")
            sb.append("      \"status\": \"").append(jsonEscape(row.status)).append("\",\n")
            sb.append("      \"requiredActiveSeconds\": ").append(row.requiredActiveSeconds).append(",\n")
            sb.append("      \"requiredQualifiedPages\": ").append(row.requiredQualifiedPages).append(",\n")
            sb.append("      \"activeSeconds\": ").append(row.activeSeconds).append(",\n")
            sb.append("      \"qualifiedPages\": ").append(row.qualifiedPages).append(",\n")
            sb.append("      \"createdAtEpochMs\": ").append(row.createdAtEpochMs).append(",\n")
            sb.append("      \"completedAtEpochMs\": ").append(row.completedAtEpochMs ?: "null").append("\n")
            sb.append("    }")
            if (idx < recoverySessions.lastIndex) sb.append(',')
            sb.append('\n')
        }
        sb.append("  ]\n")
        sb.append("}\n")
        return sb.toString()
    }

    fun toCsv(dailyEvidence: List<ReaderDailyExportRow>): String {
        val sb = StringBuilder()
        sb.appendLine("date_key,verified_active_seconds,qualified_pages,updated_at_ms")
        for (row in dailyEvidence) {
            sb.appendLine(
                listOf(
                    row.dateKey,
                    row.verifiedActiveSeconds.toString(),
                    row.qualifiedPages.toString(),
                    row.updatedAtEpochMs.toString(),
                ).joinToString(",") { csvEscape(it) }
            )
        }
        return sb.toString()
    }

    private fun jsonEscape(raw: String): String = buildString(raw.length) {
        for (ch in raw) {
            when (ch) {
                '\\' -> append("\\\\")
                '"' -> append("\\\"")
                '\b' -> append("\\b")
                '\u000C' -> append("\\f")
                '\n' -> append("\\n")
                '\r' -> append("\\r")
                '\t' -> append("\\t")
                else -> if (ch.code < 0x20) append("\\u%04x".format(ch.code)) else append(ch)
            }
        }
    }

    private fun csvEscape(raw: String): String =
        if (raw.any { it == ',' || it == '"' || it == '\n' || it == '\r' }) {
            "\"${raw.replace("\"", "\"\"")}\""
        } else {
            raw
        }
}
