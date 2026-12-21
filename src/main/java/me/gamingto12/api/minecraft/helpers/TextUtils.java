package me.gamingto12.api.minecraft.helpers;

import java.util.Objects;
import java.util.regex.Pattern;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import net.kyori.adventure.text.minimessage.tag.standard.StandardTags;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;

/**
 * Formatting and plain-text helpers for Paper plugins.
 *
 * <p>This class has no Discord or Hexalon implementation dependencies and can be shaded and
 * relocated from the {@code hexalon-minecraft-api} artifact.
 */
public final class TextUtils
{
    private static final Pattern LEGACY_CODE = Pattern.compile(
            "[&\u00A7](?:#([0-9a-fA-F]{6})|[xX]((?:[&\u00A7][0-9a-fA-F]){6})|([0-9a-fk-orA-FK-OR]))");

    private static final MiniMessage MINI_MESSAGE = MiniMessage.builder().tags(TagResolver.resolver(
            StandardTags.color(),
            StandardTags.shadowColor(),
            StandardTags.font(),
            StandardTags.decorations(TextDecoration.BOLD),
            StandardTags.decorations(TextDecoration.ITALIC),
            StandardTags.decorations(TextDecoration.UNDERLINED),
            StandardTags.decorations(TextDecoration.STRIKETHROUGH),
            StandardTags.reset(),
            StandardTags.gradient(),
            StandardTags.rainbow(),
            StandardTags.transition(),
            StandardTags.pride(),
            StandardTags.sprite(),
            StandardTags.sequentialHead())).build();
    private static final PlainTextComponentSerializer PLAIN_TEXT = PlainTextComponentSerializer.plainText();

    /**
     * Deserializes MiniMessage using Hexalon's supported tag set.
     *
     * <p>Supports colors, shadow colors, fonts, basic decorations, reset, gradients, rainbows,
     * transitions, pride, sprites, and sequential heads. Supply resolvers to provide placeholders.
     *
     * @param format MiniMessage-formatted text
     * @param resolvers additional tags and placeholders for this deserialization
     * @return the parsed component
     * @throws NullPointerException if {@code format} or {@code resolvers} is null
     */
    public static Component mm(String format, TagResolver... resolvers)
    {
        return MINI_MESSAGE.deserialize(format, resolvers);
    }

    /**
     * Converts a component into plain text, removing formatting and click/hover events.
     *
     * @param component component to serialize
     * @return plain text content
     * @throws NullPointerException if {@code component} is null
     */
    public static String toPlainText(Component component)
    {
        return PLAIN_TEXT.serialize(Objects.requireNonNull(component, "component"));
    }

    /**
     * Parses MiniMessage with Hexalon's supported tag set and returns its plain text content.
     *
     * @param miniMessage MiniMessage-formatted text
     * @return plain text content
     * @throws NullPointerException if {@code miniMessage} is null
     */
    public static String toPlainText(String miniMessage)
    {
        return toPlainText(mm(Objects.requireNonNull(miniMessage, "miniMessage")));
    }

    /**
     * Strips legacy Minecraft color and formatting codes using {@code &} or {@code §}, including
     * six-digit hex and expanded RGB formats.
     *
     * <p>This is a replacement for Bukkit's {@code ChatColor.stripColor}.
     *
     * @param text text containing legacy codes, or null
     * @return text without legacy codes, or an empty string if {@code text} is null
     */
    public static String stripColor(String text)
    {
        return text == null ? "" : LEGACY_CODE.matcher(text).replaceAll("");
    }

    /**
     * Converts a component into plain text, removing formatting and click/hover events.
     *
     * @param input component to serialize
     * @return plain text content
     * @deprecated Use {@link #toPlainText(Component)} instead.
     */
    @Deprecated
    public static String plainText(Component input)
    {
        return toPlainText(input);
    }
}