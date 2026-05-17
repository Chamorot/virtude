package com.virtude;

import org.bukkit.ChatColor;
import org.bukkit.command.*;
import org.bukkit.entity.Player;

public class VirtudeInfoCommand implements CommandExecutor {

    private final VirtudePlugin plugin;
    public VirtudeInfoCommand(VirtudePlugin plugin) { this.plugin = plugin; }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        boolean exists = VirtudeManager.exists(plugin);

        sender.sendMessage(ChatColor.GOLD + "─────────────────────────────");
        sender.sendMessage(ChatColor.GOLD + "" + ChatColor.BOLD + "       ✦ VIRTUDE ✦");
        sender.sendMessage(ChatColor.GOLD + "─────────────────────────────");

        if (exists) {
            sender.sendMessage(ChatColor.GRAY + "Status: " + ChatColor.GREEN + ChatColor.BOLD + "EXISTS IN WORLD");
            sender.sendMessage(ChatColor.GRAY + "The blade has found its wielder.");
        } else {
            sender.sendMessage(ChatColor.GRAY + "Status: " + ChatColor.RED + ChatColor.BOLD + "NOT YET FORGED");
            sender.sendMessage(ChatColor.GRAY + "The sword awaits a worthy wielder.");
            if (sender.hasPermission("virtude.give")) {
                sender.sendMessage(" ");
                sender.sendMessage(ChatColor.YELLOW + "Run: /give_virtude <player> to forge it.");
            }
        }

        sender.sendMessage(ChatColor.GOLD + "─────────────────────────────");
        return true;
    }
}
