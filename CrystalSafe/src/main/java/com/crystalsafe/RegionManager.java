
package com.crystalsafe;

import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.configuration.file.FileConfiguration;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Manages enabled WorldGuard regions for End Crystal actions.
 * Handles enabling/disabling, block-damage settings and temporary access.
 */
public class RegionManager {
    private final JavaPlugin plugin;
    private final Set<String> enabledRegions;
    // per-region block damage setting (true = allow block damage)
    private final Map<String, Boolean> blockDamageMap;
    // temporary access expiries (epoch millis)
    private final Map<String, Long> tempAccessExpiries;

    public RegionManager(JavaPlugin plugin) {
        this.plugin = plugin;
        this.enabledRegions = new HashSet<>();
        this.blockDamageMap = new HashMap<>();
        this.tempAccessExpiries = new HashMap<>();
        loadFromConfig();
    }

    private void loadFromConfig() {
        FileConfiguration config = plugin.getConfig();
        // load regions
        for (String r : config.getStringList("regions")) {
            enabledRegions.add(r);
        }
        // load blockdamage per-region
        if (config.isConfigurationSection("blockdamage.regions")) {
            for (String key : config.getConfigurationSection("blockdamage.regions").getKeys(false)) {
                boolean val = config.getBoolean("blockdamage.regions." + key, true);
                blockDamageMap.put(key, val);
            }
        }
        // load temp access expiries
        if (config.isConfigurationSection("temp")) {
            for (String key : config.getConfigurationSection("temp").getKeys(false)) {
                long expiry = config.getLong("temp." + key, 0L);
                if (expiry > System.currentTimeMillis()) {
                    tempAccessExpiries.put(key, expiry);
                }
            }
        }
    }

    public void saveToConfig() {
        plugin.getConfig().set("regions", enabledRegions.stream().toList());
        // save blockdamage map
        for (Map.Entry<String, Boolean> e : blockDamageMap.entrySet()) {
            plugin.getConfig().set("blockdamage.regions." + e.getKey(), e.getValue());
        }
        // save temp expiries
        for (Map.Entry<String, Long> e : tempAccessExpiries.entrySet()) {
            plugin.getConfig().set("temp." + e.getKey(), e.getValue());
        }
        plugin.saveConfig();
    }

    public boolean isRegionEnabled(String regionName) {
        // check normal enabled set
        if (enabledRegions.contains(regionName)) return true;
        // check temporary access
        Long expiry = tempAccessExpiries.get(regionName);
        if (expiry != null) {
            if (expiry > System.currentTimeMillis()) return true;
            // expired
            tempAccessExpiries.remove(regionName);
            saveToConfig();
            return false;
        }
        return false;
    }

    public void enableRegion(String regionName) {
        enabledRegions.add(regionName);
        saveToConfig();
    }

    public void disableRegion(String regionName) {
        enabledRegions.remove(regionName);
        saveToConfig();
    }

    public Set<String> getEnabledRegions() {
        return new HashSet<>(enabledRegions);
    }

    public void setBlockDamage(String regionName, boolean allow) {
        blockDamageMap.put(regionName, allow);
        saveToConfig();
    }

    public boolean getBlockDamage(String regionName) {
        return blockDamageMap.getOrDefault(regionName, plugin.getConfig().getBoolean("blockdamage.default", true));
    }

    public void setTempAccess(String regionName, long expiryEpochMillis) {
        tempAccessExpiries.put(regionName, expiryEpochMillis);
        saveToConfig();
    }

    public void clearTempAccess(String regionName) {
        tempAccessExpiries.remove(regionName);
        saveToConfig();
    }

    /**
     * Removes expired temporary access entries and returns their region names.
     */
    public java.util.List<String> cleanupExpired() {
        java.util.List<String> expired = new java.util.ArrayList<>();
        long now = System.currentTimeMillis();
        java.util.Iterator<java.util.Map.Entry<String, Long>> it = tempAccessExpiries.entrySet().iterator();
        while (it.hasNext()) {
            java.util.Map.Entry<String, Long> e = it.next();
            if (e.getValue() <= now) {
                expired.add(e.getKey());
                it.remove();
            }
        }
        if (!expired.isEmpty()) saveToConfig();
        return expired;
    }
}
