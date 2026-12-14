package com.kuveru.extraflags.menu;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;

public final class KuveruMenuListener implements Listener {

    private final KuveruMenu menu;

    public KuveruMenuListener(KuveruMenu menu) {
        this.menu = menu;
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onInventoryClick(InventoryClickEvent event) {

        if (!(event.getView().getTopInventory().getHolder()
                instanceof KuveruMenu.MenuHolder)) {
            return;
        }

        event.setCancelled(true);

        if (!(event.getWhoClicked() instanceof Player player)) {
            return;
        }

        if (event.getClickedInventory() == null ||
                event.getClickedInventory() != event.getView().getTopInventory()) {
            return;
        }

        switch (event.getRawSlot()) {

            case 10 -> {
                player.closeInventory();
                player.sendMessage("§d§lKUVERU §8» §7El apartado de recompensas estará disponible cuando conectemos el sistema.");
            }

            case 12 -> {
                player.closeInventory();
                player.sendMessage("§b§lKUVERU §8» §7El historial estará disponible cuando conectemos InventoryRollback.");
            }

            case 14 -> {
                player.closeInventory();
                player.sendMessage("§7§lKUVERU §8» §7Las shulkers de recompensas están protegidas por ExtraFlagsKuveru.");
            }

            case 16 -> player.closeInventory();

            default -> {
                // Los demás espacios no realizan ninguna acción.
            }
        }
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onInventoryDrag(InventoryDragEvent event) {

        if (event.getView().getTopInventory().getHolder()
                instanceof KuveruMenu.MenuHolder) {
            event.setCancelled(true);
        }
    }
}