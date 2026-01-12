package bio.rai.evidencePlus.discord

import java.util.UUID

data class ReportPayload(
    val reporterName: String,
    val reporterUuid: UUID,
    val targetName: String,
    val targetUuid: UUID?,
    val reason: String,
    val location: String,
    val time: String,
    val serverName: String,
    val quickActions: String,
    val logs: String
)
