
package com.kuveru.extraflags.rewards;

import com.kuveru.extraflags.database.RewardRepository;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.io.IOException;
import java.sql.SQLException;
import java.util.UUID;

public final class RewardManager {

    private final RewardRepository repository;

    public RewardManager(RewardRepository repository) {
        this.repository = repository;
    }

    public void give(
            Player player,
            String category,
            ItemStack item
    ) throws SQLException, IOException {

        if (player == null || item == null || item.getType().isAir()) {
            throw new IllegalArgumentException("Jugador u objeto inválido.");
        }

        repository.addReward(
                player.getUniqueId(),
                category,
                item.clone()
        );
    }

    public int getPending(UUID player) throws SQLException {
        return repository.countPending(player);
    }

    public int clear(UUID player) throws SQLException {
        return repository.clearPending(player);
    }
}
