package com.snowymc.snowycrate.crate;

import com.snowymc.snowycrate.SnowyCrate;
import lombok.Getter;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;

public class CrateManager {

    private final SnowyCrate plugin;
    @Getter private final Map<String, Crate> crates = new LinkedHashMap<>();
    private final File cratesDir;

    public CrateManager(SnowyCrate plugin) {
        this.plugin = plugin;
        this.cratesDir = new File(plugin.getDataFolder(), "crates");
        loadCrates();
    }

    public void loadCrates() {
        crates.clear();
        if (!cratesDir.exists()) {
            cratesDir.mkdirs();
            createDefaultCrate();
            return;
        }

        File[] files = cratesDir.listFiles((dir, name) -> name.endsWith(".yml"));
        if (files == null || files.length == 0) {
            createDefaultCrate();
            return;
        }

        for (File file : files) {
            YamlConfiguration config = YamlConfiguration.loadConfiguration(file);
            String id = config.getString("id", file.getName().replace(".yml", ""));
            Crate crate = Crate.builder()
                    .id(id)
                    .displayName(config.getString("displayName", "&6Crate"))
                    .itemMaterial(config.getString("itemMaterial", "CHEST"))
                    .itemData(config.getInt("itemData", 0))
                    .lore(config.getStringList("lore"))
                    .dailyFreeKeys(config.getInt("dailyFreeKeys", 0))
                    .broadcastOnWin(config.getBoolean("broadcastOnWin", true))
                    .openSound(config.getString("openSound", "BLOCK_CHEST_OPEN"))
                    .animationType(config.getString("animationType", "spin"))
                    .requireKey(config.getBoolean("requireKey", true))
                    .animationDuration(config.getInt("animationDuration", 40))
                    .slot(config.getInt("slot", -1))
                    .rewards(loadRewards(config.getConfigurationSection("rewards")))
                    .build();
            crates.put(id, crate);
        }
        plugin.getLogger().info("Loaded " + crates.size() + " crates.");
    }

    private List<Reward> loadRewards(ConfigurationSection section) {
        List<Reward> rewards = new ArrayList<>();
        if (section == null) return rewards;

        for (String key : section.getKeys(false)) {
            ConfigurationSection rs = section.getConfigurationSection(key);
            if (rs == null) continue;
            rewards.add(Reward.builder()
                    .id(key)
                    .displayName(rs.getString("displayName", "&aReward"))
                    .itemMaterial(rs.getString("itemMaterial", "DIAMOND"))
                    .itemData(rs.getInt("itemData", 0))
                    .amount(rs.getInt("amount", 1))
                    .chance(rs.getDouble("chance", 10.0))
                    .commands(rs.getStringList("commands"))
                    .money(rs.getInt("money", 0))
                    .playerPoints(rs.getInt("playerPoints", 0))
                    .exp(rs.getInt("exp", 0))
                    .permission(rs.getString("permission", ""))
                    .firework(rs.getBoolean("firework", true))
                    .broadcast(rs.getBoolean("broadcast", false))
                    .broadcastMessage(rs.getString("broadcastMessage", ""))
                    .itemStackBase64(rs.getString("itemStackBase64", ""))
                    .isDisplayItem(rs.getBoolean("isDisplayItem", false))
                    .build());
        }
        return rewards;
    }

