package com.virtude;

import org.bukkit.command.CommandExecutor;
import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class VirtudePlugin extends JavaPlugin {

    private static VirtudePlugin instance;
    private final Map<UUID, Long> cooldowns = new HashMap<>();

    // Safe accessor — throws immediately with a clear message if called too early
    public static VirtudePlugin get() {
        if (instance == null) throw new IllegalStateException(
            "VirtudePlugin.get() called before onEnable() — use constructor injection instead.");
        return instance;
    }

    public Map<UUID, Long> getCooldowns() { return cooldowns; }

    @Override
    public void onEnable() {
        instance = this;        // set FIRST before anything else
        saveDefaultConfig();
        loadCooldowns();

        // ── Startup scan: if flag says exists but no sword found anywhere, reset flag ──
        if (getConfig().getBoolean("virtude-exists", false)) {
            if (!VirtudeManager.physicalScan(this)) {
                getLogger().warning("virtude-exists flag was true but no sword found on startup. Resetting.");
                getConfig().set("virtude-exists", false);
                saveConfig();
            }
        }

        // All constructors receive 'this' — no static get() at field-init time
        getServer().getPluginManager().registerEvents(new VirtudeListener(this), this);

        registerCommand("give_virtude", new GiveCommand(this));
        registerCommand("del_virtude",  new DelCommand(this));
        registerCommand("virtude",      new VirtudeInfoCommand(this));

        getLogger().info("Virtude awakened. The sword awaits its wielder.");
    }

    @Override
    public void onDisable() {
        saveCooldowns();
        instance = null;        // prevent stale reference after reload
        getLogger().info("Virtude has gone dormant.");
    }

    private void registerCommand(String name, CommandExecutor executor) {
        PluginCommand cmd = getCommand(name);
        if (cmd != null) {
            cmd.setExecutor(executor);
        } else {
            getLogger().severe("Command '" + name + "' missing from plugin.yml — will not function!");
        }
    }

    private void loadCooldowns() {
        if (!getConfig().contains("cooldowns")) return;
        var section = getConfig().getConfigurationSection("cooldowns");
        if (section == null) return;
        for (String key : section.getKeys(false)) {
            try {
                cooldowns.put(UUID.fromString(key), getConfig().getLong("cooldowns." + key));
            } catch (IllegalArgumentException ex) {
                getLogger().warning("Skipping invalid UUID in cooldowns config: " + key);
            }
        }
    }

    private void saveCooldowns() {
        // Clear old entries first so removed players don't accumulate forever
        getConfig().set("cooldowns", null);
        for (Map.Entry<UUID, Long> entry : cooldowns.entrySet()) {
            getConfig().set("cooldowns." + entry.getKey(), entry.getValue());
        }
        saveConfig();
    }
}
