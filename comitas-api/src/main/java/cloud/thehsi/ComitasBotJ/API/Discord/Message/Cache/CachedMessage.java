package cloud.thehsi.ComitasBotJ.API.Discord.Message.Cache;

import cloud.thehsi.ComitasBotJ.API.Discord.Message.Components.Component;
import cloud.thehsi.ComitasBotJ.API.Discord.User.User;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.time.Instant;

/**
 * One version of a message, as stored by the {@link MessageCache}.
 * <p>
 * A message has one version per edit, the content is the content of that version.
 */
@SuppressWarnings("unused")
public interface CachedMessage {
    /**
     * @return The message id
     */
    long getId();

    /**
     * @return The id of the channel the message was sent in
     */
    long getChannelId();

    /**
     * @return The id of the guild the message was sent in, 0 for direct messages
     */
    long getGuildId();

    /**
     * @return The id of the message author
     */
    long getAuthorId();

    /**
     * @return The message author, if the bot can still see them
     */
    @Nullable
    User getAuthor();

    /**
     * @return The raw content of this version
     */
    @NotNull
    String getRawContent();

    /**
     * @return The content of this version, parsed into a component
     */
    @NotNull
    Component getContent();

    /**
     * @return When the message was sent
     */
    @NotNull
    Instant getCreatedAt();

    /**
     * @return When this version was created by an edit, null for the original content
     */
    @Nullable
    Instant getEditedAt();

    /**
     * @return When the message was deleted, null if it wasn't (or the deletion wasn't seen)
     */
    @Nullable
    Instant getDeletedAt();
}
