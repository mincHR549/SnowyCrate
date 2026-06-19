package com.snowymc.snowycrate.listener;

import com.snowymc.snowycrate.SnowyCrate;
import com.snowymc.snowycrate.menu.CrateEditMenu;
import com.snowymc.snowycrate.menu.CrateListMenu;
import com.snowymc.snowycrate.menu.Menu;
import com.snowymc.snowycrate.menu.RewardEditMenu;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.InventoryHolder;

/**
 * Listens for inventory interactions on SnowyCrate menus.
 */
public class InventoryListener implements Listener {

    private final SnowyCrate plugin;

    public InventoryListener(SnowyCrate plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player)) return;
        InventoryHolder holder = event.getInventory().getHolder();
        if (!(holder instanceof Menu)) return;

        event.setCancelled(true);

        if (event.getCurrentItem() == null) return;

        Player player = (Player) event.getWhoClicked();
        int slot = event.getSlot();

        Menu menu = plugin.getMenuManager().getOpenMenu(player.getUniqueId());

        if (menu instanceof CrateListMenu) {
            handleCrateListClick(player, slot);
        } else if (menu instanceof CrateEditMenu) {
            handleCrateEditClick(player, slot, event.isShiftClick());
        } else if (menu instanceof RewardEditMenu) {
            handleRewardEditClick(player, slot);
        }
    }

    @EventHandler
    public void onClose(InventoryCloseEvent event) {
        if (!(event.getPlayer() instanceof Player)) return;
        plugin.getMenuManager().removeMenu(event.getPlayer().getUniqueId());
    }

    private void handleCrateListClick(Player player, int slot) {
        // Crate list items start at slot 10
        int index = slot - 10;
        if (index < 0 || index >= plugin.getCrateManager().getCrates().size()) return;

        String crateId = plugin.getCrateManager().getCrates().values()
                .stream().skip(index).findFirst().orElseThrow().getId();

        if (player.hasPermission("snowycrate.admin")) {
            plugin.getMenuManager().openCrateEditor(player, crateId);
        }
    }

    private void handleCrateEditClick(Player player, int slot, boolean shiftClick) {
        // Admin-only, already checked
        // Slot 8 = delete crate
        if (slot == 8) {
            // Will implement confirmation
            player.sendMessage("§cDelete crate — not yet implemented");
            return;
        }
        // Slot 53 = add reward
        if (slot == 53) {
            player.sendMessage("§aAdd reward — not yet implemented");
            return;
        }
        // Reward slots (18-44)
        if (slot >= 18 && slot <= 44) {
            int rewardIndex = slot - 18;
            // Need to get crateId from the menu
            player.sendMessage("§aEdit reward #" + rewardIndex);
        }
    }

    private void handleRewardEditClick(Player player, int slot) {
        // Reward edit options
        player.sendMessage("§eReward option slot " + slot + " — not yet implemented");
    }
}
