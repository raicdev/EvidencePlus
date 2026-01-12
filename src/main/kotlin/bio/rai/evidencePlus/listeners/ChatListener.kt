package bio.rai.evidencePlus.listeners

import bio.rai.evidencePlus.EvidencePlus
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.player.AsyncPlayerChatEvent

class ChatListener(private val plugin: EvidencePlus) : Listener {
    @EventHandler(ignoreCancelled = true)
    fun onChat(event: AsyncPlayerChatEvent) {
        plugin.logManager.logChat(event.player, event.message)
    }
}
