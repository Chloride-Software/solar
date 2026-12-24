package top.solar.anticheat.command;

import org.bukkit.plugin.Plugin;
import top.solar.api.command.Subcommand;
import top.solar.api.command.Subcommands;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

public final class SubcommandRegistry implements Subcommands {
    private static final Set<String> RESERVED = Set.of("help", "alerts", "mitigation", "profiler", "info", "checks",
            "version", "reload");

    private final Map<String, Entry> entries = new ConcurrentHashMap<>();

    @Override
    public void registerSubcommand(final Subcommand subcommand, final Plugin plugin) {
        final String label = this.key(subcommand.label());
        if (RESERVED.contains(label)) throw new IllegalArgumentException("Label is used by Solar: " + label);

        this.entries.compute(label, (key, existing) -> {
            if (existing != null && existing.plugin().isEnabled() && !existing.plugin().equals(plugin)) {
                throw new IllegalArgumentException("Label is used by " + existing.plugin().getName() + ": " + label);
            }

            return new Entry(subcommand, plugin);
        });
    }

    @Override
    public Map<String, Subcommand> subcommands(final Plugin plugin) {
        return this.entries.entrySet().stream()
                .filter(entry -> entry.getValue().plugin().equals(plugin))
                .collect(Collectors.toUnmodifiableMap(Map.Entry::getKey, entry -> entry.getValue().subcommand()));
    }

    public Subcommand find(final String label) {
        final Entry entry = this.entries.get(this.key(label));
        return entry == null || !entry.plugin().isEnabled() ? null : entry.subcommand();
    }

    public List<Subcommand> visible() {
        return this.entries.values().stream()
                .filter(entry -> entry.plugin().isEnabled() && !entry.subcommand().hidden())
                .map(Entry::subcommand)
                .collect(Collectors.toList());
    }

    private String key(final String label) {
        return label.toLowerCase(Locale.ROOT);
    }

    private record Entry(Subcommand subcommand, Plugin plugin) {
    }
}
