package bio.rai.evidencePlus.report

import bio.rai.evidencePlus.config.PluginSettings
import bio.rai.evidencePlus.discord.DiscordWebhookClient
import bio.rai.evidencePlus.discord.ReportPayload
import bio.rai.evidencePlus.log.LogManager
import bio.rai.evidencePlus.util.TimeUtil
import org.bukkit.Bukkit
import org.bukkit.Location
import org.bukkit.OfflinePlayer
import org.bukkit.entity.Player
import org.bukkit.plugin.java.JavaPlugin
import java.time.ZoneId
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

class ReportService(
    private val plugin: JavaPlugin,
    private val logManager: LogManager,
    private val webhookClient: DiscordWebhookClient,
    private val settingsProvider: () -> PluginSettings
) {
    private val cooldowns = ConcurrentHashMap<UUID, Long>()
    private val pendingReports = ConcurrentHashMap<ReportKey, PendingReport>()

    fun submitReport(
        reporter: Player,
        target: OfflinePlayer,
        targetLocation: Location?,
        reason: String
    ): ReportResult {
        val settings = settingsProvider()
        val now = System.currentTimeMillis()
        val targetId = target.uniqueId.toString()
        val key = ReportKey(reporter.uniqueId, targetId)

        val pending = pendingReports[key]
        if (pending != null) {
            val withinWindow = now - pending.createdAt <= settings.mergeWindowSeconds * 1000L
            if (withinWindow) {
                synchronized(pending) {
                    pending.reasons.add(ReasonEntry(now, reason))
                    pending.lastUpdated = now
                }
                updateCooldown(reporter, settings)
                return ReportResult(ReportStatus.ACCEPTED, 0)
            }
            pending.task?.cancel()
            pendingReports.remove(key)
        }

        if (!reporter.hasPermission("evidenceplus.report.bypasscooldown")) {
            val nextAllowed = cooldowns[reporter.uniqueId] ?: 0L
            if (now < nextAllowed) {
                val secondsLeft = ((nextAllowed - now) / 1000L).coerceAtLeast(1)
                return ReportResult(ReportStatus.COOLDOWN, secondsLeft)
            }
        }

        val reasons = mutableListOf(ReasonEntry(now, reason))
        val pendingReport = PendingReport(
            reporterUuid = reporter.uniqueId,
            reporterName = reporter.name,
            targetUuid = target.uniqueId,
            targetName = target.name ?: "unknown",
            targetLocation = targetLocation,
            createdAt = now,
            lastUpdated = now,
            reasons = reasons,
            task = null
        )
        pendingReports[key] = pendingReport
        scheduleSend(key, pendingReport, settings)
        updateCooldown(reporter, settings)
        return ReportResult(ReportStatus.ACCEPTED, 0)
    }

    private fun updateCooldown(reporter: Player, settings: PluginSettings) {
        if (!reporter.hasPermission("evidenceplus.report.bypasscooldown")) {
            val nextAllowed = System.currentTimeMillis() + settings.cooldownSeconds * 1000L
            cooldowns[reporter.uniqueId] = nextAllowed
        }
    }

    private fun scheduleSend(key: ReportKey, pending: PendingReport, settings: PluginSettings) {
        val delayTicks = (settings.mergeWindowSeconds * 20L).coerceAtLeast(0L)
        if (delayTicks == 0L) {
            sendNow(key, pending)
            return
        }
        val task = Bukkit.getScheduler().runTaskLaterAsynchronously(plugin, Runnable {
            sendNow(key, pending)
        }, delayTicks)
        pending.task = task
    }

    private fun sendNow(key: ReportKey, pending: PendingReport) {
        val removed = pendingReports.remove(key, pending)
        if (!removed) {
            return
        }
        val settings = settingsProvider()
        val zoneId = ZoneId.systemDefault()
        val payload = synchronized(pending) {
            buildPayload(settings, pending, zoneId)
        }
        webhookClient.sendReport(payload)
    }

    private fun buildPayload(
        settings: PluginSettings,
        pending: PendingReport,
        zoneId: ZoneId
    ): ReportPayload {
        val locationString = formatLocation(pending.targetLocation)
        val quickActions = if (pending.targetLocation != null) {
            val loc = pending.targetLocation
            "```/tp ${loc.blockX} ${loc.blockY} ${loc.blockZ}```"
        } else {
            "```/tp <x> <y> <z>```"
        }
        val reasonText = formatReasons(pending.reasons, zoneId)
        val logText = formatLogs(settings, pending, zoneId)
        val timeText = TimeUtil.formatTimestamp(System.currentTimeMillis(), zoneId)

        return ReportPayload(
            reporterName = pending.reporterName,
            reporterUuid = pending.reporterUuid,
            targetName = pending.targetName,
            targetUuid = pending.targetUuid,
            reason = reasonText,
            location = locationString,
            time = timeText,
            serverName = settings.serverName,
            quickActions = quickActions,
            logs = logText
        )
    }

    private fun formatReasons(reasons: List<ReasonEntry>, zoneId: ZoneId): String {
        if (reasons.isEmpty()) return "No reason provided."
        if (reasons.size == 1) return reasons.first().text
        val sb = StringBuilder()
        reasons.forEachIndexed { index, entry ->
            val time = TimeUtil.formatLineTime(entry.timeMillis, zoneId)
            sb.append("${index + 1}. [$time] ${entry.text}")
            if (index < reasons.size - 1) sb.append("\n")
        }
        return sb.toString()
    }

    private fun formatLogs(settings: PluginSettings, pending: PendingReport, zoneId: ZoneId): String {
        val windowMillis = settings.logWindowSeconds * 1000L
        val sb = StringBuilder()

        val targetLines = pending.targetUuid?.let { logManager.getRecentLines(it, windowMillis, zoneId) } ?: emptyList()
        if (targetLines.isNotEmpty()) {
            sb.append("Target logs (last ").append(settings.logWindowSeconds).append("s):\n")
            targetLines.forEach { sb.append(it).append("\n") }
        }

        if (settings.includeReporterLogs) {
            val reporterLines = logManager.getRecentLines(pending.reporterUuid, windowMillis, zoneId)
            if (reporterLines.isNotEmpty()) {
                if (sb.isNotEmpty()) sb.append("\n")
                sb.append("Reporter logs (last ").append(settings.logWindowSeconds).append("s):\n")
                reporterLines.forEach { sb.append(it).append("\n") }
            }
        }

        if (sb.isEmpty()) {
            return "No recent logs."
        }
        return sb.toString().trimEnd()
    }

    private fun formatLocation(location: Location?): String {
        if (location == null || location.world == null) return "Unknown"
        return "${location.world!!.name} ${location.blockX} ${location.blockY} ${location.blockZ}"
    }
}

data class ReportKey(
    val reporterUuid: UUID,
    val targetId: String
)

data class PendingReport(
    val reporterUuid: UUID,
    val reporterName: String,
    val targetUuid: UUID?,
    val targetName: String,
    val targetLocation: Location?,
    val createdAt: Long,
    var lastUpdated: Long,
    val reasons: MutableList<ReasonEntry>,
    var task: org.bukkit.scheduler.BukkitTask?
)

data class ReasonEntry(val timeMillis: Long, val text: String)

enum class ReportStatus {
    ACCEPTED,
    COOLDOWN
}

data class ReportResult(val status: ReportStatus, val secondsLeft: Long)
