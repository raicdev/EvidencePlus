package bio.rai.evidencePlus.util

import bio.rai.evidencePlus.config.PluginSettings
import org.bukkit.command.CommandSender

class MessageService(private val settingsProvider: () -> PluginSettings) {
    fun send(sender: CommandSender, message: String, placeholders: Map<String, String> = emptyMap()) {
        val settings = settingsProvider()
        val resolved = MessageUtil.applyPlaceholders(message, placeholders)
        sender.sendMessage(MessageUtil.color(settings.messages.prefix + resolved))
    }
}
