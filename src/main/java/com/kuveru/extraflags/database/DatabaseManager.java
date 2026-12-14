package com.kuveru.extraflags.database;

import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public final class DatabaseManager {

    private final JavaPlugin plugin;
    private Connection connection;

    public DatabaseManager(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    public void connect() throws SQLException {
        if (connection != null && !connection.isClosed()) {
            return;
        }

        if (!plugin.getDataFolder().exists()
                && !plugin.getDataFolder().mkdirs()) {
            throw new SQLException("No se pudo crear la carpeta del plugin.");
        }

        File databaseFile = new File(plugin.getDataFolder(), "kuveru.db");

        connection = DriverManager.getConnection(
                "jdbc:sqlite:" + databaseFile.getAbsolutePath()
        );

        try (Statement statement = connection.createStatement()) {
            statement.execute("PRAGMA foreign_keys = ON;");
            statement.execute("PRAGMA busy_timeout = 5000;");
        }

        createTables();

        plugin.getLogger().info("SQLite conectada correctamente.");
    }

    private void createTables() throws SQLException {
        try (Statement statement = connection.createStatement()) {

            statement.executeUpdate("""
                CREATE TABLE IF NOT EXISTS players (
                    uuid TEXT PRIMARY KEY,
                    name TEXT NOT NULL,
                    last_seen INTEGER NOT NULL
                )
            """);

            statement.executeUpdate("""
                CREATE TABLE IF NOT EXISTS rewards (
                    reward_id INTEGER PRIMARY KEY AUTOINCREMENT,
                    owner_uuid TEXT NOT NULL,
                    winner_uuid TEXT,
                    defeated_uuid TEXT,
                    category TEXT NOT NULL,
                    item_data BLOB NOT NULL,
                    status TEXT NOT NULL DEFAULT 'PENDING',
                    created_at INTEGER NOT NULL
                )
            """);

            statement.executeUpdate("""
                CREATE INDEX IF NOT EXISTS idx_rewards_owner
                ON rewards(owner_uuid, status)
            """);

            statement.executeUpdate("""
                CREATE TABLE IF NOT EXISTS inventory_history (
                    history_id INTEGER PRIMARY KEY AUTOINCREMENT,
                    player_uuid TEXT NOT NULL,
                    inventory_data BLOB NOT NULL,
                    armor_data BLOB NOT NULL,
                    offhand_data BLOB NOT NULL,
                    experience REAL NOT NULL,
                    level INTEGER NOT NULL,
                    created_at INTEGER NOT NULL
                )
            """);

            statement.executeUpdate("""
                CREATE INDEX IF NOT EXISTS idx_history_player
                ON inventory_history(player_uuid, created_at)
            """);
        }
    }

    public synchronized Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            connect();
        }

        return connection;
    }

    public synchronized void close() {
        if (connection == null) {
            return;
        }

        try {
            if (!connection.isClosed()) {
                connection.close();
            }

            plugin.getLogger().info("SQLite desconectada correctamente.");

        } catch (SQLException exception) {
            plugin.getLogger().severe(
                    "No se pudo cerrar SQLite: " + exception.getMessage()
            );
        }
    }
}