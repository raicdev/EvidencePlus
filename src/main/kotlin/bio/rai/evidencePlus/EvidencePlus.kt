package bio.rai.evidencePlus

import bio.rai.evidencePlus.commands.EvidenceCommand
import bio.rai.evidencePlus.commands.ReportCommand
import bio.rai.evidencePlus.config.PluginSettings
import bio.rai.evidencePlus.config.SettingsLoader
import bio.rai.evidencePlus.discord.DiscordWebhookClient
import bio.rai.evidencePlus.listeners.BlockListener
import bio.rai.evidencePlus.listeners.ChatListener
import bio.rai.evidencePlus.listeners.CommandListener
import bio.rai.evidencePlus.listeners.InventoryListener
import bio.rai.evidencePlus.log.LogManager
import bio.rai.evidencePlus.report.ReportService
import bio.rai.evidencePlus.util.MessageService
import org.bukkit.event.HandlerList
import org.bukkit.plugin.java.JavaPlugin
import java.time.ZoneId

class EvidencePlus : JavaPlugin() {
    lateinit var settings: PluginSettings
        private set
    lateinit var logManager: LogManager
        private set
    lateinit var webhookClient: DiscordWebhookClient
        private set
    lateinit var reportService: ReportService
        private set
    lateinit var messageService: MessageService
        private set

    val zoneId: ZoneId = ZoneId.systemDefault()

    override fun onEnable() {
        saveDefaultConfig()
        settings = SettingsLoader.load(this)
        messageService = MessageService { settings }
        logManager = LogManager(this, settings)
        webhookClient = DiscordWebhookClient(this) { settings }
        reportService = ReportService(this, logManager, webhookClient) { settings }

        val reportCommand = ReportCommand(this)
        getCommand("report")?.setExecutor(reportCommand)
        getCommand("report")?.tabCompleter = reportCommand
        getCommand("evidence")?.setExecutor(EvidenceCommand(this))

        registerListeners(settings)

        logManager.cleanupStorageAsync()
        logger.info("EvidencePlus enabled.")
    }

    override fun onDisable() {
        logger.info("EvidencePlus disabled.")
    }

    fun reloadPlugin() {
        reloadConfig()
        settings = SettingsLoader.load(this)
        messageService = MessageService { settings }
        logManager.updateSettings(settings)
        HandlerList.unregisterAll(this)
        registerListeners(settings)
        logManager.cleanupStorageAsync()
    }

    private fun registerListeners(settings: PluginSettings) {
        if (settings.captureChat) {
            server.pluginManager.registerEvents(ChatListener(this), this)
        }
        if (settings.captureBlocks) {
            server.pluginManager.registerEvents(BlockListener(this), this)
        }
        if (settings.captureInventory) {
            server.pluginManager.registerEvents(InventoryListener(this), this)
        }
        if (settings.captureCommands) {
            server.pluginManager.registerEvents(CommandListener(this), this)
        }
    }
}
