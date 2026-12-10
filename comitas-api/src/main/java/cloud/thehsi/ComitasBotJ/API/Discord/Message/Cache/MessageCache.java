package cloud.thehsi.ComitasBotJ.API.Discord.Message.Cache;

import cloud.thehsi.ComitasBotJ.API.Bot.ServerSettings;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.Unmodifiable;

import java.util.List;

/**
 * The opt-in message cache, which stores the messages the bot sees, so edited and deleted messages keep their content.
 * <p>
 * The server owner enables it with {@link ServerSettings#MESSAGE_CACHE}, it only knows messages sent while it was enabled
 * and drops them after {@link ServerSettings#MESSAGE_CACHE_RETENTION_DAYS}.
 */
@SuppressWarnings("unused")
public interface MessageCache {
    /**
     * @return Is the cache enabled, if not, every lookup returns nothing
     */
    boolean isEnabled();

    /**
     * @param id The message id
     * @return The latest version of the message, null if it isn't cached
     */
    @Nullable
    CachedMessage getMessage(long id);

    /**
     * @param id The message id
     * @return Every version of the message, the original first, empty if it isn't cached
     */
    @NotNull
    @Unmodifiable
    List<CachedMessage> getVersions(long id);
}
