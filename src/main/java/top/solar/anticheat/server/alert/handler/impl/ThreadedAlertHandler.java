package top.solar.anticheat.server.alert.handler.impl;

import java.util.Set;
import java.util.UUID;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

import net.md_5.bungee.api.chat.BaseComponent;
import net.md_5.bungee.api.chat.ClickEvent;
import net.md_5.bungee.api.chat.HoverEvent;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import top.solar.anticheat.SolarMain;
import top.solar.anticheat.server.alert.handler.AlertHandler;
import top.solar.anticheat.check.Part;
import top.solar.anticheat.check.api.enums.CheckState;
import top.solar.anticheat.player.PlayerData;
import top.solar.anticheat.server.message.Messages;
import top.solar.anticheat.util.string.ChatUtil;

public class ThreadedAlertHandler implements AlertHandler {
    private final Executor executor = Executors.newSingleThreadExecutor();

    @Override
    public void handle(final Set<UUID> viewers, final Part check, final int violations, final String information) {
        this.executor.execute(() -> {
            final PlayerData data = check.getData();

            final String message = ChatUtil.translate(Messages.ALERT
                    .replace("{player}", data.getPlayer().getName())
                    .replace("{check}", check.getName())
                    .replace("{type}", check.getType())
                    .replace("{dev}", check.getState() != CheckState.STABLE ? "&6*" : "")
                    .replace("{vl}", Integer.toString(violations)));

            final String hover = ChatUtil.translate(String.join("\n",
                    "&eCheck: &6" + check.getType(),
                    " ",
                    "&6" + information,
                    " ",
                    "&ePing: &6" + data.getConnectionTracker().getTransactionPing() + "ms"
                            + " &eMaxVl: &6" + check.getCheck().getMaxVl()
                            + " &eState: &6" + check.getState().getDisplayName()));

            final TextComponent alert = new TextComponent(TextComponent.fromLegacyText(message));
            final BaseComponent[] hoverText = TextComponent.fromLegacyText(hover);

            alert.setClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, SolarMain.get().getPlugin().getConfig().getString("click_command", "/tp {player}")
                    .replace("{player}", data.getPlayer().getName())));
            alert.setHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, hoverText));

            for (final UUID viewer : viewers) {
                final Player player = Bukkit.getPlayer(viewer);

                if (player != null) player.spigot().sendMessage(alert);
            }
        });
    }
}
