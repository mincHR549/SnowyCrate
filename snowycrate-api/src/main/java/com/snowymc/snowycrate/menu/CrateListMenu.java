package com.snowymc.snowycrate.menu;

import com.snowymc.snowycrate.SnowyCrate;
import com.snowymc.snowycrate.crate.Crate;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.stream.Collectors;

/**
 * Main crate list GUI — shows all available crates.
 */
public class CrateListMenu extends Menu {

    public CrateListMenu(SnowyCrate plugin, Player player) {
        super(plugin, player, "&8Crates", 3);
    }

    @Override
    public void setItems() {
        // Fill border with glass
        ItemStack border = createItem("BLACK_STAINED_GLASS_PANE", " ");
        fillBorder(border);

        int slot = 10;
        for (Crate crate : plugin.getCrateManager().getCrates().values()) {
            if (slot >= size - 1) break;

            ItemStack item = new ItemStack(
                    Material.matchMaterial(crate.getItemMaterial()) != null
                            ? Material.matchMaterial(crate.getItemMaterial())
                            : Material.CHEST);
            ItemMeta meta = item.getItemMeta();
            if (meta != null) {
                meta.setDisplayName(color(crate.getDisplayName()));
                meta.setLore(crate.getLore().stream().map(this::color).collect(Collectors.toList()));
                item.setItemMeta(meta);
            }
            inventory.setItem(slot++, item);
        }
    }
}
