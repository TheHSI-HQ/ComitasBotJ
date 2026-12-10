package cloud.thehsi.ComitasBotJ.API.Discord.Channel.Attributes;

import cloud.thehsi.ComitasBotJ.API.Discord.Permission;
import cloud.thehsi.ComitasBotJ.API.Discord.RequiresBotPermission;
import org.jetbrains.annotations.Nullable;

/**
 * A channel with a topic and an age restriction (text, announcement and forum channels, a forum's topic are its post guidelines)
 */
@SuppressWarnings("unused")
public interface ITopicChannel {
    /**
     * Get the topic of this channel
     *
     * @return The topic, or null if there is none
     */
    @Nullable
    String getTopic();

    /**
     * Set the topic of this channel
     *
     * @param topic The new topic (up to 1024 characters, 4096 for forums), null or empty to remove it
     */
    @RequiresBotPermission(Permission.MANAGE_CHANNEL)
    void setTopic(@Nullable String topic);

    /**
     * Mark or unmark this channel as NSFW (age restricted)
     *
     * @param nsfw Is the channel NSFW
     */
    @RequiresBotPermission(Permission.MANAGE_CHANNEL)
    void setNSFW(boolean nsfw);
}
