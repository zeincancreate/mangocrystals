package com.crystalsafe;

import com.sk89q.worldguard.WorldGuard;
import org.bukkit.plugin.java.JavaPlugin;

public class CrystalSafePlugin extends JavaPlugin {
    
    private RegionManager regionManager;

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
        getCommand("crystalguard").setExecutor(commandHandler);
        
        getServer().getPluginManager().registerEvents(new CrystalListener(this), this);
        
        getLogger().info("[CrystalGuard] Starting up - Made with love by zein ;)");
    }

    @Override
    public void onDisable() {
        getLogger().info("CrystalSafe has been disabled!");
    }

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
}
