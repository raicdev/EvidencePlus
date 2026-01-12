package bio.rai.evidencePlus.log

import bio.rai.evidencePlus.util.JsonUtil
import bio.rai.evidencePlus.util.TimeUtil
import java.time.ZoneId
import java.util.UUID

interface LogEntry {
    val timeMillis: Long
    val playerUuid: UUID
    val playerName: String
    fun formatLine(zoneId: ZoneId): String
    fun toJsonLine(): String
}

data class ChatLogEntry(
    override val timeMillis: Long,
    override val playerUuid: UUID,
    override val playerName: String,
    val message: String
) : LogEntry {
    override fun formatLine(zoneId: ZoneId): String {
        val time = TimeUtil.formatLineTime(timeMillis, zoneId)
        return "[$time] Chat: $message"
    }

    override fun toJsonLine(): String {
        return "{\"type\":\"chat\",\"time\":$timeMillis,\"playerUuid\":\"${playerUuid}\"," +
            "\"playerName\":\"${JsonUtil.escape(playerName)}\",\"message\":\"${JsonUtil.escape(message)}\"}"
    }
}

data class BlockLogEntry(
    override val timeMillis: Long,
    override val playerUuid: UUID,
    override val playerName: String,
    val action: String,
    val world: String,
    val x: Int,
    val y: Int,
    val z: Int,
    val blockType: String
) : LogEntry {
    override fun formatLine(zoneId: ZoneId): String {
        val time = TimeUtil.formatLineTime(timeMillis, zoneId)
        return "[$time] Block $action: $blockType @ $world $x $y $z"
    }

    override fun toJsonLine(): String {
        return "{\"type\":\"block_${action.lowercase()}\",\"time\":$timeMillis,\"playerUuid\":\"${playerUuid}\"," +
            "\"playerName\":\"${JsonUtil.escape(playerName)}\",\"world\":\"${JsonUtil.escape(world)}\"," +
            "\"x\":$x,\"y\":$y,\"z\":$z,\"blockType\":\"${JsonUtil.escape(blockType)}\"}"
    }
}

data class InventoryLogEntry(
    override val timeMillis: Long,
    override val playerUuid: UUID,
    override val playerName: String,
    val action: String,
    val inventoryType: String,
    val detail: String,
    val world: String?,
    val x: Int?,
    val y: Int?,
    val z: Int?
) : LogEntry {
    override fun formatLine(zoneId: ZoneId): String {
        val time = TimeUtil.formatLineTime(timeMillis, zoneId)
        val location = if (world != null && x != null && y != null && z != null) {
            " @ $world $x $y $z"
        } else {
            ""
        }
        val extra = if (detail.isNotBlank()) " ($detail)" else ""
        return "[$time] Inventory $action: $inventoryType$extra$location"
    }

    override fun toJsonLine(): String {
        val worldValue = world?.let { "\"${JsonUtil.escape(it)}\"" } ?: "null"
        val xValue = x?.toString() ?: "null"
        val yValue = y?.toString() ?: "null"
        val zValue = z?.toString() ?: "null"
        return "{\"type\":\"inventory_${action.lowercase()}\",\"time\":$timeMillis,\"playerUuid\":\"${playerUuid}\"," +
            "\"playerName\":\"${JsonUtil.escape(playerName)}\",\"inventoryType\":\"${JsonUtil.escape(inventoryType)}\"," +
            "\"detail\":\"${JsonUtil.escape(detail)}\",\"world\":$worldValue,\"x\":$xValue,\"y\":$yValue,\"z\":$zValue}"
    }
}

data class CommandLogEntry(
    override val timeMillis: Long,
    override val playerUuid: UUID,
    override val playerName: String,
    val command: String
) : LogEntry {
    override fun formatLine(zoneId: ZoneId): String {
        val time = TimeUtil.formatLineTime(timeMillis, zoneId)
        return "[$time] Command: $command"
    }

    override fun toJsonLine(): String {
        return "{\"type\":\"command\",\"time\":$timeMillis,\"playerUuid\":\"${playerUuid}\"," +
            "\"playerName\":\"${JsonUtil.escape(playerName)}\",\"command\":\"${JsonUtil.escape(command)}\"}"
    }
}
