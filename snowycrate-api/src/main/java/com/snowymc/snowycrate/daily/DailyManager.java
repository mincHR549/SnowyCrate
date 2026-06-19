package com.snowymc.snowycrate.daily;

import com.snowymc.snowycrate.SnowyCrate;
import lombok.Getter;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.*;

/**
 * Manages daily reward claiming and streak tracking.
 */
public class DailyManager {

    private final SnowyCrate plugin;
    @Getter private final List<DailyRewardTier> tiers;

    public DailyManager(SnowyCrate plugin) {
        this.plugin = plugin;
        this.tiers = new ArrayList<>();
        loadTiers();
    }

    private void loadTiers() {
        // Default tiers — will be loaded from config
        tiers.add(new DailyRewardTier(1, Arrays.asList(
                "give %player% diamond 1", "eco give %player% 50")));
        tiers.add(new DailyRewardTier(3, Arrays.asList(
                "give %player% diamond 3", "eco give %player% 200")));
        tiers.add(new DailyRewardTier(7, Arrays.asList(
                "give %player% diamond 5", "eco give %player% 500",
                "give %player% experience_bottle 16")));
        tiers.add(new DailyRewardTier(14, Arrays.asList(
                "give %player% emerald 5", "eco give %player% 1000",
                "give %player% netherite_ingot 1")));
        tiers.add(new DailyRewardTier(30, Arrays.asList(
                "give %player% netherite_ingot 3", "eco give %player% 5000",
                "give %player% elytra 1")));
    }

    /**
     * Check if the player can claim daily reward.
     * @return true if can claim, false if already claimed today
     */
    public boolean canClaim(Player player) {
        OptionalLong lastClaim = plugin.getDatabaseManager().getLastDailyClaim(player.getUniqueId());
        if (lastClaim.isEmpty()) return true;

        long now = System.currentTimeMillis();
        long diff = now - lastClaim.getAsLong();
        return diff >= 86400000; // 24 hours
    }

    /**
     * Get the remaining time until next claim.
     * @return millis until next claim, or 0 if claimable
     */
    public long getTimeUntilNextClaim(Player player) {
        OptionalLong lastClaim = plugin.getDatabaseManager().getLastDailyClaim(player.getUniqueId());
        if (lastClaim.isEmpty()) return 0;

        long next = lastClaim.getAsLong() + 86400000;
        long remaining = next - System.currentTimeMillis();
        return Math.max(0, remaining);
    }

    /**
     * Claim daily reward for player.
     * @return the new streak count
     */
    public int claim(Player player) {
        plugin.getDatabaseManager().claimDaily(player.getUniqueId(), player.getName());
        int streak = plugin.getDatabaseManager().getDailyStreak(player.getUniqueId()).orElse(1);

        // Execute tier rewards
        for (DailyRewardTier tier : tiers) {
            if (streak >= tier.getDay()) {
                for (String cmd : tier.getCommands()) {
                    Bukkit.dispatchCommand(Bukkit.getConsoleSender(),
                            cmd.replace("%player%", player.getName()));
                }
            }
        }

        return streak;
    }

    public int getStreak(Player player) {
        return plugin.getDatabaseManager().getDailyStreak(player.getUniqueId()).orElse(0);
    }
}
