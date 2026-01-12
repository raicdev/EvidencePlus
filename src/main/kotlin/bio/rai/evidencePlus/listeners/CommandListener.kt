package bio.rai.evidencePlus.listeners

import bio.rai.evidencePlus.EvidencePlus
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.player.PlayerCommandPreprocessEvent

class CommandListener(private val plugin: EvidencePlus) : Listener {
    @EventHandler(ignoreCancelled = true)
    fun onCommand(event: PlayerCommandPreprocessEvent) {
        plugin.logManager.logCommand(event.player, event.message)
    }
}
