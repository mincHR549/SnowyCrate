package com.snowymc.snowycrate.menu;

import com.snowymc.snowycrate.SnowyCrate;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Base class for all SnowyCrate inventories.
 */
public abstract class Menu implements InventoryHolder {

    protected final SnowyCrate plugin;
    protected final Player player;
    protected Inventory inventory;
    protected final String title;
    protected final int size;

    public Menu(SnowyCrate plugin, Player player, String title, int rows) {
        this.plugin = plugin;
        this.player = player;
        this.title = color(title);
        this.size = rows * 9;
    }

    public abstract void setItems();

    public void open() {
        inventory = Bukkit.createInventory(this, size, title);
        setItems();
        player.openInventory(inventory);
    }

    @Override
    public Inventory getInventory() {
        return inventory;
    }

    protected ItemStack createItem(String material, String displayName, String... lore) {
        ItemStack item = new ItemStack(
                org.bukkit.Material.matchMaterial(material) != null
                        ? org.bukkit.Material.matchMaterial(material)
                        : org.bukkit.Material.STONE);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(color(displayName));
            if (lore.length > 0) {
                meta.setLore(Arrays.stream(lore)
                        .map(this::color)
                        .collect(Collectors.toList()));
            }
            item.setItemMeta(meta);
        }
        return item;
    }

    protected void fillBorder(ItemStack item) {
        for (int i = 0; i < size; i++) {
            if (inventory.getItem(i) == null) {
                // Only fill border slots
                int row = i / 9;
                int col = i % 9;
                if (row == 0 || row == (size / 9) - 1 || col == 0 || col == 8) {
                    inventory.setItem(i, item);
                }
            }
        }
    }

    protected String color(String s) {
        return org.bukkit.ChatColor.translateAlternateColorCodes('&', s);
    }
}
