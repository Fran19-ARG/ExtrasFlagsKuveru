package com.kuveru.extraflags.protection;

import org.bukkit.block.Block;
import org.bukkit.block.BlockState;
import org.bukkit.block.ShulkerBox;
import org.bukkit.block.TileState;
import org.bukkit.entity.Entity;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockExplodeEvent;
import org.bukkit.event.block.BlockPistonExtendEvent;
import org.bukkit.event.block.BlockPistonRetractEvent;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.event.inventory.InventoryMoveItemEvent;
import org.bukkit.event.inventory.InventoryPickupItemEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;

public final class ShulkerMovementListener implements Listener {

    private final ShulkerProtection protection;

    public ShulkerMovementListener(ShulkerProtection protection) {
        this.protection = protection;
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onEntityExplode(EntityExplodeEvent event) {
        event.blockList().removeIf(protection::isProtected);
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onBlockExplode(BlockExplodeEvent event) {
        event.blockList().removeIf(protection::isProtected);
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onPistonExtend(BlockPistonExtendEvent event) {
        if (containsProtected(event.getBlocks())) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onPistonRetract(BlockPistonRetractEvent event) {
        if (containsProtected(event.getBlocks())) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onInventoryMove(InventoryMoveItemEvent event) {
        if (isProtectedInventory(event.getSource()) ||
                isProtectedInventory(event.getDestination())) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onInventoryPickup(InventoryPickupItemEvent event) {
        if (isProtectedInventory(event.getInventory())) {
            event.setCancelled(true);
        }
    }

    private boolean containsProtected(Iterable<Block> blocks) {
        for (Block block : blocks) {
            if (protection.isProtected(block)) {
                return true;
            }
        }

        return false;
    }

    private boolean isProtectedInventory(Inventory inventory) {
        InventoryHolder holder = inventory.getHolder();

        if (holder instanceof ShulkerBox shulker) {
            return protection.isProtected(shulker.getBlock());
        }

        if (holder instanceof BlockState state &&
                state instanceof TileState tileState) {
            return tileState.getPersistentDataContainer().has(
                    new org.bukkit.NamespacedKey(
                            getPlugin(),
                            "shulker_owner"
                    )
            );
        }

        return false;
    }

    private org.bukkit.plugin.java.JavaPlugin getPlugin() {
        return org.bukkit.plugin.java.JavaPlugin.getProvidingPlugin(
                ShulkerMovementListener.class
        );
    }
}