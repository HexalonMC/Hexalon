package me.gamingto12.api.minecraft.helpers;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.net.URI;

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
    void insertsUntrustedTextAsLiteralMiniMessagePlaceholder()
    {
        Component result = TextUtils.mm("<user>", TextUtils.placeholder("user", "<red>not markup</red>"));

        assertEquals("<red>not markup</red>", TextUtils.toPlainText(result));
    }

    @Test
    void insertsComponentPlaceholderWithFormattingPreserved()
    {
        Component result = TextUtils.mm("<status>",
                TextUtils.placeholder("status", Component.text("ready", NamedTextColor.GREEN)));

        assertEquals(NamedTextColor.GREEN, result.color());
    }

    @Test
    void escapesMiniMessageTagsForLiteralUse()
    {
        String escaped = TextUtils.escapeMiniMessage("<red>plain text</red>");

        assertEquals("<red>plain text</red>", TextUtils.toPlainText(TextUtils.mm(escaped)));
    }

    @Test
    void createsLinksOnlyForAbsoluteHttpUrls()
    {
        Component link = TextUtils.link("Visit", URI.create("https://example.com/docs"));

        assertEquals("Visit", TextUtils.toPlainText(link));
        assertEquals(ClickEvent.openUrl("https://example.com/docs"), link.clickEvent());
    }

    @Test
    void rejectsNonHttpOrRelativeLinkTargets()
    {
        assertThrows(IllegalArgumentException.class,
                () -> TextUtils.link("Unsafe", URI.create("javascript:alert(1)")));
        assertThrows(IllegalArgumentException.class,
                () -> TextUtils.link("Relative", URI.create("/docs")));
    }

    @Test
    @SuppressWarnings("deprecation")
    void legacyPlainTextMethodRemainsCompatible()
    {
        assertEquals("still supported", TextUtils.plainText(Component.text("still supported")));
    }
}
