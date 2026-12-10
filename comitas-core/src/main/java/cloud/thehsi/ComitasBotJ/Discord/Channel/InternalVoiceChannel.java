package cloud.thehsi.ComitasBotJ.Discord.Channel;

import cloud.thehsi.ComitasBotJ.API.Discord.Channel.VoiceChannel;
import cloud.thehsi.ComitasBotJ.API.Discord.Guild.Guild;
import cloud.thehsi.ComitasBotJ.API.Discord.User.Member;
import cloud.thehsi.ComitasBotJ.API.Discord.Voice.VoiceConnection;
import cloud.thehsi.ComitasBotJ.App.DebugLogging;
import cloud.thehsi.ComitasBotJ.Discord.Guild.InternalGuild;
import cloud.thehsi.ComitasBotJ.Discord.User.InternalMember;
import cloud.thehsi.ComitasBotJ.Discord.Voice.VoiceManager;
import net.dv8tion.jda.api.entities.channel.attribute.IAgeRestrictedChannel;
import net.dv8tion.jda.api.entities.channel.concrete.StageChannel;
import net.dv8tion.jda.api.entities.channel.middleman.AudioChannel;
import net.dv8tion.jda.api.entities.channel.middleman.MessageChannel;
import net.dv8tion.jda.api.managers.channel.attribute.IAgeRestrictedChannelManager;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public class InternalVoiceChannel extends InternalMessageChannel implements VoiceChannel, CategorizableChannelSupport {
    @NotNull
    public final AudioChannel audioChannel;

    /**
     * @param channel A voice or stage channel, both have a text chat
     */
    public InternalVoiceChannel(@NotNull AudioChannel channel) {
        super((MessageChannel) channel);

        this.audioChannel = channel;
    }

    @Override
    public @NotNull net.dv8tion.jda.api.entities.channel.middleman.GuildChannel manageableChannel() {
        return audioChannel;
    }

    @Override
    public @NotNull Guild getGuild() {
        DebugLogging.action();
        return new InternalGuild(audioChannel.getGuild());
    }

    @Override
    public @NotNull List<Member> getMembers() {
        DebugLogging.action();
        // Taken from the voice state cache, no request needed
        return audioChannel.getMembers().stream()
                .map(member -> (Member) new InternalMember(member))
                .toList();
    }

    @Override
    public int getUserLimit() {
        DebugLogging.action();
        return audioChannel.getUserLimit();
    }

    @Override
    public void setUserLimit(int limit) {
        DebugLogging.action(limit);

        audioChannel.getManager().setUserLimit(limit).complete();
    }

    @Override
    public boolean isStage() {
        DebugLogging.action();
        return audioChannel instanceof StageChannel;
    }

    @Override
    public int getBitrate() {
        DebugLogging.action();
        return audioChannel.getBitrate();
    }

    @Override
    public void setBitrate(int bitrate) {
        DebugLogging.action(bitrate);
        audioChannel.getManager().setBitrate(bitrate).complete();
    }

    @Override
    public void setNSFW(boolean nsfw) {
        DebugLogging.action(nsfw);
        if (!(audioChannel instanceof IAgeRestrictedChannel channel))
            throw new UnsupportedOperationException("The channel can't be age restricted");
        ((IAgeRestrictedChannelManager<?, ?>) channel.getManager()).setNSFW(nsfw).complete();
    }

    @Override
    public @NotNull VoiceConnection join() {
        DebugLogging.action();
        return VoiceManager.join(audioChannel);
    }
}
