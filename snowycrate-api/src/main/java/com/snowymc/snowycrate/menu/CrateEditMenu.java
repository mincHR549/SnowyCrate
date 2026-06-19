package com.snowymc.snowycrate.menu;

import com.snowymc.snowycrate.SnowyCrate;
import com.snowymc.snowycrate.crate.Crate;
import com.snowymc.snowycrate.crate.Reward;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.List;

/**
 * Edit menu for a specific crate — shows all rewards and settings.
 */
public class CrateEditMenu extends Menu {

    private final String crateId;

    public CrateEditMenu(SnowyCrate plugin, Player player, String crateId) {
        super(plugin, player, "&8Edit: &6" + crateId, 6);
        this.crateId = crateId;
    }

    @Override
    public void setItems() {
        Crate crate = plugin.getCrateManager().getCrate(crateId);
        if (crate == null) {
            player.sendMessage(plugin.getLangManager().getCrateNotFound());
            return;
        }

        // Settings row
        inventory.setItem(0, createItem("NAME_TAG", "&eName: &f" + crate.getDisplayName(),
                "&7Click to rename"));
        inventory.setItem(1, createItem("CLOCK", "&eAnimation: &f" + crate.getAnimationType(),
                "&7Click to change"));
        inventory.setItem(2, createItem("TRIPWIRE_HOOK", "&eRequire Key: &f" + crate.isRequireKey(),
                "&7Click to toggle"));
        inventory.setItem(4, createItem("CHEST", "&eDaily Free Keys: &f" + crate.getDailyFreeKeys(),
                "&7Click to change"));
        inventory.setItem(8, createItem("BARRIER", "&c&lDelete Crate",
                "&7Click to delete this crate"));

        // Reward list
        int slot = 18;
        for (int i = 0; i < crate.getRewards().size(); i++) {
            Reward reward = crate.getRewards().get(i);
            if (slot >= 44) break;

            List<String> lore = new ArrayList<>();
            lore.add("&7Chance: &e" + reward.getChance() + "%");
            if (reward.getMoney() > 0) lore.add("&7Money: &6$" + reward.getMoney());
            if (reward.getPlayerPoints() > 0) lore.add("&7Points: &b" + reward.getPlayerPoints());
            lore.add("");
            lore.add("&eClick to edit");
            lore.add("&cShift+Click to remove");

            inventory.setItem(slot++, createItem(reward.getItemMaterial(),
                    "&b#" + i + " &f" + reward.getDisplayName(),
                    lore.toArray(new String[0])));
        }

        // Add reward button
        inventory.setItem(53, createItem("GREEN_DYE", "&a&lAdd Reward",
                "&7Click to add a new reward"));
    }
}
