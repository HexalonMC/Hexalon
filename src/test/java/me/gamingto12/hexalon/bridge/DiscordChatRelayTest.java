package me.gamingto12.hexalon.bridge;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import discord4j.common.util.Snowflake;
import me.gamingto12.hexalon.config.Settings;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.junit.jupiter.api.Test;

class DiscordChatRelayTest
{
    private static final PlainTextComponentSerializer PLAIN_TEXT = PlainTextComponentSerializer.plainText();

    @Test
    void filtersConfiguredDiscordUserIds()
    {
        Settings.ChatFilters filters = new Settings.ChatFilters(List.of("123"), List.of());

        assertTrue(DiscordChatRelay.isIgnored("123", Set.of(), filters));
        assertFalse(DiscordChatRelay.isIgnored("456", Set.of(), filters));
    }

    @Test
    void filtersMembersWithConfiguredDiscordRoleIds()
    {
        Settings.ChatFilters filters = new Settings.ChatFilters(List.of(), List.of("987"));

        assertTrue(DiscordChatRelay.isIgnored("123", Set.of("987", "654"), filters));
        assertFalse(DiscordChatRelay.isIgnored("123", Set.of("654"), filters));
    }

    @Test
    void acceptsMessagesFromAnyConfiguredInboundChannel()
    {
        Settings.Chat chat = new Settings.Chat("main", List.of("main", "staff"), false, true,
                "{message}", new Settings.Webhook(false, "", "", "{name}", ""));
        Map<String, Snowflake> channels = Map.of("main", Snowflake.of("1"), "staff", Snowflake.of("2"));

        assertEquals(Optional.of("staff"), DiscordChatRelay.findInboundChannel(
                chat, Snowflake.of("2"), name -> Optional.ofNullable(channels.get(name))));
    }

    @Test
    void keepsMainChatInboundWhenAdditionalChannelsAreConfigured()
    {
        Settings.Chat chat = new Settings.Chat("main", List.of("staff"), false, true,
                "{message}", new Settings.Webhook(false, "", "", "{name}", ""));

        assertEquals(Optional.of("main"), DiscordChatRelay.findInboundChannel(
                chat, Snowflake.of("1"), name -> name.equals("main")
                        ? Optional.of(Snowflake.of("1"))
                        : Optional.empty()));
        assertEquals(Optional.of("staff"), DiscordChatRelay.findInboundChannel(
                chat, Snowflake.of("2"), name -> name.equals("staff")
                        ? Optional.of(Snowflake.of("2"))
                        : Optional.empty()));
    }

    @Test
    void formatsDiscordReplyContextAndHonorsDisableSetting()
    {
        Settings.ReplyContext enabled = new Settings.ReplyContext(true, "<dark_gray>↪ <author>: <message>");
        Settings.ReplyContext disabled = new Settings.ReplyContext(false, "<author>: <message>");

        assertEquals("↪ Alex: original message",
                PLAIN_TEXT.serialize(DiscordChatRelay.formatReplyContext("Alex", "original message", enabled)));
        assertEquals("", PLAIN_TEXT.serialize(DiscordChatRelay.formatReplyContext("Alex", "ignored", disabled)));
    }
}
