package com.virtude;

import org.bukkit.*;
import org.bukkit.command.*;
import org.bukkit.entity.Player;

public class GiveCommand implements CommandExecutor {

    private final VirtudePlugin plugin;
    public GiveCommand(VirtudePlugin plugin) { this.plugin = plugin; }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!sender.hasPermission("virtude.give")) {
            sender.sendMessage(color("messages.no-permission"));
            return true;
        }

        Player target;
        if (args.length >= 1) {
            target = Bukkit.getPlayer(args[0]);
            if (target == null) {
                sender.sendMessage(ChatColor.RED + "Player '" + args[0] + "' not found or offline.");
                return true;
            }
        } else if (sender instanceof Player p) {
            target = p;
        } else {
            sender.sendMessage(ChatColor.YELLOW + "Usage: /give_virtude <player>");
            return true;
        }

        if (VirtudeManager.exists(plugin)) {
            sender.sendMessage(color("messages.already-exists"));
            return true;
        }

        target.getInventory().addItem(VirtudeManager.create(plugin));
        plugin.getConfig().set("virtude-exists", true);
        plugin.saveConfig();

        sender.sendMessage(color("messages.given").replace("%player%", target.getName()));
        if (!sender.equals(target)) {
            target.sendMessage(ChatColor.GOLD + "You have received " + ChatColor.BOLD + "Virtude" + ChatColor.RESET + ChatColor.GOLD + ".");
        }
        return true;
    }

    private String color(String path) {
        String val = plugin.getConfig().getString(path, "&cMissing message: " + path);
        return ChatColor.translateAlternateColorCodes('&', val);
    }
}
