
package com.crystalsafe;

import com.sk89q.worldedit.bukkit.BukkitAdapter;
import com.sk89q.worldguard.WorldGuard;
import com.sk89q.worldguard.protection.ApplicableRegionSet;
import com.sk89q.worldguard.protection.managers.RegionManager;
import com.sk89q.worldguard.protection.regions.ProtectedRegion;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.Set;

/**
 * Handles /crystalsafe command for region management.
 */
public class CrystalSafeCommand implements CommandExecutor {

    private final CrystalSafePlugin plugin;

    public CrystalSafeCommand(CrystalSafePlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            sendHelpMessage(sender);
            return true;
        }

        String sub = args[0].toLowerCase();

        switch (sub) {
            case "info":
                sender.sendMessage(Component.text("-- CrystalSafe V2 --", NamedTextColor.GOLD));
                sender.sendMessage(Component.text("Made by Z31N - Discord: Zein_1", NamedTextColor.AQUA));
                return true;
            case "help":
                sendHelpMessage(sender);
                return true;
        }

        // Admin-only commands
        if (!sender.hasPermission("crystalsafe.admin")) {
            sender.sendMessage(Component.text("You don't have permission to use this command.", NamedTextColor.RED));
            return true;
        }

        switch (sub) {
            case "visualize":
                if (args.length >= 2 && args[1].equalsIgnoreCase("stop")) {
                    plugin.getVisualizer().stop();
                    sender.sendMessage(plugin.toComponent("&aVisualizer stopped."));
                    return true;
                }
                int seconds = 10;
                if (args.length >= 2) {
                    try {
                        seconds = Integer.parseInt(args[1]);
                    } catch (NumberFormatException ignored) {
                        sender.sendMessage(plugin.toComponent("&cInvalid duration, using default 10s."));
                    }
                }
                plugin.getVisualizer().stop();
                plugin.getVisualizer().showAllEnabledRegions(seconds);
                sender.sendMessage(plugin.toComponent("&aVisualizer started for " + seconds + "s (approximate)."));
                return true;
            case "menu":
                if (!(sender instanceof Player)) {
                    sender.sendMessage(Component.text("Only players can open the menu.", NamedTextColor.RED));
                    return true;
                }
                RegionMenu menu = new RegionMenu(plugin);
                menu.open((Player) sender, 0);
                return true;
            case "blockdamage":
                if (args.length != 3) {
                    sender.sendMessage(Component.text("Usage: /crystalsafe blockdamage <region> <true|false>", NamedTextColor.RED));
                    return true;
                }
                String region = args[1];
                boolean allow = Boolean.parseBoolean(args[2]);
                plugin.getRegionManager().setBlockDamage(region, allow);
                notifyAdmins(Component.text("Block damage for region " + region + " set to " + allow, NamedTextColor.YELLOW));
                sender.sendMessage(Component.text("Updated blockdamage for region.", NamedTextColor.GREEN));
                return true;
            case "temp":
                if (args.length != 3) {
                    sender.sendMessage(Component.text("Usage: /crystalsafe temp <region> <duration>", NamedTextColor.RED));
                    return true;
                }
                try {
                    String rname = args[1];
                    long dur = parseDurationToSeconds(args[2]);
                    long expiry = System.currentTimeMillis() + (dur * 1000L);
                    plugin.getRegionManager().setTempAccess(rname, expiry);
                    plugin.notifyAdmins(Component.text("Temporary access for region " + rname + " until " + java.time.Instant.ofEpochMilli(expiry).toString(), NamedTextColor.YELLOW));
                    sender.sendMessage(Component.text("Temporary access granted.", NamedTextColor.GREEN));
                } catch (IllegalArgumentException ex) {
                    sender.sendMessage(Component.text("Invalid duration. Use formats like 30s, 5m, 1h30m, or plain seconds.", NamedTextColor.RED));
                }
                return true;
            case "reload":
                plugin.reload();
                sender.sendMessage(Component.text("CrystalSafe configuration reloaded.", NamedTextColor.GREEN));
                return true;
            case "list":
                listEnabledRegions(sender);
                return true;
            case "region":
                handleRegionCommand(sender, args);
                return true;
            default:
                sendHelpMessage(sender);
                return true;
        }
    }

    private void handleRegionCommand(CommandSender sender, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage(Component.text("This command can only be used by players!", NamedTextColor.RED));
            return;
        }
        Player player = (Player) sender;

        if (args.length != 2) {
            player.sendMessage(Component.text("Usage: /crystalsafe region <enabled|disabled>", NamedTextColor.RED));
            return;
        }

        String action = args[1].toLowerCase();
        if (!action.equals("enabled") && !action.equals("disabled")) {
            player.sendMessage(Component.text("Usage: /crystalsafe region <enabled|disabled>", NamedTextColor.RED));
            return;
        }

        ProtectedRegion region = getHighestPriorityRegion(player);
        if (region == null) {
            player.sendMessage(Component.text("You are not standing in any WorldGuard region!", NamedTextColor.RED));
            return;
        }

        String regionName = region.getId();

        if (action.equals("enabled")) {
            plugin.getRegionManager().enableRegion(regionName);
            player.sendMessage(Component.text("End Crystals are now enabled in region: ", NamedTextColor.GREEN)
                    .append(Component.text(regionName, NamedTextColor.YELLOW)));
        } else {
            plugin.getRegionManager().disableRegion(regionName);
            player.sendMessage(Component.text("End Crystals are now disabled in region: ", NamedTextColor.GREEN)
                    .append(Component.text(regionName, NamedTextColor.YELLOW)));
        }
    }

    private void listEnabledRegions(CommandSender sender) {
        Set<String> enabledRegions = plugin.getRegionManager().getEnabledRegions();
        if (enabledRegions.isEmpty()) {
            sender.sendMessage(Component.text("There are no regions with End Crystals enabled.", NamedTextColor.YELLOW));
            return;
        }

        sender.sendMessage(Component.text("Enabled regions:", NamedTextColor.GOLD));
        for (String regionName : enabledRegions) {
            sender.sendMessage(Component.text("- " + regionName, NamedTextColor.AQUA));
        }
    }

    private void notifyAdmins(net.kyori.adventure.text.Component message) {
        plugin.notifyAdmins(message);
    }

    /**
     * Parses durations like "30s", "5m", "1h30m", or plain seconds into seconds.
     */
    private long parseDurationToSeconds(String input) {
        input = input.trim().toLowerCase();
        if (input.matches("^\\d+$")) return Long.parseLong(input);
        long total = 0;
        java.util.regex.Matcher m = java.util.regex.Pattern.compile("(\\d+)([smh])").matcher(input);
        while (m.find()) {
            long v = Long.parseLong(m.group(1));
            String unit = m.group(2);
            switch (unit) {
                case "s": total += v; break;
                case "m": total += v * 60; break;
                case "h": total += v * 3600; break;
            }
        }
        if (total == 0) throw new IllegalArgumentException("Invalid duration");
        return total;
    }

    private void sendHelpMessage(CommandSender sender) {
        sender.sendMessage(Component.text("--- CrystalSafe Help ---", NamedTextColor.GOLD));
        sender.sendMessage(Component.text("/crystalsafe info", NamedTextColor.AQUA).append(Component.text(" - Show plugin info")));
        sender.sendMessage(Component.text("/crystalsafe help", NamedTextColor.AQUA).append(Component.text(" - Show this help message")));
        sender.sendMessage(Component.text("/crystalsafe list", NamedTextColor.AQUA).append(Component.text(" - List enabled regions")));
        sender.sendMessage(Component.text("/crystalsafe reload", NamedTextColor.AQUA).append(Component.text(" - Reload the config")));
        sender.sendMessage(Component.text("/crystalsafe region <enabled|disabled>", NamedTextColor.AQUA).append(Component.text(" - Toggle crystals in your current region")));
    }

    /**
     * Returns the highest priority WorldGuard region at the player's location.
     */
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

