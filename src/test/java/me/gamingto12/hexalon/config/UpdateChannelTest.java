package me.gamingto12.hexalon.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class UpdateChannelTest
{
    @Test
    void parsesStableAndPreviewChannelsCaseInsensitively()
    {
        assertEquals(Settings.UpdateChannel.STABLE, Settings.UpdateChannel.parse("stable"));
        assertEquals(Settings.UpdateChannel.PREVIEW, Settings.UpdateChannel.parse("PREVIEW"));
    }

    @Test
    void rejectsUnknownChannels()
    {
        assertThrows(IllegalArgumentException.class, () -> Settings.UpdateChannel.parse("nightly"));
    }
}
