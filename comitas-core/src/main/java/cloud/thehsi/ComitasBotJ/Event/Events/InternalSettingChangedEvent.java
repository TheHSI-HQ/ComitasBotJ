package cloud.thehsi.ComitasBotJ.Event.Events;

import cloud.thehsi.ComitasBotJ.API.Event.Events.SettingChangedEvent;
import cloud.thehsi.ComitasBotJ.App.DebugLogging;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public record InternalSettingChangedEvent(@NotNull String key, @Nullable String oldValue,
                                          @NotNull String newValue) implements SettingChangedEvent {
    @Override
    public @NotNull String getKey() {
        DebugLogging.action();
        return key;
    }

    @Override
    public @Nullable String getOldValue() {
        DebugLogging.action();
        return oldValue;
    }

    @Override
    public @NotNull String getNewValue() {
        DebugLogging.action();
        return newValue;
    }
}
