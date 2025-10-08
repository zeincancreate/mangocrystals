package com.crystalsafe;

import com.sk89q.worldedit.bukkit.BukkitAdapter;
import com.sk89q.worldguard.WorldGuard;
import com.sk89q.worldguard.protection.ApplicableRegionSet;
import com.sk89q.worldguard.protection.managers.RegionManager;
import com.sk89q.worldguard.protection.regions.ProtectedRegion;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.EntityType;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.event.player.PlayerInteractEvent;

public class CrystalListener implements Listener {
    
    private final CrystalSafePlugin plugin;

    public CrystalListener(CrystalSafePlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = false)
    public void onCrystalPlace(PlayerInteractEvent event) {
        if (event.getAction() != Action.RIGHT_CLICK_BLOCK) {
            return;
        }

        if (event.getItem() == null || event.getItem().getType() != Material.END_CRYSTAL) {
            return;
        }

        if (event.getClickedBlock() == null) {
            return;
        }

        Location location = event.getClickedBlock().getRelative(event.getBlockFace()).getLocation();
        ProtectedRegion region = getHighestPriorityRegion(location);

        if (region != null && plugin.getRegionManager().isRegionEnabled(region.getId())) {
            event.setCancelled(false);
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = false)
    public void onCrystalExplode(EntityExplodeEvent event) {
        if (event.getEntityType() != EntityType.END_CRYSTAL) {
            return;
        }

        ProtectedRegion region = getHighestPriorityRegion(event.getLocation());

        if (region != null && plugin.getRegionManager().isRegionEnabled(region.getId())) {
            event.setCancelled(false);
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = false)
    public void onCrystalDamage(EntityDamageByEntityEvent event) {
        if (event.getEntityType() != EntityType.END_CRYSTAL) {
            return;
        }

        ProtectedRegion region = getHighestPriorityRegion(event.getEntity().getLocation());

        if (region != null && plugin.getRegionManager().isRegionEnabled(region.getId())) {
            event.setCancelled(false);
        }
    }

    private ProtectedRegion getHighestPriorityRegion(Location location) {
        RegionManager regionManager = WorldGuard.getInstance()
                .getPlatform()
                .getRegionContainer()
                .get(BukkitAdapter.adapt(location.getWorld()));

        if (regionManager == null) {
            return null;
        }

        ApplicableRegionSet regions = regionManager.getApplicableRegions(
                BukkitAdapter.asBlockVector(location)
        );

        ProtectedRegion highestPriority = null;
        for (ProtectedRegion region : regions) {
            if (highestPriority == null || region.getPriority() > highestPriority.getPriority()) {
                highestPriority = region;
            }
        }

        return highestPriority;
    }
}
