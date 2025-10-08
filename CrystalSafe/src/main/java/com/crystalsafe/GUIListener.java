package com.crystalsafe;

import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;

public class GUIListener implements Listener {
    private final CrystalSafePlugin plugin;

    public GUIListener(CrystalSafePlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (event.getView().getTitle().startsWith("CrystalSafe Regions")) {
            event.setCancelled(true);
            RegionMenu menu = new RegionMenu(plugin);
            menu.handleClick(event);
        }
    }
}
