package dev.suny.api.util;

import org.bukkit.Bukkit;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitTask;

/**
 * Wrappers para o {@link org.bukkit.scheduler.BukkitScheduler}.
 * Centraliza o agendamento de tasks sync/async e reduz boilerplate.
 */
public final class TaskUtil {

    private TaskUtil() { }

    public static BukkitTask sync(Plugin plugin, Runnable run) {
        return Bukkit.getScheduler().runTask(plugin, run);
    }

    public static BukkitTask async(Plugin plugin, Runnable run) {
        return Bukkit.getScheduler().runTaskAsynchronously(plugin, run);
    }

    public static BukkitTask later(Plugin plugin, Runnable run, long delayTicks) {
        return Bukkit.getScheduler().runTaskLater(plugin, run, delayTicks);
    }

    public static BukkitTask laterAsync(Plugin plugin, Runnable run, long delayTicks) {
        return Bukkit.getScheduler().runTaskLaterAsynchronously(plugin, run, delayTicks);
    }

    public static BukkitTask repeat(Plugin plugin, Runnable run, long delayTicks, long periodTicks) {
        return Bukkit.getScheduler().runTaskTimer(plugin, run, delayTicks, periodTicks);
    }

    public static BukkitTask repeatAsync(Plugin plugin, Runnable run, long delayTicks, long periodTicks) {
        return Bukkit.getScheduler().runTaskTimerAsynchronously(plugin, run, delayTicks, periodTicks);
    }

    public static void cancel(BukkitTask task) {
        if (task == null) return;
        try { task.cancel(); } catch (Throwable ignored) { }
    }

    public static void cancelAll(Plugin plugin) {
        if (plugin == null) return;
        Bukkit.getScheduler().cancelTasks(plugin);
    }
}
