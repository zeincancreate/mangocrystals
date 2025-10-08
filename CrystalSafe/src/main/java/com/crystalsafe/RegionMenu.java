package com.crystalsafe;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.List;

public class RegionMenu {
    private final CrystalSafePlugin plugin;

    public RegionMenu(CrystalSafePlugin plugin) {
        this.plugin = plugin;
    }

    public void open(Player player, int page) {
        List<String> regions = new ArrayList<>(plugin.getRegionManager().getEnabledRegions());
        int pageSize = 7; // slots 0..6 for regions, 7 prev, 8 next
        int from = page * pageSize;
        int to = Math.min(from + pageSize, regions.size());

        String title = "CrystalSafe Regions - " + (page + 1);
        Inventory inv = Bukkit.createInventory(null, 9, title);
        int i = 0;
        for (int idx = from; idx < to; idx++) {
            String r = regions.get(idx);
            ItemStack item = new ItemStack(org.bukkit.Material.END_CRYSTAL);
            ItemMeta meta = item.getItemMeta();
            meta.setDisplayName(ChatColor.YELLOW + r);
            List<String> lore = new ArrayList<>();
            lore.add(plugin.getRegionManager().getBlockDamage(r) ? "Block damage: ON" : "Block damage: OFF");
            lore.add("Left-click: Toggle enable/disable");
            lore.add("Right-click: Toggle block damage");
            meta.setLore(lore);
            item.setItemMeta(meta);
            inv.setItem(i++, item);
        }

        // add navigation if needed
        if (page > 0) {
            ItemStack prev = new ItemStack(org.bukkit.Material.ARROW);
            ItemMeta pm = prev.getItemMeta();
            pm.setDisplayName(ChatColor.GREEN + "Previous");
            prev.setItemMeta(pm);
            inv.setItem(7, prev);
        }
        if (to < regions.size()) {
            ItemStack next = new ItemStack(org.bukkit.Material.ARROW);
            ItemMeta nm = next.getItemMeta();
            nm.setDisplayName(ChatColor.GREEN + "Next");
            next.setItemMeta(nm);
            inv.setItem(8, next);
        }

        player.openInventory(inv);
    }

    public void handleClick(InventoryClickEvent event) {
        if (event.getCurrentItem() == null || event.getCurrentItem().getItemMeta() == null) return;
        String title = event.getView().getTitle();
        Player player = (Player) event.getWhoClicked();
        int page = 0;
        try {
            if (title.contains(" - ")) {
                String[] parts = title.split(" - ");
                page = Integer.parseInt(parts[1].trim()) - 1;
            }
        } catch (Exception ignored) {}

        int slot = event.getRawSlot();
        // navigation
        if (slot == 7 && event.getCurrentItem().getType() == org.bukkit.Material.ARROW) {
            open(player, Math.max(0, page - 1));
            return;
        }
        if (slot == 8 && event.getCurrentItem().getType() == org.bukkit.Material.ARROW) {
            open(player, page + 1);
            return;
        }

        // region slots 0..6
        if (slot < 0 || slot > 6) return;

        String display = event.getCurrentItem().getItemMeta().getDisplayName();
        String regionName = ChatColor.stripColor(display);

        // left click toggles enable/disable, right click toggles blockdamage
        if (event.isLeftClick()) {
            if (plugin.getRegionManager().isRegionEnabled(regionName)) {
                plugin.getRegionManager().disableRegion(regionName);
                player.sendMessage(net.kyori.adventure.text.Component.text("Disabled crystals in " + regionName).color(net.kyori.adventure.text.format.NamedTextColor.RED));
                plugin.notifyAdmins(net.kyori.adventure.text.Component.text("Crystals disabled in region " + regionName).color(net.kyori.adventure.text.format.NamedTextColor.YELLOW));
            } else {
                plugin.getRegionManager().enableRegion(regionName);
                player.sendMessage(net.kyori.adventure.text.Component.text("Enabled crystals in " + regionName).color(net.kyori.adventure.text.format.NamedTextColor.GREEN));
                plugin.notifyAdmins(net.kyori.adventure.text.Component.text("Crystals enabled in region " + regionName).color(net.kyori.adventure.text.format.NamedTextColor.YELLOW));
            }
            open(player, page);
        } else if (event.isRightClick()) {
            boolean current = plugin.getRegionManager().getBlockDamage(regionName);
            plugin.getRegionManager().setBlockDamage(regionName, !current);
            player.sendMessage(net.kyori.adventure.text.Component.text("Set block damage for " + regionName + " to " + (!current)).color(net.kyori.adventure.text.format.NamedTextColor.YELLOW));
            plugin.notifyAdmins(net.kyori.adventure.text.Component.text("Block damage for region " + regionName + " set to " + (!current)).color(net.kyori.adventure.text.format.NamedTextColor.YELLOW));
            open(player, page);
        }
    }
}
