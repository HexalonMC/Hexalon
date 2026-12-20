package me.gamingto12.api.minecraft.helpers;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import net.kyori.adventure.text.minimessage.tag.standard.StandardTags;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;

public final class TextUtils
{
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

    public static Component mm(String format, TagResolver... resolvers)
    {
        return MINI_MESSAGE.deserialize(format, resolvers);
    }

    public static String plainText(Component input)
    {
        return PLAIN_TEXT.serialize(input);
    }
}