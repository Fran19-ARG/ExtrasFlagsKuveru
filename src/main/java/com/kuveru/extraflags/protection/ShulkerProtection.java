package com.kuveru.extraflags.protection;

import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.block.Block;
import org.bukkit.block.ShulkerBox;
import org.bukkit.block.TileState;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.UUID;

public final class ShulkerProtection {

    private final NamespacedKey ownerKey;
    private final NamespacedKey rewardKey;

    public ShulkerProtection(JavaPlugin plugin) {
        this.ownerKey = new NamespacedKey(plugin, "shulker_owner");
        this.rewardKey = new NamespacedKey(plugin, "shulker_reward");
    }

    public void register(ItemStack item, UUID owner, UUID rewardId) {
        if (item == null || !isShulker(item.getType())) {
            return;
        }

        ItemMeta meta = item.getItemMeta();

        if (meta == null) {
            return;
        }

        PersistentDataContainer pdc = meta.getPersistentDataContainer();

        pdc.set(ownerKey, PersistentDataType.STRING, owner.toString());
        pdc.set(rewardKey, PersistentDataType.STRING, rewardId.toString());

        item.setItemMeta(meta);
    }

    public boolean isProtected(ItemStack item) {
        if (item == null || !isShulker(item.getType())) {
            return false;
        }

        ItemMeta meta = item.getItemMeta();

        return meta != null &&
                meta.getPersistentDataContainer().has(
                        ownerKey,
                        PersistentDataType.STRING
                );
    }

    public boolean isProtected(Block block) {
        if (block == null || !isShulker(block.getType())) {
            return false;
        }

        if (!(block.getState() instanceof TileState state)) {
            return false;
        }

        return state.getPersistentDataContainer().has(
                ownerKey,
                PersistentDataType.STRING
        );
    }

    public UUID getOwner(ItemStack item) {
        if (item == null || item.getItemMeta() == null) {
            return null;
        }

        String value = item.getItemMeta()
                .getPersistentDataContainer()
                .get(ownerKey, PersistentDataType.STRING);

        return parseUUID(value);
    }

    public UUID getRewardId(ItemStack item) {
        if (item == null || item.getItemMeta() == null) {
            return null;
        }

        String value = item.getItemMeta()
                .getPersistentDataContainer()
                .get(rewardKey, PersistentDataType.STRING);

        return parseUUID(value);
    }

    public UUID getBlockOwner(Block block) {
        if (block == null || !(block.getState() instanceof TileState state)) {
            return null;
        }

        String value = state.getPersistentDataContainer()
                .get(ownerKey, PersistentDataType.STRING);

        return parseUUID(value);
    }

    public UUID getBlockRewardId(Block block) {
        if (block == null || !(block.getState() instanceof TileState state)) {
            return null;
        }

        String value = state.getPersistentDataContainer()
                .get(rewardKey, PersistentDataType.STRING);

        return parseUUID(value);
    }

    public boolean isOwner(ItemStack item, UUID playerId) {
        UUID owner = getOwner(item);
        return owner != null && owner.equals(playerId);
    }

    public boolean isOwner(Block block, UUID playerId) {
        UUID owner = getBlockOwner(block);
        return owner != null && owner.equals(playerId);
    }

    public boolean registerPlacedBlock(Block block, ItemStack item) {
        if (block == null || item == null || !isProtected(item)) {
            return false;
        }

        if (!(block.getState() instanceof ShulkerBox shulker)) {
            return false;
        }

        UUID owner = getOwner(item);
        UUID rewardId = getRewardId(item);

        if (owner == null || rewardId == null) {
            return false;
        }

        shulker.getPersistentDataContainer().set(
                ownerKey,
                PersistentDataType.STRING,
                owner.toString()
        );

        shulker.getPersistentDataContainer().set(
                rewardKey,
                PersistentDataType.STRING,
                rewardId.toString()
        );

        return shulker.update(true, false);
    }

    public boolean isShulker(Material material) {
        return material != null &&
                material.name().endsWith("SHULKER_BOX");
    }

    private UUID parseUUID(String value) {
        if (value == null) {
            return null;
        }

        try {
            return UUID.fromString(value);
        } catch (IllegalArgumentException exception) {
            return null;
        }
    }
}