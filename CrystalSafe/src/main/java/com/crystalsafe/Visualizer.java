package com.crystalsafe;

import com.sk89q.worldedit.bukkit.BukkitAdapter;
import com.sk89q.worldguard.protection.regions.ProtectedRegion;
import com.sk89q.worldguard.protection.regions.RegionContainer;
import com.sk89q.worldguard.protection.regions.RegionManager;
import com.sk89q.worldguard.WorldGuard;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.World;
import org.bukkit.scheduler.BukkitTask;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public class Visualizer {
    private final CrystalSafePlugin plugin;
    private BukkitTask task;

    public Visualizer(CrystalSafePlugin plugin) {
        this.plugin = plugin;
    }

    public void showAllEnabledRegions(int durationSeconds) {
        RegionContainer container = WorldGuard.getInstance().getPlatform().getRegionContainer();
        final int density = 5; // samples per edge
        final int maxParticlesPerTick = 500;
        task = Bukkit.getScheduler().runTaskTimer(plugin, () -> {
            int emitted = 0;
            for (World world : Bukkit.getWorlds()) {
                RegionManager mgr = container.get(BukkitAdapter.adapt(world));
                if (mgr == null) continue;
                Collection<ProtectedRegion> regions = mgr.getRegions().values();
                for (ProtectedRegion region : regions) {
                    if (!plugin.getRegionManager().isRegionEnabled(region.getId())) continue;
                    com.sk89q.worldedit.math.BlockVector3 min = region.getMinimumPoint();
                    com.sk89q.worldedit.math.BlockVector3 max = region.getMaximumPoint();
                    double minX = min.getX();
                    double minY = min.getY();
                    double minZ = min.getZ();
                    double maxX = max.getX();
                    double maxY = max.getY();
                    double maxZ = max.getZ();

                    double y = Math.max(minY, Math.min(maxY, minY + 1));
                    y += 1.0; // show above ground

                    // sample along edges: x-min to x-max at z=minZ and z=maxZ
                    for (int i = 0; i <= density; i++) {
                        if (emitted > maxParticlesPerTick) break;
                        double t = (double) i / (double) density;
                        double x = minX + (maxX - minX) * t;
                        Location loc1 = new Location(world, x + 0.5, y, minZ + 0.5);
                        Location loc2 = new Location(world, x + 0.5, y, maxZ + 0.5);
                        world.spawnParticle(Particle.END_ROD, loc1, 1, 0, 0, 0, 0);
                        world.spawnParticle(Particle.END_ROD, loc2, 1, 0, 0, 0, 0);
                        emitted += 2;
                    }

                    // sample along edges: z-min to z-max at x=minX and x=maxX
                    for (int i = 0; i <= density; i++) {
                        if (emitted > maxParticlesPerTick) break;
                        double t = (double) i / (double) density;
                        double z = minZ + (maxZ - minZ) * t;
                        Location loc1 = new Location(world, minX + 0.5, y, z + 0.5);
                        Location loc2 = new Location(world, maxX + 0.5, y, z + 0.5);
                        world.spawnParticle(Particle.END_ROD, loc1, 1, 0, 0, 0, 0);
                        world.spawnParticle(Particle.END_ROD, loc2, 1, 0, 0, 0, 0);
                        emitted += 2;
                    }
                    if (emitted > maxParticlesPerTick) break;
                }
                if (emitted > maxParticlesPerTick) break;
            }
        }, 0L, 10L); // update every 10 ticks (0.5s)

        Bukkit.getScheduler().runTaskLater(plugin, this::stop, durationSeconds * 20L);
    }

    public void stop() {
        if (task != null) task.cancel();
    }
}
