package cloud.thehsi.ComitasBotJ.API.Event.Events;

import cloud.thehsi.ComitasBotJ.API.Discord.Channel.MessageChannel;
import cloud.thehsi.ComitasBotJ.API.Discord.Guild.Guild;
import cloud.thehsi.ComitasBotJ.API.Discord.Message.Cache.CachedMessage;
import cloud.thehsi.ComitasBotJ.API.Discord.Message.Cache.MessageCache;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * An {@link Event} triggered when a message gets deleted
 */
@SuppressWarnings("unused")
public interface MessageDeletedEvent extends Event {
    /**
     * Get the id of the deleted message
     *
     * @return The Message id
     */
    long getId();

    /**
     * Get the Channel the Message was sent in
     *
     * @return The Message Channel
     */
    @NotNull
    MessageChannel getChannel();

    /**
     * Get the Guild the Message was sent in
     *
     * @return The Message Guild (Maybe null if dm)
     */
    @Nullable
    Guild getGuild();

    /**
     * Get the deleted message (its latest version) from the {@link MessageCache}
     *
     * @return The deleted message, null if the message cache is disabled or didn't see the message
     */
    @Nullable
    CachedMessage getCachedMessage();
}
