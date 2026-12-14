package com.kuveru.extraflags.protection;

import org.bukkit.block.Block;
import org.bukkit.block.ShulkerBox;
import org.bukkit.block.TileState;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.inventory.InventoryOpenEvent;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.BlockStateMeta;

import java.util.UUID;

public final class ShulkerProtectionListener implements Listener {

    private final ShulkerProtection protection;

    public ShulkerProtectionListener(ShulkerProtection protection) {
        this.protection = protection;
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onPlace(BlockPlaceEvent event) {
        ItemStack item = event.getItemInHand();

        if (!protection.isProtected(item)) {
            return;
        }

        Player player = event.getPlayer();

        if (!protection.isOwner(item, player.getUniqueId())) {
            event.setCancelled(true);
            player.sendMessage("§cEsta shulker pertenece a otro jugador.");
            return;
        }

        if (!protection.registerPlacedBlock(event.getBlockPlaced(), item)) {
            event.setCancelled(true);
            player.sendMessage("§cNo se pudo registrar la protección de la shulker.");
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onBreak(BlockBreakEvent event) {
        Block block = event.getBlock();

        if (!protection.isProtected(block)) {
            return;
        }

        Player player = event.getPlayer();
        UUID owner = protection.getBlockOwner(block);

        if (owner == null || !owner.equals(player.getUniqueId())) {
            event.setCancelled(true);
            player.sendMessage("§cNo podés romper esta shulker. No sos su propietario.");
            return;
        }

        if (!(block.getState() instanceof ShulkerBox shulker)) {
            event.setCancelled(true);
            return;
        }

        ItemStack item = createProtectedItem(shulker);

        if (item == null) {
            event.setCancelled(true);
            player.sendMessage("§cNo se pudo recuperar la shulker.");
            return;
        }

        event.setDropItems(false);
        event.setExpToDrop(0);

        block.getWorld().dropItemNaturally(
                block.getLocation().add(0.5, 0.5, 0.5),
                item
        );
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onOpen(InventoryOpenEvent event) {
        InventoryHolder holder = event.getInventory().getHolder();

        if (!(holder instanceof ShulkerBox shulker)) {
            return;
        }

        Block block = shulker.getBlock();

        if (!protection.isProtected(block)) {
            return;
        }

        if (!(event.getPlayer() instanceof Player player)) {
            event.setCancelled(true);
            return;
        }

        if (!protection.isOwner(block, player.getUniqueId())) {
            event.setCancelled(true);
            player.sendMessage("§cNo podés abrir esta shulker. No sos su propietario.");
        }
    }

    private ItemStack createProtectedItem(ShulkerBox shulker) {
        ItemStack item = new ItemStack(shulker.getType());

        if (!(item.getItemMeta() instanceof BlockStateMeta meta)) {
            return null;
        }

        meta.setBlockState(shulker);

        item.setItemMeta(meta);

        UUID owner = protection.getBlockOwner(shulker.getBlock());
        UUID rewardId = protection.getBlockRewardId(shulker.getBlock());

        if (owner == null || rewardId == null) {
            return null;
        }

        protection.register(item, owner, rewardId);

        return item;
    }
}