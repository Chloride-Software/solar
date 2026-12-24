package top.solar.anticheat.server.logging;

import lombok.RequiredArgsConstructor;
import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.StandardOpenOption;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.TimeUnit;
import java.util.logging.Level;

import top.solar.anticheat.SolarMain;
import top.solar.anticheat.server.config.Settings;

@RequiredArgsConstructor
public final class FileLogger {
    private final JavaPlugin plugin;
    private final Queue<String> lines = new ConcurrentLinkedQueue<>();

    public void start() {
        if (!SolarMain.get(Settings.class).isFileLoggingEnabled()) return;

        final long interval = 20L * Math.max(1, SolarMain.get(Settings.class).getSubmissionInterval());

        Bukkit.getScheduler().runTaskTimerAsynchronously(this.plugin, () -> {
            this.flush();
            this.expire();
        }, interval, interval);
    }

    public void log(final String line) {
        if (SolarMain.get(Settings.class).isFileLoggingEnabled()) this.lines.add("[" + LocalTime.now() + "] " + line);
    }

    public synchronized void flush() {
        final List<String> batch = new ArrayList<>();

        while (!this.lines.isEmpty()) {
            batch.add(this.lines.poll());
        }

        if (batch.isEmpty()) return;

        final File folder = this.folder();

        try {
            Files.createDirectories(folder.toPath());
            Files.write(new File(folder, LocalDate.now() + ".log").toPath(), batch, StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (final IOException exception) {
            this.plugin.getLogger().log(Level.WARNING, "Failed to write logs", exception);
        }
    }

    private void expire() {
        final File[] files = this.folder().listFiles((directory, name) -> name.endsWith(".log"));

        if (files == null) return;

        final long age = TimeUnit.DAYS.toMillis(SolarMain.get(Settings.class).getLogExpiration());

        for (final File file : files) {
            if (System.currentTimeMillis() - file.lastModified() > age && !file.delete()) {
                this.plugin.getLogger().warning("Failed to delete " + file.getName());
            }
        }
    }

    private File folder() {
        return new File(this.plugin.getDataFolder(), "logs");
    }
}
