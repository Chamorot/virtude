package com.virtude;

import org.bukkit.*;
import org.bukkit.block.BlockState;
import org.bukkit.block.Container;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.*;
import org.bukkit.inventory.*;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.*;

import java.util.Arrays;

public class VirtudeManager {

    // KEY is built lazily using the plugin instance, not at static field-init time.
    // This is called only after VirtudePlugin.onEnable() has run.
    private static NamespacedKey key(VirtudePlugin plugin) {
        return new NamespacedKey(plugin, "virtude");
    }

    // ─────────────────────────────────────────────
    //  Item creation
    // ─────────────────────────────────────────────
    public static ItemStack create(VirtudePlugin plugin) {
        ItemStack item = new ItemStack(Material.NETHERITE_SWORD);
        ItemMeta meta = item.getItemMeta();

        // Fix #6: null check on ItemMeta
        if (meta == null) {
            plugin.getLogger().severe("getItemMeta() returned null when creating Virtude — this should never happen.");
            return item;
        }

        meta.setDisplayName("§6§lVirtude");

        meta.setLore(Arrays.asList(
            "§7 ",
            "§7Forged in an age long forgotten, Virtude carries",
            "§7a will of its own. It chooses not the strongest,",
            "§7but those with unshakable resolve, binding itself",
            "§7to those who endure rather than those who seek",
            "§7easy power.",
            "§7 ",
            "§e✦ Passive: §710% chance to grant §eHaste III §7(5s)",
            "§7  and inflict §cunquenchable fire §7on hit.",
            "§7 ",
            "§6⚡ Ability §7[Sneak + Right-Click]§6: Resolute Stance",
            "§7  Gain §fResistance III §7& §8Slowness II §7for 20s.",
            "§8  Cooldown: 60 seconds",
            "§7 ",
            "§c[ Unique — Only one may exist ]"
        ));

        meta.addEnchant(Enchantment.SHARPNESS, 5, true);
        meta.addEnchant(Enchantment.LOOTING, 3, true);
        meta.addEnchant(Enchantment.SWEEPING_EDGE, 3, true);
        meta.addItemFlags(ItemFlag.HIDE_ENCHANTS, ItemFlag.HIDE_ATTRIBUTES);
        meta.setCustomModelData(700001);

        meta.getPersistentDataContainer().set(key(plugin), PersistentDataType.BYTE, (byte) 1);
        item.setItemMeta(meta);
        return item;
    }

    // ─────────────────────────────────────────────
    //  Identity check
    // ─────────────────────────────────────────────
    public static boolean isVirtude(VirtudePlugin plugin, ItemStack item) {
        if (item == null || item.getType() == Material.AIR || !item.hasItemMeta()) return false;
        ItemMeta meta = item.getItemMeta();
        if (meta == null) return false;     // Fix #6: guard null meta
        return meta.getPersistentDataContainer().has(key(plugin), PersistentDataType.BYTE);
    }

    // ─────────────────────────────────────────────
    //  Full existence scan: players + dropped items + containers + ender chests + config flag
    // ─────────────────────────────────────────────
    public static boolean exists(VirtudePlugin plugin) {
        if (physicalScan(plugin)) return true;
        // Config flag is the fallback for offline players / unloaded chunks
        return plugin.getConfig().getBoolean("virtude-exists", false);
    }

    /**
     * Scans only the physically loaded world — no config flag.
     * Used at startup to validate/resync the persisted flag.
     */
    public static boolean physicalScan(VirtudePlugin plugin) {
        // 1. Online player inventories (main, offhand, armour, extra slots)
        for (Player p : Bukkit.getOnlinePlayers()) {
            for (ItemStack item : p.getInventory().getContents()) {
                if (isVirtude(plugin, item)) return true;
            }
            // Fix #4: ender chest
            for (ItemStack item : p.getEnderChest().getContents()) {
                if (isVirtude(plugin, item)) return true;
            }
        }

        for (World world : Bukkit.getWorlds()) {
            // 2. Dropped item entities
            for (Item entity : world.getEntitiesByClass(Item.class)) {
                if (isVirtude(plugin, entity.getItemStack())) return true;
            }

            // 3. All loaded containers (chests, barrels, shulkers, hoppers, dispensers, etc.)
            for (Chunk chunk : world.getLoadedChunks()) {
                for (BlockState state : chunk.getTileEntities()) {
                    if (state instanceof Container container) {
                        for (ItemStack item : container.getInventory().getContents()) {
                            if (isVirtude(plugin, item)) return true;
                        }
                    }
                }
            }
        }

        return false;
    }

    // ─────────────────────────────────────────────
    //  Remove every instance from all reachable locations
    // ─────────────────────────────────────────────
    public static boolean removeAll(VirtudePlugin plugin) {
        boolean found = false;

        for (Player p : Bukkit.getOnlinePlayers()) {
            // Main inventory
            ItemStack[] contents = p.getInventory().getContents();
            for (int i = 0; i < contents.length; i++) {
                if (isVirtude(plugin, contents[i])) { contents[i] = null; found = true; }
            }
            p.getInventory().setContents(contents);

            // Fix #4: ender chest
            ItemStack[] ender = p.getEnderChest().getContents();
            for (int i = 0; i < ender.length; i++) {
                if (isVirtude(plugin, ender[i])) { ender[i] = null; found = true; }
            }
            p.getEnderChest().setContents(ender);
        }

        for (World world : Bukkit.getWorlds()) {
            for (Item entity : world.getEntitiesByClass(Item.class)) {
                if (isVirtude(plugin, entity.getItemStack())) { entity.remove(); found = true; }
            }

            for (Chunk chunk : world.getLoadedChunks()) {
                for (BlockState state : chunk.getTileEntities()) {
                    if (state instanceof Container container) {
                        ItemStack[] inv = container.getInventory().getContents();
                        for (int i = 0; i < inv.length; i++) {
                            if (isVirtude(plugin, inv[i])) { inv[i] = null; found = true; }
                        }
                        container.getInventory().setContents(inv);
                    }
                }
            }
        }

        plugin.getConfig().set("virtude-exists", false);
        plugin.saveConfig();
        return found;
    }
}
