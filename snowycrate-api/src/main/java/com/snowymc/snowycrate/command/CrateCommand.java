package com.snowymc.snowycrate.command;

import com.snowymc.snowycrate.SnowyCrate;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

/**
 * /crate command — alias for /snowycrate
 */
public class CrateCommand implements CommandExecutor {

    private final SnowyCrate plugin;

    public CrateCommand(SnowyCrate plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        // Forward to MainCommand
        return plugin.getCommand("snowycrate").getExecutor().onCommand(sender, command, label, args);
    }
}
