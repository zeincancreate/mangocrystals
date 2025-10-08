package com.crystalsafe;

import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class CrystalSafeTabCompleter implements TabCompleter {
    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) {
            List<String> subs = new ArrayList<>();
            subs.add("info");
            subs.add("help");
            subs.add("list");
            subs.add("reload");
            subs.add("region");
            subs.add("blockdamage");
            subs.add("temp");
            subs.add("menu");
            subs.add("visualize");
            return subs;
        }
        return Collections.emptyList();
    }
}
