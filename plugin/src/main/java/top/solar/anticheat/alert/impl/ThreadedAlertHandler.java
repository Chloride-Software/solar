package top.solar.anticheat.alert.impl;

import net.md_5.bungee.api.chat.ClickEvent;
import net.md_5.bungee.api.chat.HoverEvent;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import top.solar.anticheat.alert.AlertHandler;
import top.solar.anticheat.util.string.ChatUtil;

import java.util.Set;
import java.util.UUID;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

public class ThreadedAlertHandler implements AlertHandler {
    private final Executor executor = Executors.newSingleThreadExecutor();

    @Override
    public void handle(final Set<UUID> viewers, final String message, final String hover, final String command) {
        if (viewers.isEmpty()) return;

        this.executor.execute(() -> {
            final TextComponent alert = new TextComponent(TextComponent.fromLegacyText(ChatUtil.translate(message)));
            alert.setHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, TextComponent.fromLegacyText(ChatUtil.translate(hover))));
            if (command != null) alert.setClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, command));

            for (final UUID viewer : viewers) {
                final Player player = Bukkit.getPlayer(viewer);
                if (player != null) player.spigot().sendMessage(alert);
            }
        });
    }
}
