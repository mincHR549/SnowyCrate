package com.snowymc.snowycrate.reward;

import com.snowymc.snowycrate.SnowyCrate;
import com.snowymc.snowycrate.crate.Reward;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.RegisteredServiceProvider;

import java.util.Base64;

public class RewardExecutor {

    private final SnowyCrate plugin;
    private Object economy;
    private boolean vaultFound = false;

    public RewardExecutor(SnowyCrate plugin) {
        this.plugin = plugin;
        setupEconomy();
    }

    private void setupEconomy() {
        try {
            Class<?> econClass = Class.forName("net.milkbowl.vault.economy.Economy");
            RegisteredServiceProvider<?> rsp = Bukkit.getServicesManager()
                    .getRegistration(econClass);
            if (rsp != null) {
                economy = rsp.getProvider();
                vaultFound = true;
            }
        } catch (ClassNotFoundException ignored) {}
    }

    public void executeReward(Player player, Reward reward) {
        // Execute commands
        for (String cmd : reward.getCommands()) {
            String parsed = cmd.replace("%player%", player.getName());
            Bukkit.dispatchCommand(Bukkit.getConsoleSender(), parsed);
        }

        // Money (Vault via reflection)
        if (reward.getMoney() > 0 && vaultFound) {
            giveMoney(player, reward.getMoney());
        }

        // PlayerPoints
        if (reward.getPlayerPoints() > 0) {
            givePoints(player, reward.getPlayerPoints());
        }

        // Exp
        if (reward.getExp() > 0) {
            player.giveExp(reward.getExp());
        }

        // Item stack from base64
        if (!reward.getItemStackBase64().isEmpty()) {
            try {
                byte[] data = Base64.getDecoder().decode(reward.getItemStackBase64());
                player.getWorld().dropItemNaturally(player.getLocation(),
                        org.bukkit.inventory.ItemStack.deserializeBytes(data));
            } catch (Exception ignored) {}
        }

        // Broadcast
        if (reward.isBroadcast() && !reward.getBroadcastMessage().isEmpty()) {
            Bukkit.broadcastMessage(
                    org.bukkit.ChatColor.translateAlternateColorCodes('&',
                            reward.getBroadcastMessage().replace("%player%", player.getName())));
        }
    }

    private void giveMoney(Player player, int amount) {
        try {
            economy.getClass().getMethod("depositPlayer", Player.class, double.class)
                    .invoke(economy, player, (double) amount);
        } catch (Exception ignored) {}
    }

    private void givePoints(Player player, int amount) {
        if (Bukkit.getPluginManager().getPlugin("PlayerPoints") == null) return;
        try {
            Class<?> ppClass = Class.forName("org.black_ixx.playerpoints.PlayerPoints");
            Object api = Bukkit.getServicesManager().getRegistration(ppClass);
            if (api != null) {
                Object ppInstance = ppClass.getMethod("getAPI").invoke(api);
                ppInstance.getClass().getMethod("give", java.util.UUID.class, int.class)
                        .invoke(ppInstance, player.getUniqueId(), amount);
            }
        } catch (Exception ignored) {}
    }
}
