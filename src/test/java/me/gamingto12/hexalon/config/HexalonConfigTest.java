package me.gamingto12.hexalon.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import me.gamingto12.api.event.GameEventType;
import org.bukkit.configuration.file.YamlConfiguration;
import org.junit.jupiter.api.Test;

class HexalonConfigTest
{
    @Test
    void parsesRoutingFiltersAndReplyContext()
    {
        YamlConfiguration configuration = new YamlConfiguration();
        configuration.set("chat.channel", "chat");
        configuration.set("chat.inbound-channels", List.of(" Chat ", "staff"));
        configuration.set("game-events.channel", "events");
        configuration.set("game-events.death.channel", "moderation");
        configuration.set("discord.chat-filter.ignored-user-ids", List.of("123"));
        configuration.set("discord.chat-filter.ignored-role-ids", List.of("456"));
        configuration.set("discord.reply-context.enabled", false);

        Settings settings = HexalonConfig.parse(configuration);

        assertEquals(List.of("chat", "staff"), settings.chat().inboundChannels());
        assertEquals("events", settings.gameEvents().get(GameEventType.JOIN).channel());
        assertEquals("moderation", settings.gameEvents().get(GameEventType.DEATH).channel());
        assertEquals(List.of("123"), settings.discord().chatFilters().ignoredUserIds());
        assertEquals(List.of("456"), settings.discord().chatFilters().ignoredRoleIds());
        assertFalse(settings.discord().replyContext().enabled());
    }

    @Test
    void defaultsInboundChannelsToChatChannelAtRelayTime()
    {
        YamlConfiguration configuration = new YamlConfiguration();
        configuration.set("chat.channel", "main");

        Settings settings = HexalonConfig.parse(configuration);

        assertTrue(settings.chat().inboundChannels().isEmpty());
        assertEquals("main", settings.chat().channel());
        assertTrue(settings.discord().replyContext().enabled());
    }
}
