package com.virtude;

import org.bukkit.*;
import org.bukkit.entity.*;
import org.bukkit.event.*;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.*;

import java.util.UUID;

public class VirtudeListener implements Listener {

    // Fix #1 and #7: plugin injected via constructor — no static get() at field-init time
    private final VirtudePlugin plugin;

    public VirtudeListener(VirtudePlugin plugin) {
        this.plugin = plugin;
    }

    // ─────────────────────────────────────────────
    //  PASSIVE: Hit with Virtude in main hand
    // ─────────────────────────────────────────────
    @EventHandler(priority = EventPriority.HIGH)
    public void onHit(EntityDamageByEntityEvent e) {
        // Fix #7: event cancelled guard — don't proc on already-cancelled hits
        if (e.isCancelled()) return;
        if (!(e.getDamager() instanceof Player player)) return;

        ItemStack item = player.getInventory().getItemInMainHand();
        if (!VirtudeManager.isVirtude(plugin, item)) return;

        if (!(e.getEntity() instanceof LivingEntity target)) return;

        // ── 10% Haste III for 5 seconds ──
        double chance = plugin.getConfig().getDouble("virtude.passive-chance", 10.0) / 100.0;
        if (Math.random() < chance) {
            player.addPotionEffect(new PotionEffect(PotionEffectType.HASTE, 100, 2, false, true, true));
            player.sendActionBar(ChatColor.GOLD + "✦ Virtude blesses you with Haste!");
        }

        // ── Unquenchable fire: bypass fire resistance ──
        target.setFireTicks(80);

        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            // Fix #7: validate target is still alive and loaded
            if (target.isDead() || !target.isValid()) return;

            PotionEffect existing = target.getPotionEffect(PotionEffectType.FIRE_RESISTANCE);
            if (existing != null) target.removePotionEffect(PotionEffectType.FIRE_RESISTANCE);

            target.damage(2.0, player);

            if (existing != null) {
                Bukkit.getScheduler().runTask(plugin, () -> {
                    // Fix #7: re-check validity before re-applying
                    if (!target.isDead() && target.isValid()) {
                        target.addPotionEffect(existing);
                    }
                });
            }
        }, 10L);
    }

    // ─────────────────────────────────────────────
    //  ACTIVE: Sneak + Right-Click
    // ─────────────────────────────────────────────
    @EventHandler
    public void onUse(PlayerInteractEvent e) {
        Player player = e.getPlayer();

        if (!player.isSneaking()) return;
        Action action = e.getAction();
        if (action != Action.RIGHT_CLICK_AIR && action != Action.RIGHT_CLICK_BLOCK) return;

        // Fix #7: check main hand specifically, not offhand
        if (!VirtudeManager.isVirtude(plugin, player.getInventory().getItemInMainHand())) return;

        e.setCancelled(true);

        UUID id = player.getUniqueId();
        long now = System.currentTimeMillis();

        int cooldownSec = plugin.getConfig().getInt("virtude.cooldown", 60);
        long cooldownMs = cooldownSec * 1000L;

        if (plugin.getCooldowns().containsKey(id)) {
            long elapsed = now - plugin.getCooldowns().get(id);
            if (elapsed < cooldownMs) {
                long remaining = (cooldownMs - elapsed) / 1000;
                player.sendActionBar(ChatColor.RED + "⚡ Ability on cooldown! " + remaining + "s remaining.");
                return;
            }
        }

        plugin.getCooldowns().put(id, now);

        player.addPotionEffect(new PotionEffect(PotionEffectType.RESISTANCE, 400, 2, false, true, true));
        player.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS,   400, 1, false, true, true));

        player.sendActionBar(ChatColor.GOLD + "⚡ Resolute Stance! Resistance III for 20s.");
        player.getWorld().playSound(player.getLocation(), Sound.ITEM_TOTEM_USE, 0.6f, 1.2f);
    }
}
