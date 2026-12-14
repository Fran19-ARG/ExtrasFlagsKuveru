
package com.kuveru.extraflags.database;

import org.bukkit.inventory.ItemStack;
import org.bukkit.util.io.BukkitObjectInputStream;
import org.bukkit.util.io.BukkitObjectOutputStream;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public final class RewardRepository {

    private final DatabaseManager database;

    public RewardRepository(DatabaseManager database) {
        this.database = database;
    }

    public record RewardRecord(
            long id,
            UUID playerUuid,
            String category,
            ItemStack item,
            long createdAt
    ) {}

    public void addReward(
            UUID player,
            String category,
            ItemStack item
    ) throws SQLException, IOException {

        String sql = """
            INSERT INTO rewards(
                player_uuid, category, item_data, status, created_at
            )
            VALUES(?, ?, ?, 'PENDING', ?)
        """;

        try (PreparedStatement statement =
                     database.getConnection().prepareStatement(sql)) {

            statement.setString(1, player.toString());
            statement.setString(2, category);
            statement.setBytes(3, serialize(item));
            statement.setLong(4, System.currentTimeMillis());

            statement.executeUpdate();
        }
    }

    public void addReward(
            UUID player,
            UUID winner,
            UUID defeated,
            String category,
            ItemStack item
    ) throws SQLException, IOException {

        addReward(player, category, item);
    }

    public List<RewardRecord> getPending(UUID player)
            throws SQLException, IOException {

        String sql = """
            SELECT * FROM rewards
            WHERE player_uuid = ? AND status = 'PENDING'
            ORDER BY created_at ASC
        """;

        List<RewardRecord> rewards = new ArrayList<>();

        try (PreparedStatement statement =
                     database.getConnection().prepareStatement(sql)) {

            statement.setString(1, player.toString());

            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {

                    ItemStack item = (ItemStack) deserialize(
                            result.getBytes("item_data")
                    );

                    rewards.add(new RewardRecord(
                            result.getLong("reward_id"),
                            player,
                            result.getString("category"),
                            item,
                            result.getLong("created_at")
                    ));
                }
            }
        }

        return rewards;
    }

    public int countPending(UUID player) throws SQLException {

        String sql = """
            SELECT COUNT(*) FROM rewards
            WHERE player_uuid = ? AND status = 'PENDING'
        """;

        try (PreparedStatement statement =
                     database.getConnection().prepareStatement(sql)) {

            statement.setString(1, player.toString());

            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? result.getInt(1) : 0;
            }
        }
    }

    public int clearPending(UUID player) throws SQLException {

        String sql = """
            DELETE FROM rewards
            WHERE player_uuid = ? AND status = 'PENDING'
        """;

        try (PreparedStatement statement =
                     database.getConnection().prepareStatement(sql)) {

            statement.setString(1, player.toString());
            return statement.executeUpdate();
        }
    }

    public boolean markClaimed(long rewardId) throws SQLException {

        String sql = """
            UPDATE rewards SET status = 'CLAIMED'
            WHERE reward_id = ? AND status = 'PENDING'
        """;

        try (PreparedStatement statement =
                     database.getConnection().prepareStatement(sql)) {

            statement.setLong(1, rewardId);
            return statement.executeUpdate() > 0;
        }
    }

    public int transferToDefeated(UUID defeated) throws SQLException {

        String sql = """
            UPDATE rewards SET status = 'TRANSFERRED'
            WHERE player_uuid = ? AND status = 'PENDING'
        """;

        try (PreparedStatement statement =
                     database.getConnection().prepareStatement(sql)) {

            statement.setString(1, defeated.toString());
            return statement.executeUpdate();
        }
    }

    private byte[] serialize(Object object) throws IOException {

        try (ByteArrayOutputStream bytes = new ByteArrayOutputStream();
             BukkitObjectOutputStream output =
                     new BukkitObjectOutputStream(bytes)) {

            output.writeObject(object);
            output.flush();

            return bytes.toByteArray();
        }
    }

    private Object deserialize(byte[] data) throws IOException {

        try (ByteArrayInputStream bytes = new ByteArrayInputStream(data);
             BukkitObjectInputStream input =
                     new BukkitObjectInputStream(bytes)) {

            try {
                return input.readObject();

            } catch (ClassNotFoundException exception) {
                throw new IOException(
                        "No se pudo recuperar la recompensa.",
                        exception
                );
            }
        }
    }
}
