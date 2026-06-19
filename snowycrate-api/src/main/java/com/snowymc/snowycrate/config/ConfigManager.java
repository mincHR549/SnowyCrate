package com.snowymc.snowycrate.config;

import com.snowymc.snowycrate.SnowyCrate;
import lombok.Getter;
import org.bukkit.configuration.file.FileConfiguration;

public class ConfigManager {

    private final SnowyCrate plugin;

    @Getter private boolean useMySQL;
    @Getter private String mysqlHost;
    @Getter private int mysqlPort;
    @Getter private String mysqlDatabase;
    @Getter private String mysqlUser;
    @Getter private String mysqlPassword;
    @Getter private int dailyRewardHour; // Hour to reset daily (0-24, 24 = 24h from claim)

    public ConfigManager(SnowyCrate plugin) {
        this.plugin = plugin;
        plugin.saveDefaultConfig();
        reload();
    }

    public void reload() {
        plugin.reloadConfig();
        FileConfiguration config = plugin.getConfig();

        useMySQL = config.getBoolean("database.useMySQL", false);
        mysqlHost = config.getString("database.host", "localhost");
        mysqlPort = config.getInt("database.port", 3306);
        mysqlDatabase = config.getString("database.database", "snowycrate");
        mysqlUser = config.getString("database.user", "root");
        mysqlPassword = config.getString("database.password", "");

        dailyRewardHour = config.getInt("daily.rewardResetHour", 24);
    }
}
