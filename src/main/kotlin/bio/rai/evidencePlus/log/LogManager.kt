package bio.rai.evidencePlus.log

import bio.rai.evidencePlus.config.PluginSettings
import bio.rai.evidencePlus.config.StorageMode
import bio.rai.evidencePlus.storage.JsonlStorage
import org.bukkit.Location
import org.bukkit.Material
import org.bukkit.entity.Player
import org.bukkit.plugin.java.JavaPlugin
import java.time.ZoneId
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

class LogManager(
    private val plugin: JavaPlugin,
    private var settings: PluginSettings
) {
    private val logs = ConcurrentHashMap<UUID, PlayerLogs>()
    private var jsonlStorage: JsonlStorage? = createStorage(settings)

    fun updateSettings(newSettings: PluginSettings) {
        settings = newSettings
        jsonlStorage = createStorage(newSettings)
        jsonlStorage?.cleanupAsync()
    }

    private fun createStorage(settings: PluginSettings): JsonlStorage? {
        return if (settings.storageMode == StorageMode.JSONL) {
            JsonlStorage(plugin, settings)
        } else {
            null
        }
    }

    fun cleanupStorageAsync() {
        jsonlStorage?.cleanupAsync()
    }

    fun logChat(player: Player, message: String) {
        if (!settings.captureChat) return
        val entry = ChatLogEntry(
            timeMillis = System.currentTimeMillis(),
            playerUuid = player.uniqueId,
            playerName = player.name,
            message = message
        )
        getPlayerLogs(player.uniqueId).chat.add(entry)
        jsonlStorage?.writeAsync(entry)
    }

    fun logBlock(player: Player, action: String, location: Location, material: Material) {
        if (!settings.captureBlocks) return
        val entry = BlockLogEntry(
            timeMillis = System.currentTimeMillis(),
            playerUuid = player.uniqueId,
            playerName = player.name,
            action = action,
            world = location.world?.name ?: "unknown",
            x = location.blockX,
            y = location.blockY,
            z = location.blockZ,
            blockType = material.name
        )
        getPlayerLogs(player.uniqueId).blocks.add(entry)
        jsonlStorage?.writeAsync(entry)
    }

    fun logInventory(
        player: Player,
        action: String,
        inventoryType: String,
        detail: String,
        location: Location?
    ) {
        if (!settings.captureInventory) return
        val entry = InventoryLogEntry(
            timeMillis = System.currentTimeMillis(),
            playerUuid = player.uniqueId,
            playerName = player.name,
            action = action,
            inventoryType = inventoryType,
            detail = detail,
            world = location?.world?.name,
            x = location?.blockX,
            y = location?.blockY,
            z = location?.blockZ
        )
        getPlayerLogs(player.uniqueId).inventory.add(entry)
        jsonlStorage?.writeAsync(entry)
    }

    fun logCommand(player: Player, command: String) {
        if (!settings.captureCommands) return
        val entry = CommandLogEntry(
            timeMillis = System.currentTimeMillis(),
            playerUuid = player.uniqueId,
            playerName = player.name,
            command = command
        )
        getPlayerLogs(player.uniqueId).commands.add(entry)
        jsonlStorage?.writeAsync(entry)
    }

    fun getRecentLines(uuid: UUID, windowMillis: Long, zoneId: ZoneId): List<String> {
        val playerLogs = logs[uuid] ?: return emptyList()
        val since = System.currentTimeMillis() - windowMillis
        val result = ArrayList<String>()

        val chat = playerLogs.chat.snapshot().filter { it.timeMillis >= since }
        if (chat.isNotEmpty()) {
            result.add("Chat:")
            chat.forEach { result.add("- ${it.formatLine(zoneId)}") }
        }

        val blocks = playerLogs.blocks.snapshot().filter { it.timeMillis >= since }
        if (blocks.isNotEmpty()) {
            result.add("Blocks:")
            blocks.forEach { result.add("- ${it.formatLine(zoneId)}") }
        }

        val inventory = playerLogs.inventory.snapshot().filter { it.timeMillis >= since }
        if (inventory.isNotEmpty()) {
            result.add("Inventory:")
            inventory.forEach { result.add("- ${it.formatLine(zoneId)}") }
        }

        val commands = playerLogs.commands.snapshot().filter { it.timeMillis >= since }
        if (commands.isNotEmpty()) {
            result.add("Commands:")
            commands.forEach { result.add("- ${it.formatLine(zoneId)}") }
        }

        return result
    }

    private fun getPlayerLogs(uuid: UUID): PlayerLogs {
        return logs.computeIfAbsent(uuid) { PlayerLogs(settings.maxEntriesPerType) }
    }

    private class PlayerLogs(capacity: Int) {
        val chat = RingBuffer<ChatLogEntry>(capacity)
        val blocks = RingBuffer<BlockLogEntry>(capacity)
        val inventory = RingBuffer<InventoryLogEntry>(capacity)
        val commands = RingBuffer<CommandLogEntry>(capacity)
    }
}
