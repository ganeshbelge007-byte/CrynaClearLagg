package com.cryna.crynaclearlag;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Arrow;
import org.bukkit.entity.Entity;
import org.bukkit.entity.ExperienceOrb;
import org.bukkit.entity.Item;
import org.bukkit.entity.Trident;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;

import java.util.ArrayList;
import java.util.List;

public final class CrynaClearLag extends JavaPlugin {
    private final MiniMessage miniMessage = MiniMessage.miniMessage();
    private BukkitTask autoTask;
    private BukkitTask warningTask;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        startScheduler();
        getLogger().info("CrynaClearLag 2.0.0 enabled.");
    }

    @Override
    public void onDisable() {
        cancelTasks();
        getLogger().info("CrynaClearLag disabled.");
    }

    private void cancelTasks() {
        if (autoTask != null) autoTask.cancel();
        if (warningTask != null) warningTask.cancel();
        autoTask = null;
        warningTask = null;
    }

    private void startScheduler() {
        cancelTasks();
        if (!getConfig().getBoolean("settings.auto-clear", true)) return;

        long interval = Math.max(30L, getConfig().getLong("settings.interval-seconds", 300L));
        List<Integer> warnings = getConfig().getIntegerList("settings.warning-seconds");
        List<Integer> validWarnings = new ArrayList<>();
        for (int value : warnings) {
            if (value > 0 && value < interval && !validWarnings.contains(value)) validWarnings.add(value);
        }
        validWarnings.sort((a, b) -> Integer.compare(b, a));

        autoTask = Bukkit.getScheduler().runTaskTimer(this, () -> {
            for (int seconds : validWarnings) {
                Bukkit.getScheduler().runTaskLater(this, () -> broadcast(
                        getConfig().getString("messages.warning", "<yellow>Cleanup in <seconds> seconds.</yellow>")
                                .replace("<seconds>", String.valueOf(seconds))), (interval - seconds) * 20L);
            }
            warningTask = Bukkit.getScheduler().runTaskLater(this, this::performCleanup,
                    interval * 20L);
        }, interval * 20L, interval * 20L);
    }

    private void performCleanup() {
        int removed = 0;
        for (World world : Bukkit.getWorlds()) {
            for (Entity entity : world.getEntities()) {
                if (!isEligible(entity)) continue;
                entity.remove();
                removed++;
            }
        }

        if (removed == 0) {
            broadcast(getConfig().getString("messages.nothing", "<gray>No eligible entities found.</gray>"));
        } else {
            broadcast(getConfig().getString("messages.started",
                    "<green>Cleanup complete! Removed <count> entities.</green>")
                    .replace("<count>", String.valueOf(removed)));
        }
    }

    private boolean isEligible(Entity entity) {
        if (entity instanceof Item && getConfig().getBoolean("cleanup.dropped-items", true)) {
            return allowedByProtection(entity);
        }
        if (entity instanceof ExperienceOrb && getConfig().getBoolean("cleanup.experience-orbs", false)) {
            return allowedByProtection(entity);
        }
        if (entity instanceof Arrow && !(entity instanceof Trident)
                && getConfig().getBoolean("cleanup.arrows", false)) {
            return allowedByProtection(entity);
        }
        if (entity instanceof Trident && getConfig().getBoolean("cleanup.tridents", false)) {
            return allowedByProtection(entity);
        }
        return false;
    }

    private boolean allowedByProtection(Entity entity) {
        if (!getConfig().getBoolean("cleanup.remove-named-entities", false)
                && entity.customName() != null) return false;
        return getConfig().getBoolean("cleanup.remove-persistent-entities", false)
                || !entity.isPersistent();
    }

    private void broadcast(String message) {
        String prefix = getConfig().getString("messages.prefix", "");
        Component component = miniMessage.deserialize(prefix + message);
        Bukkit.getServer().sendMessage(component);
    }

    private void send(CommandSender sender, String message) {
        String prefix = getConfig().getString("messages.prefix", "");
        sender.sendMessage(miniMessage.deserialize(prefix + message));
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length > 0 && args[0].equalsIgnoreCase("help")) {
            for (String line : getConfig().getStringList("messages.help")) {
                send(sender, line);
            }
            return true;
        }

        if (args.length > 0 && args[0].equalsIgnoreCase("reload")) {
            if (!sender.hasPermission("crynaclearlag.reload")) {
                send(sender, getConfig().getString("messages.no-permission", "<red>No permission.</red>"));
                return true;
            }
            reloadConfig();
            startScheduler();
            send(sender, getConfig().getString("messages.reloaded", "<green>Reloaded.</green>"));
            return true;
        }

        if (!sender.hasPermission("crynaclearlag.use")) {
            send(sender, getConfig().getString("messages.no-permission", "<red>No permission.</red>"));
            return true;
        }
        performCleanup();
        return true;
    }
}
