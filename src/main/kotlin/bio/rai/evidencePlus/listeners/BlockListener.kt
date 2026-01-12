package bio.rai.evidencePlus.listeners

import bio.rai.evidencePlus.EvidencePlus
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.block.BlockBreakEvent
import org.bukkit.event.block.BlockPlaceEvent

class BlockListener(private val plugin: EvidencePlus) : Listener {
    @EventHandler(ignoreCancelled = true)
    fun onBreak(event: BlockBreakEvent) {
        plugin.logManager.logBlock(event.player, "BREAK", event.block.location, event.block.type)
    }

    @EventHandler(ignoreCancelled = true)
    fun onPlace(event: BlockPlaceEvent) {
        plugin.logManager.logBlock(event.player, "PLACE", event.block.location, event.block.type)
    }
}
