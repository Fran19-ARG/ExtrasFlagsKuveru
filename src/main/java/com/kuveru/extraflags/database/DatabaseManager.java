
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

        try {
            Class.forName("org.sqlite.JDBC");
        } catch (ClassNotFoundException exception) {
            throw new SQLException(
                    "No se encontró el controlador JDBC de SQLite.",
                    exception
            );
        }

        if (!plugin.getDataFolder().exists()
                && !plugin.getDataFolder().mkdirs()) {
            throw new SQLException(
                    "No se pudo crear la carpeta del plugin."
            );
        }

        File databaseFile = new File(
                plugin.getDataFolder(),
                "kuveru.db"
        );

        connection = DriverManager.getConnection(
                "jdbc:sqlite:" + databaseFile.getAbsolutePath()
        );

        try (Statement statement = connection.createStatement()) {

            statement.execute("PRAGMA foreign_keys = ON");
            statement.execute("PRAGMA busy_timeout = 5000");
            statement.execute("PRAGMA journal_mode = WAL");

            createTables(statement);
        }

        plugin.getLogger().info(
                "Base de datos SQLite conectada correctamente."
        );
    }

    private void createTables(Statement statement)
            throws SQLException {

        statement.execute("""
            CREATE TABLE IF NOT EXISTS players (
                uuid TEXT PRIMARY KEY,
                name TEXT NOT NULL,
                last_seen INTEGER NOT NULL
            )
        """);

        statement.execute("""
            CREATE TABLE IF NOT EXISTS rewards (
                reward_id INTEGER PRIMARY KEY AUTOINCREMENT,
                player_uuid TEXT NOT NULL,
                category TEXT NOT NULL,
                item_data BLOB NOT NULL,
                status TEXT NOT NULL DEFAULT 'PENDING',
                created_at INTEGER NOT NULL
            )
        """);

        statement.execute("""
            CREATE TABLE IF NOT EXISTS inventory_history (
                history_id INTEGER PRIMARY KEY AUTOINCREMENT,
                player_uuid TEXT NOT NULL,
                inventory_data BLOB NOT NULL,
                armor_data BLOB NOT NULL,
                offhand_data BLOB,
                experience REAL NOT NULL,
                level INTEGER NOT NULL,
                created_at INTEGER NOT NULL
            )
        """);

        statement.execute("""
            CREATE INDEX IF NOT EXISTS idx_rewards_player_status
            ON rewards(player_uuid, status)
        """);

        statement.execute("""
            CREATE INDEX IF NOT EXISTS idx_history_player
            ON inventory_history(player_uuid)
        """);
    }

    public synchronized Connection getConnection()
            throws SQLException {

        if (connection == null || connection.isClosed()) {
            throw new SQLException(
                    "La conexión SQLite no está disponible."
            );
        }

        return connection;
    }

    public synchronized boolean isConnected() {

        try {
            return connection != null && !connection.isClosed();
        } catch (SQLException exception) {
            return false;
        }
    }

    public synchronized void disconnect() {

        if (connection == null) {
            return;
        }

        try {
            if (!connection.isClosed()) {
                connection.close();
            }

            plugin.getLogger().info(
                    "Conexión SQLite cerrada correctamente."
            );

        } catch (SQLException exception) {
            plugin.getLogger().severe(
                    "Error al cerrar SQLite: "
                            + exception.getMessage()
            );
        } finally {
            connection = null;
        }
    }
}
