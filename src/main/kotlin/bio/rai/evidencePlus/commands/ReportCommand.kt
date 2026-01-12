package bio.rai.evidencePlus.commands

import bio.rai.evidencePlus.EvidencePlus
import bio.rai.evidencePlus.report.ReportStatus
import bio.rai.evidencePlus.util.TextUtil
import org.bukkit.Bukkit
import org.bukkit.command.Command
import org.bukkit.command.CommandExecutor
import org.bukkit.command.CommandSender
import org.bukkit.command.TabCompleter
import org.bukkit.entity.Player

class ReportCommand(private val plugin: EvidencePlus) : CommandExecutor, TabCompleter {
    override fun onCommand(sender: CommandSender, command: Command, label: String, args: Array<out String>): Boolean {
        if (sender !is Player) {
            plugin.messageService.send(sender, plugin.settings.messages.playersOnly)
            return true
        }
        if (!sender.hasPermission("evidenceplus.report")) {
            plugin.messageService.send(sender, plugin.settings.messages.noPermission)
            return true
        }
        if (args.size < 2) {
            sendUsage(sender)
            return true
        }
        val settings = plugin.settings
        val targetName = args[0]
        val reasonRaw = args.copyOfRange(1, args.size).joinToString(" ").trim()
        if (reasonRaw.isBlank()) {
            sendUsage(sender)
            return true
        }
        val sanitizedReason = TextUtil.sanitizeMentions(reasonRaw)
        val reason = TextUtil.trimToMax(sanitizedReason, settings.maxReasonLength)

        val targetPlayer = Bukkit.getPlayerExact(targetName)
        val target = if (targetPlayer != null) {
            targetPlayer
        } else if (settings.allowOfflineTarget) {
            val offline = Bukkit.getOfflinePlayer(targetName)
            if (!offline.hasPlayedBefore() && !offline.isOnline) {
                plugin.messageService.send(sender, settings.messages.invalidTarget)
                return true
            }
            offline
        } else {
            plugin.messageService.send(sender, settings.messages.invalidTarget)
            return true
        }

        if (!settings.allowSelfReport && target.uniqueId == sender.uniqueId) {
            plugin.messageService.send(sender, settings.messages.selfReportDenied)
            return true
        }

        val result = plugin.reportService.submitReport(
            reporter = sender,
            target = target,
            targetLocation = targetPlayer?.location,
            reason = reason
        )

        if (result.status == ReportStatus.COOLDOWN) {
            plugin.messageService.send(
                sender,
                settings.messages.cooldown,
                mapOf("seconds" to result.secondsLeft.toString())
            )
            return true
        }

        plugin.messageService.send(
            sender,
            settings.messages.reportSent,
            mapOf("target" to (target.name ?: targetName))
        )
        return true
    }

    override fun onTabComplete(
        sender: CommandSender,
        command: Command,
        alias: String,
        args: Array<out String>
    ): List<String> {
        if (args.size == 1) {
            return Bukkit.getOnlinePlayers()
                .map { it.name }
                .filter { it.startsWith(args[0], ignoreCase = true) }
        }
        return emptyList()
    }

    private fun sendUsage(sender: CommandSender) {
        val messages = plugin.settings.messages
        plugin.messageService.send(sender, messages.reportUsage)
        plugin.messageService.send(sender, messages.reportExample)
    }
}
