package bio.rai.evidencePlus.config

import org.bukkit.plugin.java.JavaPlugin

data class PluginSettings(
    val serverName: String,
    val webhookUrl: String,
    val webhookUsername: String,
    val webhookAvatarUrl: String,
    val cooldownSeconds: Long,
    val mergeWindowSeconds: Long,
    val allowOfflineTarget: Boolean,
    val allowSelfReport: Boolean,
    val maxReasonLength: Int,
    val logWindowSeconds: Long,
    val maxEntriesPerType: Int,
    val includeReporterLogs: Boolean,
    val captureChat: Boolean,
    val captureBlocks: Boolean,
    val captureInventory: Boolean,
    val captureCommands: Boolean,
    val maxEmbedDescriptionChars: Int,
    val maxFieldValueChars: Int,
    val storageMode: StorageMode,
    val jsonlDir: String,
    val retentionDays: Int,
    val maxFiles: Int,
    val messages: Messages
) {
    data class Messages(
        val prefix: String,
        val reportSent: String,
        val cooldown: String,
        val invalidTarget: String,
        val selfReportDenied: String,
        val noPermission: String,
        val playersOnly: String,
        val reportUsage: String,
        val reportExample: String,
        val reloadDone: String,
        val lookupEmpty: String
    )
}

enum class StorageMode {
    MEMORY,
    JSONL;

    companion object {
        fun from(value: String): StorageMode {
            return when (value.trim().lowercase()) {
                "jsonl" -> JSONL
                else -> MEMORY
            }
        }
    }
}

object SettingsLoader {
    private const val DEFAULT_WEBHOOK_PLACEHOLDER = "https://discord.com/api/webhooks/..."

    fun load(plugin: JavaPlugin): PluginSettings {
        val cfg = plugin.config
        val rawWebhookUrl = cfg.getString("webhook.url") ?: ""
        val webhookUrl = if (rawWebhookUrl.isBlank() || rawWebhookUrl == DEFAULT_WEBHOOK_PLACEHOLDER) {
            plugin.logger.warning("Discord webhook URL is not set. Webhook sending is disabled.")
            ""
        } else {
            rawWebhookUrl
        }
        val messages = PluginSettings.Messages(
            prefix = cfg.getString("messages.prefix") ?: "&7[&bEvidence+&7] ",
            reportSent = cfg.getString("messages.reportSent") ?: "&aReported &f{target}&a. Thanks.",
            cooldown = cfg.getString("messages.cooldown") ?: "&cWait {seconds}s before reporting again.",
            invalidTarget = cfg.getString("messages.invalidTarget") ?: "&cPlayer not found or offline.",
            selfReportDenied = cfg.getString("messages.selfReportDenied") ?: "&cYou can't report yourself.",
            noPermission = cfg.getString("messages.noPermission") ?: "&cNo permission.",
            playersOnly = cfg.getString("messages.playersOnly") ?: "&cThis command can only be used by players.",
            reportUsage = cfg.getString("messages.reportUsage") ?: "&eUsage: &f/report <player> <reason...>",
            reportExample = cfg.getString("messages.reportExample") ?: "&7Example: &f/report Steve griefing my base",
            reloadDone = cfg.getString("messages.reloadDone") ?: "&aConfig reloaded.",
            lookupEmpty = cfg.getString("messages.lookupEmpty") ?: "&7No recent logs."
        )
        return PluginSettings(
            serverName = cfg.getString("serverName") ?: "Server",
            webhookUrl = webhookUrl,
            webhookUsername = cfg.getString("webhook.username") ?: "EvidencePlus",
            webhookAvatarUrl = cfg.getString("webhook.avatarUrl") ?: "",
            cooldownSeconds = cfg.getLong("report.cooldownSeconds", 60L),
            mergeWindowSeconds = cfg.getLong("report.mergeWindowSeconds", 120L),
            allowOfflineTarget = cfg.getBoolean("report.allowOfflineTarget", false),
            allowSelfReport = cfg.getBoolean("report.allowSelfReport", false),
            maxReasonLength = cfg.getInt("report.maxReasonLength", 200),
            logWindowSeconds = cfg.getLong("logs.windowSeconds", 180L),
            maxEntriesPerType = cfg.getInt("logs.maxEntriesPerType", 60),
            includeReporterLogs = cfg.getBoolean("logs.includeReporterLogs", false),
            captureChat = cfg.getBoolean("logs.capture.chat", true),
            captureBlocks = cfg.getBoolean("logs.capture.blocks", true),
            captureInventory = cfg.getBoolean("logs.capture.inventory", false),
            captureCommands = cfg.getBoolean("logs.capture.commands", false),
            maxEmbedDescriptionChars = cfg.getInt("limits.maxEmbedDescriptionChars", 3500),
            maxFieldValueChars = cfg.getInt("limits.maxFieldValueChars", 900),
            storageMode = StorageMode.from(cfg.getString("storage.mode") ?: "memory"),
            jsonlDir = cfg.getString("storage.jsonlDir") ?: "reports",
            retentionDays = cfg.getInt("storage.retentionDays", 7),
            maxFiles = cfg.getInt("storage.maxFiles", 200),
            messages = messages
        )
    }
}
