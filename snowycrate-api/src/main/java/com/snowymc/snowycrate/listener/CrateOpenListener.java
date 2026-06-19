package com.snowymc.snowycrate.listener;

import com.snowymc.snowycrate.SnowyCrate;
import com.snowymc.snowycrate.crate.Crate;
import com.snowymc.snowycrate.crate.Reward;
import com.snowymc.snowycrate.reward.RewardExecutor;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;

/**
 * Listens for players opening crates in the world (right-click on block).
 */
public class CrateOpenListener implements Listener {

    private final SnowyCrate plugin;

    public CrateOpenListener(SnowyCrate plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent event) {
        if (event.getAction() != Action.RIGHT_CLICK_BLOCK) return;
        if (event.getHand() != EquipmentSlot.HAND) return;

        // For future: check if block is a placed crate
        // For now, crates are opened via GUI
    }
}
