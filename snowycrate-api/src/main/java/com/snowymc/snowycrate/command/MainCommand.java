package com.snowymc.snowycrate.command;

import com.snowymc.snowycrate.SnowyCrate;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class MainCommand implements CommandExecutor {

    private final SnowyCrate plugin;

    public MainCommand(SnowyCrate plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            sendHelp(sender);
            return true;
        }

        switch (args[0].toLowerCase()) {
            case "list":
            case "crates":
                if (!(sender instanceof Player)) {
                    sender.sendMessage(plugin.getLangManager().getPlayerOnly());
                    return true;
                }
                plugin.getMenuManager().openCrateList((Player) sender);
                return true;

            case "daily":
                if (!(sender instanceof Player)) {
                    sender.sendMessage(plugin.getLangManager().getPlayerOnly());
                    return true;
                }
                Player player = (Player) sender;
                handleDaily(player);
                return true;

            case "give":
                if (!sender.hasPermission("snowycrate.admin")) {
                    sender.sendMessage(plugin.getLangManager().getNoPermission());
                    return true;
                }
                return handleGive(sender, args);

            case "reload":
                if (!sender.hasPermission("snowycrate.admin")) {
                    sender.sendMessage(plugin.getLangManager().getNoPermission());
                    return true;
                }
                plugin.getConfigManager().reload();
                plugin.getLangManager().load();
                plugin.getCrateManager().loadCrates();
                sender.sendMessage(plugin.getLangManager().getReloadSuccess());
                return true;

            case "help":
            default:
                sendHelp(sender);
                return true;
        }
    }

    private void handleDaily(Player player) {
        if (!plugin.getDailyManager().canClaim(player)) {
            long timeLeft = plugin.getDailyManager().getTimeUntilNextClaim(player);
            long hours = timeLeft / 3600000;
            long minutes = (timeLeft % 3600000) / 60000;
            player.sendMessage(plugin.getLangManager().getDailyAlreadyClaimed()
                    + " §7(" + hours + "h " + minutes + "m)");
            return;
        }

        int streak = plugin.getDailyManager().claim(player);
        player.sendMessage(plugin.getLangManager().getDailyClaimed()
                + " §7(Streak: §e" + streak + "§7)");
    }

    private boolean handleGive(CommandSender sender, String[] args) {
        if (args.length < 4) {
            sender.sendMessage("§cUsage: /sc give <player> <crate> <amount>");
            return true;
        }

        Player target = plugin.getServer().getPlayer(args[1]);
        if (target == null) {
            sender.sendMessage("§cPlayer not found!");
            return true;
        }

        String crateId = args[2];
        int amount;
        try {
            amount = Integer.parseInt(args[3]);
        } catch (NumberFormatException e) {
            sender.sendMessage("§cInvalid amount!");
            return true;
        }

        if (plugin.getCrateManager().getCrate(crateId) == null) {
            sender.sendMessage(plugin.getLangManager().getCrateNotFound());
            return true;
        }

        plugin.getDatabaseManager().addKeys(target.getUniqueId(), crateId, amount);
        sender.sendMessage(plugin.getLangManager().getGiveSuccess()
                .replace("%player%", target.getName())
                .replace("%amount%", String.valueOf(amount))
                .replace("%crate%", crateId));
        return true;
    }

    private void sendHelp(CommandSender sender) {
        sender.sendMessage("§8§m----------------------------------------");
        sender.sendMessage("§6§lSnowyCrate §7v1.0.0 §8by §bSnowyMC");
        sender.sendMessage("§8§m----------------------------------------");
        sender.sendMessage("§e/sc crates §7- Open crate list");
        sender.sendMessage("§e/sc daily §7- Claim daily reward");
        sender.sendMessage("§e/sc give <player> <crate> <amount> §7- Give keys");
        sender.sendMessage("§e/sc reload §7- Reload config");
        sender.sendMessage("§e/sc help §7- Show this help");
        sender.sendMessage("§8§m----------------------------------------");
    }
}
