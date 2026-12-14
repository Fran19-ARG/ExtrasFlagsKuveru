
package com.kuveru.extraflags.database;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.UUID;

public final class PlayerRepository {

    private final DatabaseManager database;

    public PlayerRepository(DatabaseManager database) {
        this.database = database;
    }

    public void save(UUID uuid, String name) throws SQLException {
        String sql = """
            INSERT INTO players(uuid, name, last_seen)
            VALUES(?, ?, ?)
            ON CONFLICT(uuid) DO UPDATE SET
                name = excluded.name,
                last_seen = excluded.last_seen
        """;

        try (PreparedStatement statement =
                     database.getConnection().prepareStatement(sql)) {

            statement.setString(1, uuid.toString());
            statement.setString(2, name);
            statement.setLong(3, System.currentTimeMillis());
            statement.executeUpdate();
        }
    }

    public void savePlayer(UUID uuid, String name) throws SQLException {
        save(uuid, name);
    }

    public UUID findUUID(String name) throws SQLException {
        String sql = "SELECT uuid FROM players WHERE name = ? COLLATE NOCASE";

        try (PreparedStatement statement =
                     database.getConnection().prepareStatement(sql)) {

            statement.setString(1, name);

            try (ResultSet result = statement.executeQuery()) {
                return result.next()
                        ? UUID.fromString(result.getString("uuid"))
                        : null;
            }
        }
    }

    public String findName(UUID uuid) throws SQLException {
        String sql = "SELECT name FROM players WHERE uuid = ?";

        try (PreparedStatement statement =
                     database.getConnection().prepareStatement(sql)) {

            statement.setString(1, uuid.toString());

            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? result.getString("name") : null;
            }
        }
    }

    public boolean exists(UUID uuid) throws SQLException {
        String sql = "SELECT 1 FROM players WHERE uuid = ?";

        try (PreparedStatement statement =
                     database.getConnection().prepareStatement(sql)) {

            statement.setString(1, uuid.toString());

            try (ResultSet result = statement.executeQuery()) {
                return result.next();
            }
        }
    }
}
