package me.gamingto12.hexalon.bridge;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Supplier;

import discord4j.common.util.Snowflake;
import discord4j.core.GatewayDiscordClient;
import discord4j.core.object.entity.Message;
import discord4j.core.object.entity.channel.MessageChannel;
import me.gamingto12.api.HexalonApi;
import me.gamingto12.api.command.CommandRegistry;
import me.gamingto12.api.discord.DiscordChannels;
import me.gamingto12.api.event.CancellableEvent;
import me.gamingto12.api.event.DiscordReadyEvent;
import me.gamingto12.api.event.EventBus;
import me.gamingto12.api.event.GameEventMessagePreProcessEvent;
import me.gamingto12.api.event.GameEventType;
import me.gamingto12.api.event.HexalonEvent;
import me.gamingto12.api.link.AccountLinks;
import me.gamingto12.api.webhook.WebhookService;
import me.gamingto12.hexalon.config.Settings;
import org.junit.jupiter.api.Test;
import org.slf4j.LoggerFactory;
import reactor.core.publisher.Mono;

class GameEventRelayTest
{
    @Test
    void startAnnouncementUsesGameEventChannelRatherThanChatChannel()
    {
        final TestApi api = new TestApi(Set.of("announcements"), ignored -> {});
        final GameEventRelay relay = new GameEventRelay(
                LoggerFactory.getLogger(GameEventRelayTest.class),
                settings("chat", "announcements"),
                api);

        relay.onDiscordReady(new DiscordReadyEvent(null));

        assertEquals(List.of(new SentMessage("announcements", "server started")), api.channels.sent);
    }

    @Test
    void stopAnnouncementCanBeModifiedByPreprocessListeners()
    {
        final TestApi api = new TestApi(Set.of("events", "moderation"), event ->
        {
            if (event instanceof GameEventMessagePreProcessEvent preprocess)
            {
                assertEquals(GameEventType.SERVER_STOP, preprocess.getType());
                preprocess.setChannel("moderation");
                preprocess.setMessage("custom shutdown message");
            }
        });
        final GameEventRelay relay = new GameEventRelay(
                LoggerFactory.getLogger(GameEventRelayTest.class),
                settings("chat", "events"),
                api);

        relay.serverStopping();

        assertEquals(List.of(new SentMessage("moderation", "custom shutdown message")), api.channels.sent);
    }

    @Test
    void stopAnnouncementCanBeCancelled()
    {
        final TestApi api = new TestApi(Set.of("events"), event ->
        {
            if (event instanceof CancellableEvent cancellable)
                cancellable.setCancelled(true);
        });
        final GameEventRelay relay = new GameEventRelay(
                LoggerFactory.getLogger(GameEventRelayTest.class),
                settings("chat", "events"),
                api);

        relay.serverStopping();

        assertTrue(api.channels.sent.isEmpty());
    }

    @Test
    void stopAnnouncementUsesItsConfiguredEventChannel()
    {
        TestApi api = new TestApi(Set.of("events", "shutdown"), ignored -> {});
        GameEventRelay relay = new GameEventRelay(
                LoggerFactory.getLogger(GameEventRelayTest.class),
                settings("chat", "events", "shutdown"),
                api);

        relay.serverStopping();

        assertEquals(List.of(new SentMessage("shutdown", "server stopped")), api.channels.sent);
    }

    private static Supplier<Settings> settings(String chatChannel, String gameEventChannel)
    {
        return settings(chatChannel, gameEventChannel, gameEventChannel);
    }

    private static Supplier<Settings> settings(String chatChannel, String gameEventChannel, String stopChannel)
    {
        return () -> new Settings(
                new Settings.Discord("", "", "", "", Map.of(), List.of(), "", List.of(),
                        new Settings.Console(false, List.of()),
                        new Settings.ChatFilters(List.of(), List.of()),
                        new Settings.ReplyContext(true, "<dark_gray>↪ <author>: <message>")),
                new Settings.Chat(chatChannel, List.of(), false, false, "{message}",
                        new Settings.Webhook(false, "", "", "{name}", "")),
                new Settings.GameEvents(gameEventChannel, Map.of(
                        GameEventType.SERVER_START, new Settings.GameEvent(true, "server started", gameEventChannel),
                        GameEventType.SERVER_STOP, new Settings.GameEvent(true, "server stopped", stopChannel))),
                new Settings.Server("", false),
                new Settings.Updater(false, "", Settings.UpdateChannel.STABLE));
    }

    private record SentMessage(String channel, String message)
    {
    }

    private static final class TestApi implements HexalonApi
    {
        private final TestChannels channels;
        private final EventBus events;

        private TestApi(Set<String> configuredChannels, Consumer<HexalonEvent> eventHandler)
        {
            channels = new TestChannels(configuredChannels);
            events = new EventBus()
            {
                @Override
                public void subscribe(org.bukkit.plugin.Plugin owner, Object listener)
                {
                }

                @Override
                public void unsubscribe(Object listener)
                {
                }

                @Override
                public void unsubscribeAll(org.bukkit.plugin.Plugin owner)
                {
                }

                @Override
                public <T extends HexalonEvent> T call(T event)
                {
                    eventHandler.accept(event);
                    return event;
                }
            };
        }

        @Override
        public String version()
        {
            return "test";
        }

        @Override
        public boolean isConnected()
        {
            return true;
        }

        @Override
        public Optional<GatewayDiscordClient> client()
        {
            return Optional.empty();
        }

        @Override
        public EventBus events()
        {
            return events;
        }

        @Override
        public CommandRegistry commands()
        {
            return null;
        }

        @Override
        public DiscordChannels channels()
        {
            return channels;
        }

        @Override
        public WebhookService webhooks()
        {
            return null;
        }

        @Override
        public AccountLinks links()
        {
            return null;
        }
    }

    private static final class TestChannels implements DiscordChannels
    {
        private final Set<String> names;
        private final List<SentMessage> sent = new ArrayList<>();

        private TestChannels(Set<String> names)
        {
            this.names = names;
        }

        @Override
        public Set<String> names()
        {
            return names;
        }

        @Override
        public Optional<Snowflake> id(String name)
        {
            return names.contains(name) ? Optional.of(Snowflake.of("1")) : Optional.empty();
        }

        @Override
        public Optional<String> nameOf(Snowflake id)
        {
            return Optional.empty();
        }

        @Override
        public Mono<MessageChannel> get(String name)
        {
            return Mono.empty();
        }

        @Override
        public Mono<Message> send(String name, String content)
        {
            sent.add(new SentMessage(name, content));
            return Mono.empty();
        }
    }
}
