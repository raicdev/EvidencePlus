package bio.rai.evidencePlus.discord

import bio.rai.evidencePlus.config.PluginSettings
import bio.rai.evidencePlus.util.JsonUtil
import bio.rai.evidencePlus.util.TextUtil
import org.bukkit.Bukkit
import org.bukkit.plugin.java.JavaPlugin
import java.net.URI
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse
import java.time.Duration
import java.util.logging.Level

class DiscordWebhookClient(
    private val plugin: JavaPlugin,
    private val settingsProvider: () -> PluginSettings
) {
    private val client = HttpClient.newBuilder()
        .connectTimeout(Duration.ofSeconds(10))
        .build()

    private val maxRetries = 3
    private val retryDelayTicks = 40L
    private val discordDescriptionLimit = 4096
    private val discordFieldValueLimit = 1024

    fun sendReport(payload: ReportPayload) {
        val settings = settingsProvider()
        if (settings.webhookUrl.isBlank()) {
            return
        }
        sendWithRetry(payload, 1)
    }

    private fun sendWithRetry(payload: ReportPayload, attempt: Int) {
        Bukkit.getScheduler().runTaskAsynchronously(plugin, Runnable {
            val settings = settingsProvider()
            val ok = sendNow(settings, payload)
            if (!ok && attempt < maxRetries) {
                val delay = retryDelayTicks * attempt
                Bukkit.getScheduler().runTaskLaterAsynchronously(plugin, Runnable {
                    sendWithRetry(payload, attempt + 1)
                }, delay)
            }
        })
    }

    private fun sendNow(settings: PluginSettings, payload: ReportPayload): Boolean {
        return try {
            val json = buildJson(settings, payload)
            val request = HttpRequest.newBuilder()
                .uri(URI.create(settings.webhookUrl))
                .timeout(Duration.ofSeconds(15))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .build()
            val response = client.send(request, HttpResponse.BodyHandlers.ofString())
            val success = response.statusCode() in 200..299
            if (!success) {
                plugin.logger.warning("Discord webhook failed with status ${response.statusCode()}: ${response.body()}")
            }
            success
        } catch (ex: Exception) {
            plugin.logger.log(Level.WARNING, "Discord webhook send failed.", ex)
            false
        }
    }

    private fun buildJson(settings: PluginSettings, payload: ReportPayload): String {
        val fieldLimit = minOf(settings.maxFieldValueChars, discordFieldValueLimit)
        val descriptionLimit = minOf(settings.maxEmbedDescriptionChars, discordDescriptionLimit)
        val reporterValue = TextUtil.trimToMax(
            "${payload.reporterName} (${payload.reporterUuid})",
            fieldLimit
        )
        val targetId = payload.targetUuid?.toString() ?: "unknown"
        val targetValue = TextUtil.trimToMax(
            "${payload.targetName} ($targetId)",
            fieldLimit
        )
        val reasonValue = TextUtil.trimToMax(TextUtil.sanitizeMentions(payload.reason), fieldLimit)
        val locationValue = TextUtil.trimToMax(payload.location, fieldLimit)
        val timeValue = TextUtil.trimToMax(payload.time, fieldLimit)
        val serverValue = TextUtil.trimToMax(payload.serverName, fieldLimit)
        val quickActionsValue = TextUtil.trimToMax(payload.quickActions, fieldLimit)
        val descriptionValue = TextUtil.trimToMax(TextUtil.sanitizeMentions(payload.logs), descriptionLimit)

        val username = settings.webhookUsername
        val avatar = settings.webhookAvatarUrl
        val avatarJson = if (avatar.isNotBlank()) ",\"avatar_url\":\"${JsonUtil.escape(avatar)}\"" else ""
        val descriptionJson = if (descriptionValue.isNotBlank()) {
            "\"description\":\"${JsonUtil.escape(descriptionValue)}\","
        } else {
            ""
        }

        return buildString {
            append("{")
            append("\"username\":\"${JsonUtil.escape(username)}\"")
            append(avatarJson)
            append(",\"embeds\":[{")
            append("\"title\":\"New Report\",")
            append(descriptionJson)
            append("\"fields\":[")
            append(fieldJson("Reporter", reporterValue, true)).append(",")
            append(fieldJson("Target", targetValue, true)).append(",")
            append(fieldJson("Reason", reasonValue, false)).append(",")
            append(fieldJson("Location", locationValue, true)).append(",")
            append(fieldJson("Time", timeValue, true)).append(",")
            append(fieldJson("Server", serverValue, true)).append(",")
            append(fieldJson("Quick Actions", quickActionsValue, false))
            append("]")
            append("}]")
            append("}")
        }
    }

    private fun fieldJson(name: String, value: String, inline: Boolean): String {
        return "{\"name\":\"${JsonUtil.escape(name)}\",\"value\":\"${JsonUtil.escape(value)}\",\"inline\":$inline}"
    }
}
