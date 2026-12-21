package me.gamingto12.api.minecraft.helpers;

import static org.junit.jupiter.api.Assertions.assertEquals;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.format.NamedTextColor;
import org.junit.jupiter.api.Test;

class TextUtilsTest
{
    @Test
    void stripsLegacyColorAndFormattingCodes()
    {
        assertEquals("Green Bold Hex RGB", TextUtils.stripColor(
                "&aGreen &lBold&r &#abcdefHex &x&1&2&3&4&5&6RGB"));
    }

    @Test
    void stripsSectionSignCodesAndHandlesNull()
    {
        assertEquals("Red", TextUtils.stripColor("\u00A7cRed"));
        assertEquals("", TextUtils.stripColor(null));
    }

    @Test
    void serializesComponentsAsPlainText()
    {
        Component formatted = Component.text("plain text")
                .color(NamedTextColor.RED)
                .clickEvent(ClickEvent.runCommand("/test"));

        assertEquals("plain text", TextUtils.toPlainText(formatted));
    }

    @Test
    void parsesMiniMessageBeforeSerializingAsPlainText()
    {
        assertEquals("Hello world", TextUtils.toPlainText("<red>Hello <bold>world</bold></red>"));
    }

    @Test
    @SuppressWarnings("deprecation")
    void legacyPlainTextMethodRemainsCompatible()
    {
        assertEquals("still supported", TextUtils.plainText(Component.text("still supported")));
    }
}
