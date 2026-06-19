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
 * Edit menu for a specific reward inside a crate.
 */
public class RewardEditMenu extends Menu {

    private final String crateId;
    private final int rewardIndex;

    public RewardEditMenu(SnowyCrate plugin, Player player, String crateId, int rewardIndex) {
        super(plugin, player, "&8Edit Reward #" + rewardIndex, 4);
        this.crateId = crateId;
        this.rewardIndex = rewardIndex;
    }

    @Override
    public void setItems() {
        Crate crate = plugin.getCrateManager().getCrate(crateId);
        if (crate == null || rewardIndex >= crate.getRewards().size()) {
            player.sendMessage(plugin.getLangManager().getCrateNotFound());
            return;
        }

        Reward reward = crate.getRewards().get(rewardIndex);

        // Preview item
        ItemStack preview = new ItemStack(
                Material.matchMaterial(reward.getItemMaterial()) != null
                        ? Material.matchMaterial(reward.getItemMaterial())
                        : Material.STONE);
        ItemMeta meta = preview.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(color(reward.getDisplayName()));
            List<String> lore = new ArrayList<>();
            lore.add(color("&7Chance: &e" + reward.getChance() + "%"));
            lore.add(color("&7Money: &6$" + reward.getMoney()));
            lore.add(color("&7Points: &b" + reward.getPlayerPoints()));
            lore.add(color("&7Exp: &a" + reward.getExp()));
            if (reward.isBroadcast()) lore.add(color("&7Broadcast: &aYes"));
            if (reward.isFirework()) lore.add(color("&7Firework: &aYes"));
            meta.setLore(lore);
            preview.setItemMeta(meta);
        }
        inventory.setItem(4, preview);

        // Edit options
        inventory.setItem(19, createItem("NAME_TAG", "&eDisplay Name: &f" + reward.getDisplayName(),
                "&7Click to change"));
        inventory.setItem(20, createItem("GOLD_NUGGET", "&eChance: &f" + reward.getChance() + "%",
                "&7Click to change"));
        inventory.setItem(21, createItem("GOLD_INGOT", "&eMoney: &f" + reward.getMoney(),
                "&7Click to change"));
        inventory.setItem(22, createItem("EXPERIENCE_BOTTLE", "&eExp: &f" + reward.getExp(),
                "&7Click to change"));
        inventory.setItem(23, createItem("COMMAND_BLOCK", "&eCommands: &f" + reward.getCommands().size(),
                "&7Click to edit commands"));
        inventory.setItem(24, createItem("FIREWORK_ROCKET", "&eFirework: &f" + reward.isFirework(),
                "&7Click to toggle"));

        inventory.setItem(31, createItem("BARRIER", "&c&lDelete Reward",
                "&7Click to remove this reward"));
    }
}