    public void saveCrate(Crate crate) {
        YamlConfiguration config = new YamlConfiguration();
        config.set("id", crate.getId());
        config.set("displayName", crate.getDisplayName());
        config.set("itemMaterial", crate.getItemMaterial());
        config.set("itemData", crate.getItemData());
        config.set("lore", crate.getLore());
        config.set("dailyFreeKeys", crate.getDailyFreeKeys());
        config.set("broadcastOnWin", crate.isBroadcastOnWin());
        config.set("openSound", crate.getOpenSound());
        config.set("animationType", crate.getAnimationType());
        config.set("requireKey", crate.isRequireKey());
        config.set("animationDuration", crate.getAnimationDuration());
        config.set("slot", crate.getSlot());

        ConfigurationSection rs = config.createSection("rewards");
        int i = 0;
        for (Reward reward : crate.getRewards()) {
            String key = String.valueOf(i++);
            rs.set(key + ".displayName", reward.getDisplayName());
            rs.set(key + ".itemMaterial", reward.getItemMaterial());
            rs.set(key + ".itemData", reward.getItemData());
            rs.set(key + ".amount", reward.getAmount());
            rs.set(key + ".chance", reward.getChance());
            rs.set(key + ".commands", reward.getCommands());
            rs.set(key + ".money", reward.getMoney());
            rs.set(key + ".playerPoints", reward.getPlayerPoints());
            rs.set(key + ".exp", reward.getExp());
            rs.set(key + ".permission", reward.getPermission());
            rs.set(key + ".firework", reward.isFirework());
            rs.set(key + ".broadcast", reward.isBroadcast());
            rs.set(key + ".broadcastMessage", reward.getBroadcastMessage());
            rs.set(key + ".itemStackBase64", reward.getItemStackBase64());
        }

        try {
            config.save(new File(cratesDir, crate.getId() + ".yml"));
            crates.put(crate.getId(), crate);
        } catch (Exception e) {
            plugin.getLogger().severe("Failed to save crate " + crate.getId() + ": " + e.getMessage());
        }
    }

    public void deleteCrate(String id) {
        File file = new File(cratesDir, id + ".yml");
        if (file.exists()) file.delete();
        crates.remove(id);
    }

    public Crate getCrate(String id) {
        return crates.get(id);
    }

    /**
     * Roll a reward from a crate based on chance weights.
     */
    public Reward rollReward(Crate crate) {
        List<Reward> rewards = crate.getRewards();
        if (rewards.isEmpty()) return null;

        double total = rewards.stream().mapToDouble(Reward::getChance).sum();
        double roll = ThreadLocalRandom.current().nextDouble() * total;
        double cumulative = 0;

        for (Reward reward : rewards) {
            cumulative += reward.getChance();
            if (roll <= cumulative) {
                return reward;
            }
        }
        return rewards.get(rewards.size() - 1);
    }

    private void createDefaultCrate() {
        Crate crate = Crate.builder()
                .id("votecrate")
                .displayName("&6&lVote Crate")
                .itemMaterial("CHEST")
                .lore(Arrays.asList("&7Vote for the server", "&7and get rewards!", "", "&eClick to open"))
                .dailyFreeKeys(1)
                .broadcastOnWin(true)
                .animationType("spin")
                .requireKey(true)
                .build();

        crate.getRewards().add(Reward.builder()
                .id("0").displayName("&aCommon Reward").itemMaterial("DIAMOND")
                .chance(50).commands(Arrays.asList("give %player% diamond 1"))
                .money(100).build());

        crate.getRewards().add(Reward.builder()
                .id("1").displayName("&bRare Reward").itemMaterial("EMERALD")
                .chance(30).commands(Arrays.asList("give %player% emerald 3"))
                .money(500).firework(true).build());

        crate.getRewards().add(Reward.builder()
                .id("2").displayName("&6Legendary!").itemMaterial("GOLD_INGOT")
                .chance(15).commands(Arrays.asList("give %player% netherite_ingot 1"))
                .money(1000).firework(true).broadcast(true)
                .broadcastMessage("&6%player% &egot a legendary reward from the crate!").build());

        crate.getRewards().add(Reward.builder()
                .id("3").displayName("&d&lMythic").itemMaterial("NETHER_STAR")
                .chance(5).commands(Arrays.asList("give %player% nether_star 1"))
                .money(5000).playerPoints(50).firework(true).broadcast(true)
                .broadcastMessage("&d&l%player% &dwon the MYTHIC reward!").build());

        saveCrate(crate);
    }
}
