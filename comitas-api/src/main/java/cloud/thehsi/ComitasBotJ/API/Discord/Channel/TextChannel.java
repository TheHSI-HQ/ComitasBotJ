package cloud.thehsi.ComitasBotJ.API.Discord.Channel;

import cloud.thehsi.ComitasBotJ.API.Discord.Channel.Attributes.ICategorizableChannel;
import cloud.thehsi.ComitasBotJ.API.Discord.Channel.Attributes.IThreadContainer;
import cloud.thehsi.ComitasBotJ.API.Discord.Channel.Attributes.ITopicChannel;
import cloud.thehsi.ComitasBotJ.API.Discord.Permission;
import cloud.thehsi.ComitasBotJ.API.Discord.RequiresBotPermission;

/**
 * Represents a Text Channel
 */
@SuppressWarnings("unused")
public interface TextChannel extends MessageChannel, GuildChannel, IThreadContainer, ICategorizableChannel, ITopicChannel {
    /**
     * Get the slowmode of this channel
     *
     * @return The seconds a member has to wait between two messages, 0 if there is no slowmode
     */
    int getSlowmode();

    /**
     * Set the slowmode of this channel
     *
     * @param seconds The seconds a member has to wait between two messages (up to 21600), 0 to disable it
     */
    @RequiresBotPermission(Permission.MANAGE_CHANNEL)
    void setSlowmode(int seconds);
}
