package cloud.thehsi.ComitasBotJ.Discord.Channel;

import cloud.thehsi.ComitasBotJ.API.Discord.Channel.TextChannel;
import cloud.thehsi.ComitasBotJ.API.Discord.Channel.ThreadChannel;
import cloud.thehsi.ComitasBotJ.API.Discord.Guild.Guild;
import cloud.thehsi.ComitasBotJ.App.DebugLogging;
import cloud.thehsi.ComitasBotJ.Discord.Guild.InternalGuild;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public class InternalTextChannel extends InternalMessageChannel implements TextChannel, CategorizableChannelSupport, TopicChannelSupport {
    @NotNull
    final net.dv8tion.jda.api.entities.channel.concrete.TextChannel channel;

    public InternalTextChannel(@NotNull net.dv8tion.jda.api.entities.channel.concrete.TextChannel channel) {
        super(channel);

        this.channel = channel;
    }

    @NotNull
    @Override
    public net.dv8tion.jda.api.entities.channel.concrete.TextChannel channel() {
        return channel;
    }

    @Override
    public @NotNull net.dv8tion.jda.api.entities.channel.middleman.GuildChannel manageableChannel() {
        return channel;
    }

    @Override
    public int getSlowmode() {
        DebugLogging.action();
        return channel.getSlowmode();
    }

    @Override
    public void setSlowmode(int seconds) {
        DebugLogging.action(seconds);
        channel.getManager().setSlowmode(seconds).complete();
    }

    @Override
    public @NotNull Guild getGuild() {
        DebugLogging.action();
        return new InternalGuild(channel.getGuild());
    }

    @Override
    public @NotNull List<ThreadChannel> getThreads() {
        DebugLogging.action();
        return channel.getThreadChannels().stream()
                .map(e -> (ThreadChannel) new InternalThreadChannel(e))
                .toList();
    }

    @Override
    public @NotNull ThreadChannel createThread(@NotNull String title) {
        DebugLogging.action(title);

        return createThread(title, false);
    }

    @Override
    public @NotNull ThreadChannel createThread(@NotNull String title, boolean isPrivate) {
        DebugLogging.action(title, isPrivate);

        return new InternalThreadChannel(channel.createThreadChannel(title, isPrivate).complete());
    }
}
