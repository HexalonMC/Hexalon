package me.gamingto12.hexalon.minecraft.listener;

import io.papermc.paper.event.player.AsyncChatEvent;
import me.gamingto12.api.minecraft.listener.HexalonListener;
import me.gamingto12.hexalon.Hexalon;
import me.gamingto12.hexalon.bridge.GameChatRelay;
import me.gamingto12.hexalon.bridge.GameEventRelay;
import me.gamingto12.api.minecraft.helpers.TextUtils;
import org.bukkit.GameRules;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

/** Bukkit-side entry point: turns server events into Discord messages via the relays. */
public final class MinecraftListener extends HexalonListener<Hexalon>
{
    private final GameChatRelay chat;
    private final GameEventRelay events;

    public MinecraftListener(Hexalon plugin, GameChatRelay chat, GameEventRelay events)
    {
        super(plugin);
        this.chat = chat;
        this.events = events;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onPlayerChat(AsyncChatEvent event)
    {
        chat.relay(event.getPlayer(), TextUtils.toPlainText(event.message()));
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event)
    {
        events.playerJoined(event.getPlayer());
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event)
    {
        events.playerQuit(event.getPlayer());
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onPlayerDeath(PlayerDeathEvent event)
    {
        if (!event.getEntity().getWorld().getGameRuleValue(GameRules.SHOW_DEATH_MESSAGES)
                || event.deathMessage() == null)
            return;

        events.playerDied(event.getEntity(),
                TextUtils.toPlainText(event.deathMessage()));
    }
}