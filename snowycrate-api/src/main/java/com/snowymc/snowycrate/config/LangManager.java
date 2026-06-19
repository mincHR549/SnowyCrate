package com.snowymc.snowycrate.config;

import com.snowymc.snowycrate.SnowyCrate;
import lombok.Getter;
import org.bukkit.ChatColor;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;

public class LangManager {

    private final SnowyCrate plugin;
    private YamlConfiguration lang;

    @Getter private String prefix;
    @Getter private String noPermission;
    @Getter private String crateNotFound;
    @Getter private String crateOpened;
    @Getter private String noKey;
    @Getter private String rewardReceived;
    @Getter private String dailyAlreadyClaimed;
    @Getter private String dailyClaimed;
    @Getter private String dailyReset;
    @Getter private String playerOnly;
    @Getter private String reloadSuccess;
    @Getter private String giveSuccess;
    @Getter private String invalidArgs;

    public LangManager(SnowyCrate plugin) {
        this.plugin = plugin;
        load();
    }

    public void load() {
        File langFile = new File(plugin.getDataFolder(), "lang.yml");
        if (!langFile.exists()) {
            plugin.saveResource("lang.yml", false);
        }
        lang = YamlConfiguration.loadConfiguration(langFile);

        prefix = color(lang.getString("prefix", "&8[&bSnowyCrate&8]"));
        noPermission = prefix + color(lang.getString("noPermission", "&cYou don't have permission!"));
        crateNotFound = prefix + color(lang.getString("crateNotFound", "&cCrate not found!"));
        crateOpened = prefix + color(lang.getString("crateOpened", "&aYou opened a &6%crate%&a!"));
        noKey = prefix + color(lang.getString("noKey", "&cYou don't have a key for this crate!"));
        rewardReceived = prefix + color(lang.getString("rewardReceived", "&aYou received: &6%reward%"));
        dailyAlreadyClaimed = prefix + color(lang.getString("dailyAlreadyClaimed", "&cYou already claimed your daily reward!"));
        dailyClaimed = prefix + color(lang.getString("dailyClaimed", "&aDaily reward claimed! &7Come back tomorrow."));
        dailyReset = prefix + color(lang.getString("dailyReset", "&aYour daily streak has been reset."));
        playerOnly = prefix + color(lang.getString("playerOnly", "&cThis command can only be used by players!"));
        reloadSuccess = prefix + color(lang.getString("reloadSuccess", "&aConfiguration reloaded!"));
        giveSuccess = prefix + color(lang.getString("giveSuccess", "&aGave %player% %amount% %crate% key(s)."));
        invalidArgs = prefix + color(lang.getString("invalidArgs", "&cInvalid arguments! Use /crate help"));
    }

    private String color(String s) {
        return ChatColor.translateAlternateColorCodes('&', s);
    }
}
