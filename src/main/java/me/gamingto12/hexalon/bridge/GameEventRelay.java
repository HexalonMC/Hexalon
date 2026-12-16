package me.gamingto12.hexalon.bridge;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

import me.gamingto12.api.HexalonApi;
import me.gamingto12.api.event.DiscordReadyEvent;
import me.gamingto12.api.event.GameEventMessagePreProcessEvent;
import me.gamingto12.api.event.GameEventType;
import me.gamingto12.api.event.Subscribe;
import me.gamingto12.hexalon.config.HexalonConfig;
import me.gamingto12.hexalon.config.Settings;
import me.gamingto12.hexalon.util.DiscordText;
import me.gamingto12.hexalon.util.Placeholders;
import me.gamingto12.hexalon.util.PlayerNames;
import org.bukkit.entity.Player;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;

/** Announces joins, quits, deaths and server start/stop on Discord using the configured formats. */
public final class GameEventRelay
{
    private static final Duration STOP_MESSAGE_TIMEOUT = Duration.ofSeconds(5);

    private final Logger logger;
    private final Supplier<Settings> settings;
    private final HexalonApi api;

    public GameEventRelay(Logger logger, HexalonConfig config, HexalonApi api)
    {
        this(logger, config::settings, api);
    }

    GameEventRelay(Logger logger, Supplier<Settings> settings, HexalonApi api)
    {
        this.logger = logger;
        this.settings = settings;
        this.api = api;
    }

    @Subscribe
    @SuppressWarnings("unused")
    public void onDiscordReady(DiscordReadyEvent event)
    {
        final String channel = settings.get().gameEvents().channel();
        if (api.channels().id(channel).isEmpty())
        {
            logger.warn("Discord connected, but game-events.channel '{}' is not set under discord.channels "
                    + "(expected '{}-id').", channel, channel);
            return;
        }
        announce(GameEventType.SERVER_START, null, Map.of());
    }

    public void playerJoined(Player player)
    {
        GameEventType type = player.hasPlayedBefore() ? GameEventType.JOIN : GameEventType.FIRST_JOIN;
        announce(type, player, Map.of());
    }

    public void playerQuit(Player player)
    {
        announce(GameEventType.QUIT, player, Map.of());
    }

    public void playerDied(Player player, String deathMessage)
    {
        announce(GameEventType.DEATH, player, Map.of("message", escape(deathMessage)));
    }

    /** Sends the stop message and waits briefly so it is delivered before the bot disconnects. */
    public void serverStopping()
    {
        if (!api.isConnected())
            return;
        final GameEventMessagePreProcessEvent event = prepareEvent(GameEventType.SERVER_STOP, null, Map.of());
        if (event == null || event.isCancelled() || event.getMessage().isBlank())
            return;
        try
        {
            api.channels().send(event.getChannel(), event.getMessage()).block(STOP_MESSAGE_TIMEOUT);
        }
        catch (RuntimeException error)
        {
            logger.warn("Could not send the server-stopped message to Discord", error);
        }
    }

    private void announce(GameEventType type, @Nullable Player player, Map<String, String> extra)
    {
        final GameEventMessagePreProcessEvent event = prepareEvent(type, player, extra);
        if (event == null || event.isCancelled() || event.getMessage().isBlank())
            return;

        api.channels().send(event.getChannel(), event.getMessage()).subscribe(null,
                error -> logger.warn("Could not send a {} message to Discord", type, error));
    }

    private @Nullable GameEventMessagePreProcessEvent prepareEvent(GameEventType type, @Nullable Player player,
                                                                    Map<String, String> extra)
    {
        final String message = prepare(type, player, extra);
        if (message == null)
            return null;

        return api.events().call(new GameEventMessagePreProcessEvent(
                type, player, settings.get().gameEvents().channel(), message));
    }

    /** @return the formatted message, or {@code null} if this event type is disabled. */
    private @Nullable String prepare(GameEventType type, @Nullable Player player, Map<String, String> extra)
    {
        final Settings currentSettings = settings.get();
        final Settings.GameEvent event = currentSettings.gameEvents().get(type);
        if (!event.enabled() || event.format().isBlank())
            return null;

        final Map<String, String> values = new HashMap<>(extra);
        if (player != null)
        {
            final PlayerNames names = PlayerNames.of(player);
            values.put("player", escape(names.preferred(currentSettings.chat().useDisplayName())));
            values.put("username", escape(names.username()));
            values.put("displayname", escape(names.displayName()));
        }
        return Placeholders.apply(event.format(), values);
    }

    private String escape(String text)
    {
        return settings.get().chat().escapeMarkdown() ? DiscordText.escapeMarkdown(text) : text;
    }
}
