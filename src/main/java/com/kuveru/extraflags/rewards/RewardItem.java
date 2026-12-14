package com.kuveru.extraflags.rewards;

import org.bukkit.inventory.ItemStack;

import java.util.Objects;

public final class RewardItem {

    private final ItemStack item;
    private final RewardCategory category;

    public RewardItem(ItemStack item, RewardCategory category) {
        this.item = Objects.requireNonNull(item, "item").clone();
        this.category = Objects.requireNonNull(category, "category");

        if (this.item.getType().isAir()) {
            throw new IllegalArgumentException("El objeto no puede ser AIR.");
        }
    }

    public ItemStack getItem() {
        return item.clone();
    }

    public RewardCategory getCategory() {
        return category;
    }
}