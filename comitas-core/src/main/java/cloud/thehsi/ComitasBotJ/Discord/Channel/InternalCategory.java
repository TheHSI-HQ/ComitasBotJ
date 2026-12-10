package cloud.thehsi.ComitasBotJ.Discord.Channel;

import cloud.thehsi.ComitasBotJ.API.Discord.Channel.Category;
import cloud.thehsi.ComitasBotJ.API.Discord.Channel.Channel;
import cloud.thehsi.ComitasBotJ.API.Discord.Channel.TextChannel;
import cloud.thehsi.ComitasBotJ.API.Discord.Channel.VoiceChannel;
import cloud.thehsi.ComitasBotJ.API.Discord.Guild.Guild;
import cloud.thehsi.ComitasBotJ.App.DebugLogging;
import cloud.thehsi.ComitasBotJ.Discord.Guild.InternalGuild;
import net.dv8tion.jda.api.entities.channel.middleman.GuildChannel;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public class InternalCategory extends InternalChannel implements Category, ManageableChannelSupport {
    @NotNull
    public final net.dv8tion.jda.api.entities.channel.concrete.Category category;

    public InternalCategory(@NotNull net.dv8tion.jda.api.entities.channel.concrete.Category category) {
        super(category);
        this.category = category;
    }

    @Override
    public @NotNull GuildChannel manageableChannel() {
        return category;
    }

    @Override
    public @NotNull Guild getGuild() {
        DebugLogging.action();
        return new InternalGuild(category.getGuild());
    }

    @Override
    public @NotNull List<Channel> getChannels() {
        DebugLogging.action();
        return category.getChannels().stream()
                .map(ChannelTypeResolver::resolve)
                .toList();
    }

    @Override
    public @NotNull TextChannel createTextChannel(@NotNull String name) {
        DebugLogging.action(name);
        return new InternalTextChannel(category.createTextChannel(name).complete());
    }

    @Override
    public @NotNull VoiceChannel createVoiceChannel(@NotNull String name) {
        DebugLogging.action(name);
        return new InternalVoiceChannel(category.createVoiceChannel(name).complete());
    }
}
