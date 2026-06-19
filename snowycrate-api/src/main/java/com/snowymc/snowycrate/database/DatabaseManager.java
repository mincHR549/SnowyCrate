package com.snowymc.snowycrate.database;

import com.snowymc.snowycrate.SnowyCrate;
import com.snowymc.snowycrate.config.ConfigManager;

import java.sql.*;
import java.util.*;

public class DatabaseManager {

    private final SnowyCrate plugin;
    private Connection connection;
    private boolean useMySQL;

    public DatabaseManager(SnowyCrate plugin) {
        this.plugin = plugin;
    }

    public void initialize() {
        ConfigManager config = plugin.getConfigManager();
        useMySQL = config.isUseMySQL();

        if (useMySQL) {
            connectMySQL(config);
        } else {
            connectSQLite();
        }

        createTables();
    }

    private void connectMySQL(ConfigManager config) {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            String url = "jdbc:mysql://" + config.getMysqlHost() + ":" + config.getMysqlPort()
                    + "/" + config.getMysqlDatabase() + "?useSSL=false&autoReconnect=true";
            connection = DriverManager.getConnection(url, config.getMysqlUser(), config.getMysqlPassword());
            plugin.getLogger().info("Connected to MySQL database.");
        } catch (Exception e) {
            plugin.getLogger().severe("Failed to connect to MySQL: " + e.getMessage());
            plugin.getLogger().info("Falling back to SQLite...");
            useMySQL = false;
            connectSQLite();
        }
    }

    private void connectSQLite() {
        try {
            Class.forName("org.sqlite.JDBC");
            connection = DriverManager.getConnection("jdbc:sqlite:" +
                    new java.io.File(plugin.getDataFolder(), "database.db").getAbsolutePath());
            plugin.getLogger().info("Connected to SQLite database.");
        } catch (Exception e) {
            plugin.getLogger().severe("Failed to connect to SQLite: " + e.getMessage());
        }
    }

    private void createTables() {
        try (Statement stmt = connection.createStatement()) {
            // Daily rewards table
            stmt.execute(
                "CREATE TABLE IF NOT EXISTS daily_rewards (" +
                "  uuid VARCHAR(36) PRIMARY KEY," +
                "  player_name VARCHAR(16)," +
                "  last_claim BIGINT," +
                "  streak INT DEFAULT 0" +
                ")"
            );
            // Player keys table
            stmt.execute(
                "CREATE TABLE IF NOT EXISTS player_keys (" +
                "  uuid VARCHAR(36) NOT NULL," +
                "  crate_id VARCHAR(64) NOT NULL," +
                "  amount INT DEFAULT 0," +
                "  PRIMARY KEY (uuid, crate_id)" +
                ")"
            );
        } catch (SQLException e) {
            plugin.getLogger().severe("Failed to create tables: " + e.getMessage());
        }
    }

    public void shutdown() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
            }
        } catch (SQLException e) {
            plugin.getLogger().severe("Error closing database: " + e.getMessage());
        }
    }

    // === Daily Rewards ===

    public OptionalInt getDailyStreak(UUID uuid) {
        try (PreparedStatement ps = connection.prepareStatement(
                "SELECT streak FROM daily_rewards WHERE uuid = ?")) {
            ps.setString(1, uuid.toString());
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return OptionalInt.of(rs.getInt("streak"));
        } catch (SQLException e) {
            plugin.getLogger().severe("Error getting streak: " + e.getMessage());
        }
        return OptionalInt.empty();
    }

    public OptionalLong getLastDailyClaim(UUID uuid) {
        try (PreparedStatement ps = connection.prepareStatement(
                "SELECT last_claim FROM daily_rewards WHERE uuid = ?")) {
            ps.setString(1, uuid.toString());
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return OptionalLong.of(rs.getLong("last_claim"));
        } catch (SQLException e) {
            plugin.getLogger().severe("Error getting last claim: " + e.getMessage());
        }
        return OptionalLong.empty();
    }

    public void claimDaily(UUID uuid, String playerName) {
        try (PreparedStatement ps = connection.prepareStatement(
                "INSERT INTO daily_rewards (uuid, player_name, last_claim, streak) VALUES (?, ?, ?, 1) " +
                "ON DUPLICATE KEY UPDATE player_name = VALUES(player_name), last_claim = VALUES(last_claim), " +
                "streak = IF(VALUES(last_claim) - last_claim < 86400000, streak + 1, 1)")) {
            ps.setString(1, uuid.toString());
            ps.setString(2, playerName);
            ps.setLong(3, System.currentTimeMillis());
            ps.executeUpdate();
        } catch (SQLException e) {
            // SQLite doesn't support ON DUPLICATE KEY
            handleSQLiteFallback(uuid, playerName);
        }
    }

    private void handleSQLiteFallback(UUID uuid, String playerName) {
        try {
            // Check if exists
            PreparedStatement check = connection.prepareStatement(
                    "SELECT last_claim, streak FROM daily_rewards WHERE uuid = ?");
            check.setString(1, uuid.toString());
            ResultSet rs = check.executeQuery();

            if (rs.next()) {
                long lastClaim = rs.getLong("last_claim");
                int streak = rs.getInt("streak");
                long now = System.currentTimeMillis();
                int newStreak = (now - lastClaim < 86400000) ? streak + 1 : 1;

                PreparedStatement update = connection.prepareStatement(
                        "UPDATE daily_rewards SET player_name = ?, last_claim = ?, streak = ? WHERE uuid = ?");
                update.setString(1, playerName);
                update.setLong(2, now);
                update.setInt(3, newStreak);
                update.setString(4, uuid.toString());
                update.executeUpdate();
            } else {
                PreparedStatement insert = connection.prepareStatement(
                        "INSERT INTO daily_rewards (uuid, player_name, last_claim, streak) VALUES (?, ?, ?, 1)");
                insert.setString(1, uuid.toString());
                insert.setString(2, playerName);
                insert.setLong(3, System.currentTimeMillis());
                insert.executeUpdate();
            }
        } catch (SQLException e) {
            plugin.getLogger().severe("SQLite fallback error: " + e.getMessage());
        }
    }

    // === Player Keys ===

    public int getKeys(UUID uuid, String crateId) {
        try (PreparedStatement ps = connection.prepareStatement(
                "SELECT amount FROM player_keys WHERE uuid = ? AND crate_id = ?")) {
            ps.setString(1, uuid.toString());
            ps.setString(2, crateId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt("amount");
        } catch (SQLException e) {
            plugin.getLogger().severe("Error getting keys: " + e.getMessage());
        }
        return 0;
    }

    public void setKeys(UUID uuid, String crateId, int amount) {
        try (PreparedStatement ps = connection.prepareStatement(
                "INSERT INTO player_keys (uuid, crate_id, amount) VALUES (?, ?, ?) " +
                "ON DUPLICATE KEY UPDATE amount = VALUES(amount)")) {
            ps.setString(1, uuid.toString());
            ps.setString(2, crateId);
            ps.setInt(3, amount);
            ps.executeUpdate();
        } catch (SQLException e) {
            // SQLite fallback
            try {
                PreparedStatement check = connection.prepareStatement(
                        "SELECT amount FROM player_keys WHERE uuid = ? AND crate_id = ?");
                check.setString(1, uuid.toString());
                check.setString(2, crateId);
                ResultSet rs = check.executeQuery();
                if (rs.next()) {
                    PreparedStatement update = connection.prepareStatement(
                            "UPDATE player_keys SET amount = ? WHERE uuid = ? AND crate_id = ?");
                    update.setInt(1, amount);
                    update.setString(2, uuid.toString());
                    update.setString(3, crateId);
                    update.executeUpdate();
                } else {
                    PreparedStatement insert = connection.prepareStatement(
                            "INSERT INTO player_keys (uuid, crate_id, amount) VALUES (?, ?, ?)");
                    insert.setString(1, uuid.toString());
                    insert.setString(2, crateId);
                    insert.setInt(3, amount);
                    insert.executeUpdate();
                }
            } catch (SQLException ex) {
                plugin.getLogger().severe("SQLite keys error: " + ex.getMessage());
            }
        }
    }

    public void addKeys(UUID uuid, String crateId, int amount) {
        setKeys(uuid, crateId, getKeys(uuid, crateId) + amount);
    }

    public boolean useKey(UUID uuid, String crateId) {
        int keys = getKeys(uuid, crateId);
        if (keys <= 0) return false;
        setKeys(uuid, crateId, keys - 1);
        return true;
    }
}
