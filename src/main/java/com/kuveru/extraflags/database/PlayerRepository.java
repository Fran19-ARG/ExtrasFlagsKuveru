package com.kuveru.extraflags.database;

import org.bukkit.inventory.ItemStack;
import org.bukkit.util.io.BukkitObjectInputStream;
import org.bukkit.util.io.BukkitObjectOutputStream;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.sql.Connection;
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
            UUID owner,
            UUID winner,
            UUID defeated,
            String category,
            ItemStack item
    ) {}

    public void addReward(
            UUID owner,
            UUID winner,
            UUID defeated,
            String category,
            ItemStack item
    ) throws SQLException, IOException {

        String sql = """
            INSERT INTO rewards(
                owner_uuid, winner_uuid, defeated_uuid,
                category, item_data, status, created_at
            )
            VALUES(?, ?, ?, ?, ?, 'PENDING', ?)
        """;

        try (PreparedStatement statement =
                     database.getConnection().prepareStatement(sql)) {

            statement.setString(1, owner.toString());
            statement.setString(2, winner == null ? null : winner.toString());
            statement.setString(3, defeated == null ? null : defeated.toString());
            statement.setString(4, category);
            statement.setBytes(5, serialize(item));
            statement.setLong(6, System.currentTimeMillis());

            statement.executeUpdate();
        }
    }

    public List<RewardRecord> getPending(UUID owner)
            throws SQLException, IOException {

        String sql = """
            SELECT * FROM rewards
            WHERE owner_uuid = ? AND status = 'PENDING'
            ORDER BY reward_id ASC
        """;

        List<RewardRecord> records = new ArrayList<>();

        try (PreparedStatement statement =
                     database.getConnection().prepareStatement(sql)) {

            statement.setString(1, owner.toString());

            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    String winner = result.getString("winner_uuid");
                    String defeated = result.getString("defeated_uuid");

                    records.add(new RewardRecord(
                            result.getLong("reward_id"),
                            UUID.fromString(result.getString("owner_uuid")),
                            winner == null ? null : UUID.fromString(winner),
                            defeated == null ? null : UUID.fromString(defeated),
                            result.getString("category"),
                            deserialize(result.getBytes("item_data"))
                    ));
                }
            }
        }

        return records;
    }

    public int countPending(UUID owner) throws SQLException {
        String sql = """
            SELECT COUNT(*) FROM rewards
            WHERE owner_uuid = ? AND status = 'PENDING'
        """;

        try (PreparedStatement statement =
                     database.getConnection().prepareStatement(sql)) {

            statement.setString(1, owner.toString());

            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? result.getInt(1) : 0;
            }
        }
    }

    public int clearPending(UUID owner) throws SQLException {
        String sql = """
            DELETE FROM rewards
            WHERE owner_uuid = ? AND status = 'PENDING'
        """;

        try (PreparedStatement statement =
                     database.getConnection().prepareStatement(sql)) {

            statement.setString(1, owner.toString());
            return statement.executeUpdate();
        }
    }

    public int transferToDefeated(UUID defeated) throws SQLException {
        String sql = """
            UPDATE rewards
            SET owner_uuid = defeated_uuid
            WHERE defeated_uuid = ?
              AND status = 'PENDING'
              AND defeated_uuid IS NOT NULL
        """;

        try (PreparedStatement statement =
                     database.getConnection().prepareStatement(sql)) {

            statement.setString(1, defeated.toString());
            return statement.executeUpdate();
        }
    }

    public boolean markClaimed(long rewardId, UUID owner)
            throws SQLException {

        String sql = """
            UPDATE rewards
            SET status = 'CLAIMED'
            WHERE reward_id = ?
              AND owner_uuid = ?
              AND status = 'PENDING'
        """;

        try (PreparedStatement statement =
                     database.getConnection().prepareStatement(sql)) {

            statement.setLong(1, rewardId);
            statement.setString(2, owner.toString());

            return statement.executeUpdate() == 1;
        }
    }

    private byte[] serialize(ItemStack item) throws IOException {
        try (ByteArrayOutputStream bytes = new ByteArrayOutputStream();
             BukkitObjectOutputStream output =
                     new BukkitObjectOutputStream(bytes)) {

            output.writeObject(item);
            output.flush();

            return bytes.toByteArray();
        }
    }

    private ItemStack deserialize(byte[] data)
            throws IOException {

        try (ByteArrayInputStream bytes = new ByteArrayInputStream(data);
             BukkitObjectInputStream input =
                     new BukkitObjectInputStream(bytes)) {

            Object object = input.readObject();

            if (!(object instanceof ItemStack item)) {
                throw new IOException("El objeto guardado no es un ItemStack.");
            }

            return item;
        } catch (ClassNotFoundException exception) {
            throw new IOException("No se pudo recuperar el objeto.", exception);
        }
    }
}