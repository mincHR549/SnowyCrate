package com.snowymc.snowycrate.command;

import com.snowymc.snowycrate.SnowyCrate;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

/**
 * /daily command — quick daily reward claim.
 */
public class DailyCommand implements CommandExecutor {

    private final SnowyCrate plugin;

    public DailyCommand(SnowyCrate plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage(plugin.getLangManager().getPlayerOnly());
            return true;
        }

        Player player = (Player) sender;

        if (!plugin.getDailyManager().canClaim(player)) {
            long timeLeft = plugin.getDailyManager().getTimeUntilNextClaim(player);
            long hours = timeLeft / 3600000;
            long minutes = (timeLeft % 3600000) / 60000;
            player.sendMessage(plugin.getLangManager().getDailyAlreadyClaimed()
                    + " §7(" + hours + "h " + minutes + "m)");
            return true;
        }

        int streak = plugin.getDailyManager().claim(player);
        player.sendMessage(plugin.getLangManager().getDailyClaimed()
                + " §7(Streak: §e" + streak + "§7)");
        return true;
    }
}
