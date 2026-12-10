package cloud.thehsi.ComitasBotJ.Discord.Channel;

import cloud.thehsi.ComitasBotJ.API.Discord.Channel.NewsChannel;
import cloud.thehsi.ComitasBotJ.API.Discord.Channel.TextChannel;
import cloud.thehsi.ComitasBotJ.API.Discord.Exceptions.MessageNotFoundException;
import cloud.thehsi.ComitasBotJ.API.Discord.Exceptions.NewsChannelMessageAlreadyCrossposted;
import cloud.thehsi.ComitasBotJ.API.Discord.Guild.Guild;
import cloud.thehsi.ComitasBotJ.API.Discord.Message.Message;
import cloud.thehsi.ComitasBotJ.API.Discord.Permission;
import cloud.thehsi.ComitasBotJ.App.DebugLogging;
import cloud.thehsi.ComitasBotJ.Discord.BotPermissions;
import cloud.thehsi.ComitasBotJ.Discord.Guild.InternalGuild;
import net.dv8tion.jda.api.exceptions.ErrorResponseException;
import net.dv8tion.jda.api.requests.ErrorResponse;
import org.jetbrains.annotations.NotNull;

public class InternalNewsChannel extends InternalMessageChannel implements NewsChannel, CategorizableChannelSupport, TopicChannelSupport {
    @NotNull
    final net.dv8tion.jda.api.entities.channel.concrete.NewsChannel channel;

    public InternalNewsChannel(@NotNull net.dv8tion.jda.api.entities.channel.concrete.NewsChannel channel) {
        super(channel);

        this.channel = channel;
    }

    @NotNull
    @Override
    public net.dv8tion.jda.api.entities.channel.concrete.NewsChannel channel() {
        return channel;
    }

    @Override
    public @NotNull net.dv8tion.jda.api.entities.channel.middleman.GuildChannel manageableChannel() {
        return channel;
    }

    @Override
    public @NotNull Guild getGuild() {
        DebugLogging.action();
        return new InternalGuild(channel.getGuild());
    }

    @Override
    public void crosspostMessage(@NotNull Message message) {
        try {
            channel.crosspostMessageById(message.getId()).complete();
        } catch (ErrorResponseException e) {
            if (e.getErrorResponse() == ErrorResponse.ALREADY_CROSSPOSTED)
                throw new NewsChannelMessageAlreadyCrossposted("Message has already been crossposted");
            if (e.getErrorResponse() == ErrorResponse.UNKNOWN_MESSAGE)
                throw new MessageNotFoundException("Message was not posted in this channel");
            throw e;
        }
    }

    @Override
    public void follow(@NotNull TextChannel target) {
        DebugLogging.action(target);
        if (!(target instanceof InternalTextChannel internal))
            throw new IllegalArgumentException("Channel was not created by Comitas");

        // Following creates a webhook in the target channel
        BotPermissions.require(internal.channel.getGuild(), internal.channel, Permission.MANAGE_WEBHOOKS);
        channel.follow(internal.channel).complete();
    }
}