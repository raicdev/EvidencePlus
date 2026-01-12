package bio.rai.evidencePlus.commands

import bio.rai.evidencePlus.EvidencePlus
import org.bukkit.Bukkit
import org.bukkit.command.Command
import org.bukkit.command.CommandExecutor
import org.bukkit.command.CommandSender

class EvidenceCommand(private val plugin: EvidencePlus) : CommandExecutor {
    override fun onCommand(sender: CommandSender, command: Command, label: String, args: Array<out String>): Boolean {
        if (args.isEmpty()) {
            return false
        }
        return when (args[0].lowercase()) {
            "reload" -> handleReload(sender)
            "lookup" -> handleLookup(sender, args)
            else -> false
        }
    }

    private fun handleReload(sender: CommandSender): Boolean {
        if (!sender.hasPermission("evidenceplus.admin.reload")) {
            plugin.messageService.send(sender, plugin.settings.messages.noPermission)
            return true
        }
        plugin.reloadPlugin()
        plugin.messageService.send(sender, plugin.settings.messages.reloadDone)
        return true
    }

    private fun handleLookup(sender: CommandSender, args: Array<out String>): Boolean {
        if (!sender.hasPermission("evidenceplus.admin.lookup")) {
            plugin.messageService.send(sender, plugin.settings.messages.noPermission)
            return true
        }
        if (args.size < 2) {
            return false
        }
        val target = Bukkit.getPlayerExact(args[1])
        if (target == null) {
            plugin.messageService.send(sender, plugin.settings.messages.invalidTarget)
            return true
        }
        val settings = plugin.settings
        val lines = plugin.logManager.getRecentLines(
            target.uniqueId,
            settings.logWindowSeconds * 1000L,
            plugin.zoneId
        )
        if (lines.isEmpty()) {
            plugin.messageService.send(sender, settings.messages.lookupEmpty)
            return true
        }
        sender.sendMessage(lines.joinToString("\n"))
        return true
    }
}
