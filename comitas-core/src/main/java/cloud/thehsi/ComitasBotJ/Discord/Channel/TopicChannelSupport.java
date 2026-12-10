package cloud.thehsi.ComitasBotJ.Discord.Channel;

import cloud.thehsi.ComitasBotJ.API.Discord.Channel.Attributes.ITopicChannel;
import cloud.thehsi.ComitasBotJ.App.DebugLogging;
import net.dv8tion.jda.api.entities.channel.attribute.IAgeRestrictedChannel;
import net.dv8tion.jda.api.entities.channel.concrete.ForumChannel;
import net.dv8tion.jda.api.entities.channel.middleman.GuildChannel;
import net.dv8tion.jda.api.entities.channel.middleman.StandardGuildMessageChannel;
import net.dv8tion.jda.api.managers.channel.attribute.IAgeRestrictedChannelManager;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Implements {@link ITopicChannel} for text, announcement and forum channels
 */
public interface TopicChannelSupport extends ITopicChannel {
    @NotNull
    GuildChannel manageableChannel();

    @Override
    default @Nullable String getTopic() {
        DebugLogging.action();
        return switch (manageableChannel()) {
            case StandardGuildMessageChannel channel -> channel.getTopic();
            case ForumChannel channel -> channel.getTopic();
            default -> null;
        };
    }

    @Override
    default void setTopic(@Nullable String topic) {
        DebugLogging.action(topic);
        String value = topic == null || topic.isEmpty() ? null : topic;
        switch (manageableChannel()) {
            case StandardGuildMessageChannel channel -> channel.getManager().setTopic(value).complete();
            case ForumChannel channel -> channel.getManager().setTopic(value).complete();
            default -> throw new UnsupportedOperationException("The channel has no topic");
        }
    }

    @Override
    default void setNSFW(boolean nsfw) {
        DebugLogging.action(nsfw);
        if (!(manageableChannel() instanceof IAgeRestrictedChannel channel))
            throw new UnsupportedOperationException("The channel can't be age restricted");
        ((IAgeRestrictedChannelManager<?, ?>) channel.getManager()).setNSFW(nsfw).complete();
    }
}
