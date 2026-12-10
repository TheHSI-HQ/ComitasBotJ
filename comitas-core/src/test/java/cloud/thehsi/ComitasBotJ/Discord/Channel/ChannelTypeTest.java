package cloud.thehsi.ComitasBotJ.Discord.Channel;

import cloud.thehsi.ComitasBotJ.API.Discord.Channel.Category;
import cloud.thehsi.ComitasBotJ.API.Discord.Channel.ChannelType;
import cloud.thehsi.ComitasBotJ.API.Discord.Channel.StageChannel;
import cloud.thehsi.ComitasBotJ.API.Discord.Channel.VoiceChannel;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ChannelTypeTest {
    @Test
    void voiceAndStageChannelsAreVoiceChannels() {
        assertEquals(VoiceChannel.class, ChannelType.VOICE.clazz());
        assertEquals(StageChannel.class, ChannelType.STAGE.clazz());
        // Plugins written before StageChannel existed keep treating stages as voice channels
        assertTrue(VoiceChannel.class.isAssignableFrom(ChannelType.STAGE.clazz()));
        assertTrue(ChannelType.VOICE.isAudio());
        assertTrue(ChannelType.STAGE.isMessage());
    }

    @Test
    void categoriesHaveTheirOwnType() {
        assertEquals(Category.class, ChannelType.CATEGORY.clazz());
    }
}
