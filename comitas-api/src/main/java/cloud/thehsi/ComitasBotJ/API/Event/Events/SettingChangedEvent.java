package cloud.thehsi.ComitasBotJ.API.Event.Events;

import cloud.thehsi.ComitasBotJ.API.Bot.ServerSettings;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * An {@link Event} triggered when the server owner changes a setting with the {@code settings} console command
 *
 * @see ServerSettings
 */
@SuppressWarnings("unused")
public interface SettingChangedEvent extends Event {
    /**
     * @return The changed setting, e.g. {@link ServerSettings#BOT_ACTIVITY_NAME}
     */
    @NotNull
    String getKey();

    /**
     * @return The value before the change, null if the setting didn't exist
     */
    @Nullable
    String getOldValue();

    /**
     * @return The new value
     */
    @NotNull
    String getNewValue();
}
