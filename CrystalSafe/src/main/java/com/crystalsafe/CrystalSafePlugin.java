package com.crystalsafe;

import com.sk89q.worldguard.WorldGuard;
import org.bukkit.plugin.java.JavaPlugin;

/**
 * Main plugin class for CrystalSafe.
 * Handles startup, shutdown, and registration of commands/listeners.
 */
public class CrystalSafePlugin extends JavaPlugin {

    private RegionManager regionManager;
    private int cleanupTaskId = -1;

    @Override
    public void onEnable() {
        if (!checkWorldGuard()) {
            getLogger().severe("WorldGuard not found! This plugin requires WorldGuard to function.");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        saveDefaultConfig();

        this.regionManager = new RegionManager(this);

    CrystalSafeCommand commandHandler = new CrystalSafeCommand(this);
    getCommand("crystalsafe").setExecutor(commandHandler);
    getCommand("crystalsafe").setTabCompleter(new CrystalSafeTabCompleter());

    getServer().getPluginManager().registerEvents(new CrystalListener(this), this);
    getServer().getPluginManager().registerEvents(new GUIListener(this), this);

        getLogger().info("[CrystalSafe] Starting up - Made with love by Z31N ;)");

        // schedule temp access cleanup every 30 seconds
        cleanupTaskId = getServer().getScheduler().scheduleSyncRepeatingTask(this, () -> {
            java.util.List<String> expired = regionManager.cleanupExpired();
            for (String r : expired) {
                getServer().getOnlinePlayers().stream().filter(p -> p.hasPermission("crystalsafe.admin")).forEach(p -> p.sendMessage(net.kyori.adventure.text.Component.text("Temporary access expired for region: " + r)));
            }
        }, 20L, 20L * 30);
    }

    @Override
    public void onDisable() {
        getLogger().info("CrystalSafe has been disabled!");
        if (cleanupTaskId != -1) {
            getServer().getScheduler().cancelTask(cleanupTaskId);
        }
    }

    /**
     * Reloads the plugin's configuration and region manager.
     */
    public void reload() {
        reloadConfig();
        this.regionManager = new RegionManager(this);
    }

    /**
     * Checks if WorldGuard is present.
     */
    private boolean checkWorldGuard() {
        try {
            WorldGuard.getInstance();
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public RegionManager getRegionManager() {
        return regionManager;
    }

    /**
     * Sends a component message to all online admins (players with crystalsafe.admin).
     */
    public void notifyAdmins(net.kyori.adventure.text.Component message) {
        getServer().getOnlinePlayers().stream()
                .filter(p -> p.hasPermission("crystalsafe.admin"))
                .forEach(p -> p.sendMessage(message));
    }
}
