package cloud.thehsi.ComitasBotJ.Bot;

import cloud.thehsi.ComitasBotJ.API.Bot.ServerSettings;
import cloud.thehsi.ComitasBotJ.App.DebugLogging;
import cloud.thehsi.ComitasBotJ.Main;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.Unmodifiable;

import java.util.Locale;
import java.util.Map;

public class InternalServerSettings implements ServerSettings {
    @Override
    public @NotNull @Unmodifiable Map<String, String> getAll() {
        DebugLogging.action();
        var conf = Main.confIfLoaded();
        return conf == null ? Map.of() : Map.copyOf(conf.snapshot());
    }

    @Override
    public @Nullable String getString(@NotNull String key) {
        DebugLogging.action(key);
        var conf = Main.confIfLoaded();
        return conf == null ? null : conf.getRaw(key);
    }

    @Override
    public boolean getBoolean(@NotNull String key, boolean defaultValue) {
        DebugLogging.action(key, defaultValue);
        String value = getString(key);
        if (value == null) return defaultValue;
        return switch (value.strip().toLowerCase(Locale.ROOT)) {
            case "true", "yes" -> true;
            case "false", "no" -> false;
            default -> defaultValue;
        };
    }

    @Override
    public double getNumber(@NotNull String key, double defaultValue) {
        DebugLogging.action(key, defaultValue);
        String value = getString(key);
        if (value == null) return defaultValue;
        try {
            return Double.parseDouble(value.strip());
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }
}
