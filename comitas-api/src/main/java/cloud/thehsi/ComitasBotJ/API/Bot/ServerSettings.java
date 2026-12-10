package cloud.thehsi.ComitasBotJ.API.Bot;

import cloud.thehsi.ComitasBotJ.API.Discord.Message.Cache.MessageCache;
import cloud.thehsi.ComitasBotJ.API.Event.Events.SettingChangedEvent;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.Unmodifiable;

import java.util.Map;

/**
 * Read only access to the server settings ({@code server.properties}).
 * <p>
 * The server owner changes them with the {@code settings} console command while the bot is running,
 * listen to {@link SettingChangedEvent} to react to changes.
 */
@SuppressWarnings("unused")
public interface ServerSettings {
    /**
     * The name of the bot's activity, empty for none
     */
    @NotNull String BOT_ACTIVITY_NAME = "bot-activity-name";
    /**
     * The type of the bot's activity: {@code watching}, {@code playing}, {@code listening}, {@code competing} or {@code custom}
     */
    @NotNull String BOT_ACTIVITY_TYPE = "bot-activity-type";
    /**
     * The bot's online status: {@code online}, {@code idle} or {@code dnd}
     */
    @NotNull String BOT_STATUS = "bot-status";
    /**
     * Is the message cache enabled, see {@link MessageCache}
     */
    @NotNull String MESSAGE_CACHE = "message-cache";
    /**
     * After how many days cached messages are removed
     */
    @NotNull String MESSAGE_CACHE_RETENTION_DAYS = "message-cache-retention-days";

    /**
     * @return Every setting and its current value
     */
    @NotNull
    @Unmodifiable
    Map<String, String> getAll();

    /**
     * @param key The setting, e.g. {@link #BOT_ACTIVITY_NAME}
     * @return The current value, or null if the setting doesn't exist
     */
    @Nullable
    String getString(@NotNull String key);

    /**
     * @param key          The setting, e.g. {@link #MESSAGE_CACHE}
     * @param defaultValue Returned if the setting doesn't exist or isn't a boolean
     * @return The current value
     */
    boolean getBoolean(@NotNull String key, boolean defaultValue);

    /**
     * @param key          The setting, e.g. {@link #MESSAGE_CACHE_RETENTION_DAYS}
     * @param defaultValue Returned if the setting doesn't exist or isn't a number
     * @return The current value
     */
    double getNumber(@NotNull String key, double defaultValue);
}
