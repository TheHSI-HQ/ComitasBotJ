package cloud.thehsi.ComitasBotJ.API.Event.Events;

import cloud.thehsi.ComitasBotJ.API.Discord.Channel.MessageChannel;
import cloud.thehsi.ComitasBotJ.API.Discord.Guild.Guild;
import cloud.thehsi.ComitasBotJ.API.Discord.Message.Cache.CachedMessage;
import cloud.thehsi.ComitasBotJ.API.Discord.Message.Cache.MessageCache;
import cloud.thehsi.ComitasBotJ.API.Discord.Message.Components.Component;
import cloud.thehsi.ComitasBotJ.API.Discord.Message.Message;
import cloud.thehsi.ComitasBotJ.API.Discord.Message.MessageData;
import cloud.thehsi.ComitasBotJ.API.Discord.Message.MyMessage;
import cloud.thehsi.ComitasBotJ.API.Discord.User.Member;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * An {@link Event} triggered when a message gets edited
 */
@SuppressWarnings("unused")
public interface MessageEditedEvent extends Event {
    /**
     * Is this message marked for deletion
     *
     * @return The messages deletion status
     */
    boolean markedForDeletion();

    /**
     * Mark / Unmark the message for deletion
     *
     * @param delete Set the message's marked for deletion status
     */
    void setDelete(boolean delete);

    /**
     * Mark the message for deletion
     */
    void deleteMessage();

    /**
     * Get the messages raw content
     *
     * @return The raw message content
     */
    @NotNull
    String getRawContent();

    /**
     * Get the messages content parsed into a component
     *
     * @return The message content as a component tree
     */
    @NotNull
    Component getContent();

    /**
     * Get the message before this edit, from the {@link MessageCache}
     *
     * @return The previous version, null if the message cache is disabled or didn't see the message
     */
    @Nullable
    CachedMessage getPreviousVersion();

    /**
     * Get the Message
     *
     * @return The Message
     */
    @NotNull
    Message getMessage();

    /**
     * Get the Message Author
     *
     * @return The Message Author
     */
    @Nullable
    Member getAuthor();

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
     * Reply to the message in the same channel this message was send in
     *
     * @param message The message to be sent
     * @return The message that was sent
     */
    @NotNull
    MyMessage reply(@NotNull Component message);

    /**
     * Reply to the message in the same channel this message was send in with message data
     *
     * @param messageData The message data
     * @return The message that was sent
     */
    @NotNull
    MyMessage reply(@NotNull MessageData messageData);
}
