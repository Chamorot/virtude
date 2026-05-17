package com.virtude;

import org.bukkit.ChatColor;
import org.bukkit.command.*;

public class DelCommand implements CommandExecutor {

    private final VirtudePlugin plugin;
    public DelCommand(VirtudePlugin plugin) { this.plugin = plugin; }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!sender.hasPermission("virtude.delete")) {
            sender.sendMessage(ChatColor.RED + "You do not have permission to delete Virtude.");
            return true;
        }

        if (!VirtudeManager.exists(plugin)) {
            sender.sendMessage(ChatColor.GOLD + "[Virtude] " + ChatColor.RED + "No Virtude currently exists in the world.");
            return true;
        }

        boolean removed = VirtudeManager.removeAll(plugin);

        if (removed) {
            sender.sendMessage(ChatColor.GOLD + "[Virtude] " + ChatColor.GREEN + "Virtude has been permanently removed from the world.");
        } else {
            sender.sendMessage(ChatColor.GOLD + "[Virtude] " + ChatColor.YELLOW
                + "Virtude flag cleared. The sword may be in an offline player's inventory "
                + "or an unloaded chunk — it cannot be used until it is found.");
        }
        return true;
    }
}
