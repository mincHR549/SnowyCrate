package com.snowymc.snowycrate.menu;

import com.snowymc.snowycrate.SnowyCrate;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Manages all menu instances and tracks open menus per player.
 */
public class MenuManager {

    private final SnowyCrate plugin;
    private final Map<UUID, Menu> openMenus = new HashMap<>();

    public MenuManager(SnowyCrate plugin) {
        this.plugin = plugin;
    }

    public void openCrateList(Player player) {
        CrateListMenu menu = new CrateListMenu(plugin, player);
        menu.open();
        openMenus.put(player.getUniqueId(), menu);
    }

    public void openCrateEditor(Player player, String crateId) {
        CrateEditMenu menu = new CrateEditMenu(plugin, player, crateId);
        menu.open();
        openMenus.put(player.getUniqueId(), menu);
    }

    public void openRewardEditor(Player player, String crateId, int rewardIndex) {
        RewardEditMenu menu = new RewardEditMenu(plugin, player, crateId, rewardIndex);
        menu.open();
        openMenus.put(player.getUniqueId(), menu);
    }

    public Menu getOpenMenu(UUID uuid) {
        return openMenus.get(uuid);
    }

    public void removeMenu(UUID uuid) {
        openMenus.remove(uuid);
    }
}
