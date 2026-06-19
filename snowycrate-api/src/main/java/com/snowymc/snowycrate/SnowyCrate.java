package com.snowymc.snowycrate;

import com.snowymc.snowycrate.config.ConfigManager;
import com.snowymc.snowycrate.config.LangManager;
import com.snowymc.snowycrate.crate.CrateManager;
import com.snowymc.snowycrate.daily.DailyManager;
import com.snowymc.snowycrate.database.DatabaseManager;
import com.snowymc.snowycrate.command.MainCommand;
import com.snowymc.snowycrate.command.CrateCommand;
import com.snowymc.snowycrate.command.DailyCommand;
import com.snowymc.snowycrate.listener.InventoryListener;
import com.snowymc.snowycrate.listener.CrateOpenListener;
import com.snowymc.snowycrate.menu.MenuManager;
import com.snowymc.snowycrate.reward.RewardExecutor;
import com.snowymc.snowycrate.util.UpdateChecker;
import lombok.Getter;
import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;

public final class SnowyCrate extends JavaPlugin {

    @Getter private static SnowyCrate instance;

    @Getter private ConfigManager configManager;
    @Getter private LangManager langManager;
    @Getter private CrateManager crateManager;
    @Getter private DailyManager dailyManager;
    @Getter private DatabaseManager databaseManager;
    @Getter private MenuManager menuManager;
    @Getter private RewardExecutor rewardExecutor;

    @Override
    public void onEnable() {
        instance = this;

        // Config
        saveDefaultConfig();
        this.configManager = new ConfigManager(this);
        this.langManager = new LangManager(this);

        // Database
        this.databaseManager = new DatabaseManager(this);
        this.databaseManager.initialize();

        // Core systems
        this.rewardExecutor = new RewardExecutor(this);
        this.crateManager = new CrateManager(this);
        this.dailyManager = new DailyManager(this);
        this.menuManager = new MenuManager(this);

        // Commands
        getCommand("snowycrate").setExecutor(new MainCommand(this));
        getCommand("crate").setExecutor(new CrateCommand(this));
        getCommand("daily").setExecutor(new DailyCommand(this));

        // Listeners
        Bukkit.getPluginManager().registerEvents(new InventoryListener(this), this);
        Bukkit.getPluginManager().registerEvents(new CrateOpenListener(this), this);

        // bStats (optional, loaded via reflection)
        initBStats();

        getLogger().info("SnowyCrate v" + getDescription().getVersion() + " enabled!");
        getLogger().info("Website: https://snowymc.top");

        // Update check
        new UpdateChecker(this).checkAsync();
    }

    private void initBStats() {
        try {
            int bstatsId = getConfig().getInt("bstats-id", 0);
            if (bstatsId > 0) {
                Class<?> metricsClass = Class.forName("org.bstats.bukkit.Metrics");
                metricsClass.getConstructor(JavaPlugin.class, int.class)
                        .newInstance(this, bstatsId);
            }
        } catch (Exception ignored) {}
    }

    @Override
    public void onDisable() {
        if (databaseManager != null) {
            databaseManager.shutdown();
        }
        instance = null;
    }
}
