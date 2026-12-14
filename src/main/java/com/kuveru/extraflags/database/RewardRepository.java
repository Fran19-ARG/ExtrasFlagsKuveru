package com.kuveru.extraflags.database;

import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.util.io.BukkitObjectInputStream;
import org.bukkit.util.io.BukkitObjectOutputStream;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.UUID;

public final class HistoryRepository {

    private final DatabaseManager database;

    public HistoryRepository(DatabaseManager database) {
        this.database = database;
    }

    public long saveInventory(Player player)
            throws SQLException, IOException {

        PlayerInventory inventory = player.getInventory();

        String sql = """
            INSERT INTO inventory_history(
                player_uuid,
                inventory_data,
                armor_data,
                offhand_data,
                experience,
                level,
                created_at
            )
            VALUES(?, ?, ?, ?, ?, ?, ?)
        """;

        try (PreparedStatement statement =
                     database.getConnection().prepareStatement(
                             sql,
                             PreparedStatement.RETURN_GENERATED_KEYS
                     )) {

            statement.setString(1, player.getUniqueId().toString());
            statement.setBytes(2, serialize(inventory.getStorageContents()));
            statement.setBytes(3, serialize(inventory.getArmorContents()));

            ItemStack offhand = inventory.getItemInOffHand();

            statement.setBytes(
                    4,
                    serialize(new ItemStack[]{offhand})
            );

            statement.setFloat(5, player.getExp());
            statement.setInt(6, player.getLevel());
            statement.setLong(7, System.currentTimeMillis());

            statement.executeUpdate();

            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getLong(1);
                }
            }
        }

        throw new SQLException("No se pudo guardar el historial.");
    }

    public int countHistory(UUID player) throws SQLException {
        String sql = """
            SELECT COUNT(*) FROM inventory_history
            WHERE player_uuid = ?
        """;

        try (PreparedStatement statement =
                     database.getConnection().prepareStatement(sql)) {

            statement.setString(1, player.toString());

            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? result.getInt(1) : 0;
            }
        }
    }

    public ItemStack[] getInventory(long historyId)
            throws SQLException, IOException {

        String sql = """
            SELECT inventory_data FROM inventory_history
            WHERE history_id = ?
        """;

        try (PreparedStatement statement =
                     database.getConnection().prepareStatement(sql)) {

            statement.setLong(1, historyId);

            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) {
                    return null;
                }

                return (ItemStack[]) deserialize(
                        result.getBytes("inventory_data")
                );
            }
        }
    }

    public ItemStack[] getArmor(long historyId)
            throws SQLException, IOException {

        String sql = """
            SELECT armor_data FROM inventory_history
            WHERE history_id = ?
        """;

        try (PreparedStatement statement =
                     database.getConnection().prepareStatement(sql)) {

            statement.setLong(1, historyId);

            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) {
                    return null;
                }

                return (ItemStack[]) deserialize(
                        result.getBytes("armor_data")
                );
            }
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

    private Object deserialize(byte[] data)
            throws IOException {

        try (ByteArrayInputStream bytes = new ByteArrayInputStream(data);
             BukkitObjectInputStream input =
                     new BukkitObjectInputStream(bytes)) {

            return input.readObject();

        } catch (ClassNotFoundException exception) {
            throw new IOException(
                    "No se pudo recuperar el inventario.",
                    exception
            );
        }
    }
}