package com.crystalsafe;

import org.bukkit.configuration.file.FileConfiguration;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class RegionManager {
    
    private final CrystalSafePlugin plugin;
    private final Set<String> enabledRegions;

    public RegionManager(CrystalSafePlugin plugin) {
        this.plugin = plugin;
        this.enabledRegions = new HashSet<>();
        loadRegions();
    }

    private void loadRegions() {
        FileConfiguration config = plugin.getConfig();
        List<String> regions = config.getStringList("regions");
        if (regions != null) {
            enabledRegions.addAll(regions);
        }
    }

    public void saveRegions() {
        plugin.getConfig().set("regions", enabledRegions.stream().toList());
        plugin.saveConfig();
    }

    public boolean isRegionEnabled(String regionName) {
        return enabledRegions.contains(regionName);
    }

    public void enableRegion(String regionName) {
        enabledRegions.add(regionName);
        saveRegions();
    }

    public void disableRegion(String regionName) {
        enabledRegions.remove(regionName);
        saveRegions();
    }
}
