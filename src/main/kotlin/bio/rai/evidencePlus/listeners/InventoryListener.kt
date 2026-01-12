package bio.rai.evidencePlus.listeners

import bio.rai.evidencePlus.EvidencePlus
import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.inventory.InventoryClickEvent
import org.bukkit.event.inventory.InventoryOpenEvent

class InventoryListener(private val plugin: EvidencePlus) : Listener {
    @EventHandler(ignoreCancelled = true)
    fun onOpen(event: InventoryOpenEvent) {
        val player = event.player as? Player ?: return
        val inventory = event.inventory
        val location = inventory.location ?: player.location
        plugin.logManager.logInventory(
            player,
            "OPEN",
            inventory.type.name,
            event.view.title,
            location
        )
    }

    @EventHandler(ignoreCancelled = true)
    fun onClick(event: InventoryClickEvent) {
        val player = event.whoClicked as? Player ?: return
        val inventory = event.inventory
        val item = event.currentItem?.type?.name ?: "EMPTY"
        val detail = "slot=${event.slot} item=$item"
        val location = inventory.location ?: player.location
        plugin.logManager.logInventory(
            player,
            "CLICK",
            inventory.type.name,
            "${event.view.title} $detail",
            location
        )
    }
}
