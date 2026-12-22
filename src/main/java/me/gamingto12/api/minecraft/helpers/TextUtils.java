package me.gamingto12.api.minecraft.helpers;

import java.net.URI;
import java.util.Objects;
import java.util.regex.Pattern;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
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
     * Creates a resolver that inserts the value as literal text, not MiniMessage markup.
     *
     * @param name placeholder name without angle brackets
     * @param value untrusted or plain text value
     * @return a resolver for use with {@link #mm(String, TagResolver...)}
     * @throws NullPointerException if {@code name} or {@code value} is null
     */
    public static TagResolver placeholder(String name, String value)
    {
        return Placeholder.unparsed(
                Objects.requireNonNull(name, "name"),
                Objects.requireNonNull(value, "value"));
    }

    /**
     * Creates a resolver that inserts a component, preserving its formatting and events.
     *
     * @param name placeholder name without angle brackets
     * @param value component value
     * @return a resolver for use with {@link #mm(String, TagResolver...)}
     * @throws NullPointerException if {@code name} or {@code value} is null
     */
    public static TagResolver placeholder(String name, Component value)
    {
        return Placeholder.component(
                Objects.requireNonNull(name, "name"),
                Objects.requireNonNull(value, "value"));
    }

    /**
     * Escapes MiniMessage tags so {@code text} can be safely included as literal text in a MiniMessage format.
     *
     * @param text text to escape
     * @return escaped text
     * @throws NullPointerException if {@code text} is null
     */
    public static String escapeMiniMessage(String text)
    {
        return MINI_MESSAGE.escapeTags(Objects.requireNonNull(text, "text"));
    }

    /**
     * Creates a clickable component that opens an absolute HTTP or HTTPS URL.
     *
     * @param label visible link text
     * @param target URL to open
     * @return a component with an open-URL click event
     * @throws NullPointerException if {@code label} or {@code target} is null
     * @throws IllegalArgumentException if {@code target} is not an absolute HTTP or HTTPS URL with a host
     */
    public static Component link(String label, URI target)
    {
        return link(Component.text(Objects.requireNonNull(label, "label")), target);
    }

    /**
     * Adds an open-URL click event to a component.
     *
     * @param label visible link component
     * @param target URL to open
     * @return the supplied component with an open-URL click event
     * @throws NullPointerException if {@code label} or {@code target} is null
     * @throws IllegalArgumentException if {@code target} is not an absolute HTTP or HTTPS URL with a host
     */
    public static Component link(Component label, URI target)
    {
        Objects.requireNonNull(label, "label");
        Objects.requireNonNull(target, "target");

        String scheme = target.getScheme();
        if (!target.isAbsolute() || target.getHost() == null
                || !("http".equalsIgnoreCase(scheme) || "https".equalsIgnoreCase(scheme)))
            throw new IllegalArgumentException("Link target must be an absolute HTTP or HTTPS URL");

        return label.clickEvent(ClickEvent.openUrl(target.toString()));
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