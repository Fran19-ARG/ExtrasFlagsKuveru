package com.kuveru.extraflags.inventory;

import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;

import java.util.UUID;

public final class InventorySnapshot {

    private final UUID playerId;
    private final ItemStack[] contents;
    private final ItemStack[] armor;
    private final ItemStack offhand;

    private final int level;
    private final float experience;
    private final int food;
    private final float saturation;
    private final double health;

    private final Location location;
    private final long timestamp;

    public InventorySnapshot(Player player) {
        PlayerInventory inventory = player.getInventory();

        this.playerId = player.getUniqueId();
        this.contents = cloneItems(inventory.getStorageContents());
        this.armor = cloneItems(inventory.getArmorContents());
        this.offhand = cloneItem(inventory.getItemInOffHand());

        this.level = player.getLevel();
        this.experience = player.getExp();
        this.food = player.getFoodLevel();
        this.saturation = player.getSaturation();
        this.health = player.getHealth();

        this.location = player.getLocation().clone();
        this.timestamp = System.currentTimeMillis();
    }

    public UUID getPlayerId() {
        return playerId;
    }

    public ItemStack[] getContents() {
        return cloneItems(contents);
    }

    public ItemStack[] getArmor() {
        return cloneItems(armor);
    }

    public ItemStack getOffhand() {
        return cloneItem(offhand);
    }

    public int getLevel() {
        return level;
    }

    public float getExperience() {
        return experience;
    }

    public int getFood() {
        return food;
    }

    public float getSaturation() {
        return saturation;
    }

    public double getHealth() {
        return health;
    }

    public Location getLocation() {
        return location == null ? null : location.clone();
    }

    public long getTimestamp() {
        return timestamp;
    }

    private static ItemStack[] cloneItems(ItemStack[] items) {
        if (items == null) {
            return new ItemStack[0];
        }

        ItemStack[] copy = new ItemStack[items.length];

        for (int i = 0; i < items.length; i++) {
            copy[i] = cloneItem(items[i]);
        }

        return copy;
    }

    private static ItemStack cloneItem(ItemStack item) {
        return item == null ? null : item.clone();
    }
}