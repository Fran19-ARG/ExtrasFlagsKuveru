package com.kuveru.extraflags.rewards;

import org.bukkit.inventory.ItemStack;

import java.util.Objects;
import java.util.UUID;

public final class RewardShulker {

    private final UUID rewardId;
    private final UUID winnerId;
    private final UUID defeatedId;
    private final RewardCategory category;
    private final ItemStack shulker;

    private boolean claimed;

    public RewardShulker(
            UUID rewardId,
            UUID winnerId,
            UUID defeatedId,
            RewardCategory category,
            ItemStack shulker
    ) {
        this.rewardId = Objects.requireNonNull(rewardId);
        this.winnerId = Objects.requireNonNull(winnerId);
        this.defeatedId = Objects.requireNonNull(defeatedId);
        this.category = Objects.requireNonNull(category);
        this.shulker = Objects.requireNonNull(shulker).clone();
        this.claimed = false;
    }

    public UUID getRewardId() {
        return rewardId;
    }

    public UUID getWinnerId() {
        return winnerId;
    }

    public UUID getDefeatedId() {
        return defeatedId;
    }

    public RewardCategory getCategory() {
        return category;
    }

    public ItemStack getShulker() {
        return shulker.clone();
    }

    public boolean isClaimed() {
        return claimed;
    }

    public void setClaimed(boolean claimed) {
        this.claimed = claimed;
    }
}