package com.crystalsafe;

import com.sk89q.worldedit.bukkit.BukkitAdapter;
import com.sk89q.worldguard.WorldGuard;
import com.sk89q.worldguard.protection.ApplicableRegionSet;
import com.sk89q.worldguard.protection.managers.RegionManager;
import com.sk89q.worldguard.protection.regions.ProtectedRegion;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class CrystalSafeCommand implements CommandExecutor {
    
    private final CrystalSafePlugin plugin;

    public CrystalSafeCommand(CrystalSafePlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (command.getName().equalsIgnoreCase("crystalguard")) {
            if (args.length == 1 && args[0].equalsIgnoreCase("info")) {
                sender.sendMessage(ChatColor.AQUA + "allows pvp in worldguard regions - made by zein! ;D");
                return true;
            }
            sender.sendMessage(ChatColor.RED + "Usage: /crystalguard info");
            return true;
        }

        if (!(sender instanceof Player)) {
            sender.sendMessage(ChatColor.RED + "This command can only be used by players!");
            return true;
        }

        Player player = (Player) sender;

        if (!player.isOp()) {
            player.sendMessage(ChatColor.RED + "You must be an operator to use this command!");
            return true;
        }

        if (args.length != 2 || !args[0].equalsIgnoreCase("region")) {
            player.sendMessage(ChatColor.RED + "Usage: /crystalsafe region <enabled|disabled>");
            return true;
        }

        String action = args[1].toLowerCase();
        if (!action.equals("enabled") && !action.equals("disabled")) {
            player.sendMessage(ChatColor.RED + "Usage: /crystalsafe region <enabled|disabled>");
            return true;
        }

        ProtectedRegion region = getHighestPriorityRegion(player);
        if (region == null) {
            player.sendMessage(ChatColor.RED + "You are not standing in any WorldGuard region!");
            return true;
        }

        String regionName = region.getId();
        
        if (action.equals("enabled")) {
            plugin.getRegionManager().enableRegion(regionName);
            player.sendMessage(ChatColor.GREEN + "End Crystals are now enabled in region: " + ChatColor.YELLOW + regionName);
        } else {
            plugin.getRegionManager().disableRegion(regionName);
            player.sendMessage(ChatColor.GREEN + "End Crystals are now disabled in region: " + ChatColor.YELLOW + regionName);
        }

        return true;
    }

    private ProtectedRegion getHighestPriorityRegion(Player player) {
        RegionManager regionManager = WorldGuard.getInstance()
                .getPlatform()
                .getRegionContainer()
                .get(BukkitAdapter.adapt(player.getWorld()));

        if (regionManager == null) {
            return null;
        }

        ApplicableRegionSet regions = regionManager.getApplicableRegions(
                BukkitAdapter.asBlockVector(player.getLocation())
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
