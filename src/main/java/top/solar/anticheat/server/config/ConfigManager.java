package top.solar.anticheat.server.config;

import com.google.common.collect.Maps;
import lombok.Getter;
import lombok.SneakyThrows;
import top.solar.anticheat.SolarMain;
import top.solar.anticheat.check.api.CheckManager;
import top.solar.anticheat.check.api.annotations.PartInfo;
import top.solar.anticheat.check.Category;
import top.solar.anticheat.check.Part;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.util.Collections;
import java.util.List;
import java.util.Map;

@Getter
public final class ConfigManager {
    private final Map<String, Boolean> enabledMap = Maps.newHashMap();
    private final Map<String, Boolean> punishMap = Maps.newHashMap();
    private final Map<String, Integer> maxViolationsMap = Maps.newHashMap();

    private final Map<String, List<String>> commandsMap = Maps.newHashMap();

    @SneakyThrows
    public void generate() {
        final JavaPlugin plugin = SolarMain.get().getPlugin();
        final File file = new File(plugin.getDataFolder(), "checks.yml");
        final FileConfiguration config = YamlConfiguration.loadConfiguration(file);

        plugin.saveDefaultConfig();

        for (final Category category : Category.values()) {
            final String header = "checks." + category.getDisplayName();

            this.setDefault(config, header + ".enabled", true);
            this.setDefault(config, header + ".punish", false);
            this.setDefault(config, header + ".max-vl", 20);
            this.setDefault(config, header + ".commands", Collections.emptyList());
        }

        for (final Class<? extends Part> part : SolarMain.get(CheckManager.class).getParts()) {
            final PartInfo info = part.getAnnotation(PartInfo.class);

            this.setDefault(config, "checks." + info.category().getDisplayName() + ".parts." + info.name(), true);
        }

        config.save(file);
    }

    public void load() {
        final JavaPlugin plugin = SolarMain.get().getPlugin();
        final FileConfiguration config = YamlConfiguration.loadConfiguration(new File(plugin.getDataFolder(), "checks.yml"));

        for (final Category category : Category.values()) {
            final String name = category.getDisplayName();
            final String header = "checks." + name;

            this.enabledMap.put(name, config.getBoolean(header + ".enabled"));
            this.punishMap.put(name, config.getBoolean(header + ".punish"));
            this.maxViolationsMap.put(name, config.getInt(header + ".max-vl"));
            this.commandsMap.put(name, config.getStringList(header + ".commands"));
        }

        for (final Class<? extends Part> part : SolarMain.get(CheckManager.class).getParts()) {
            final PartInfo info = part.getAnnotation(PartInfo.class);
            final String name = info.category().getDisplayName() + "." + info.name();

            this.enabledMap.put(name, config.getBoolean("checks." + info.category().getDisplayName() + ".parts." + info.name()));
        }
    }

    private void setDefault(final FileConfiguration config, final String path, final Object value) {
        if (!config.contains(path)) config.set(path, value);
    }
}
