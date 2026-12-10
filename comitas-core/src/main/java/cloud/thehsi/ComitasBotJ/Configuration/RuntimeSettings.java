package cloud.thehsi.ComitasBotJ.Configuration;

import cloud.thehsi.ComitasBotJ.Bot.BotPresence;
import cloud.thehsi.ComitasBotJ.Discord.DiscordAPI;
import cloud.thehsi.ComitasBotJ.Discord.Message.Cache.InternalMessageCache;
import cloud.thehsi.ComitasBotJ.Event.EventManager;
import cloud.thehsi.ComitasBotJ.Event.Events.InternalSettingChangedEvent;
import cloud.thehsi.ComitasBotJ.Main;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.Unmodifiable;

import java.io.IOException;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

/**
 * The settings of server.properties, which can be changed while the bot is running ({@code settings} console command).
 * <p>
 * Values are validated and normalized before they are saved, settings the running bot can pick up are applied immediately.
 */
public final class RuntimeSettings {
    private static final @NotNull Runnable NOTHING = () -> {
    };
    private static final @NotNull Runnable PRESENCE = () -> BotPresence.apply(DiscordAPI.nullableApi());
    private static final @NotNull Runnable MESSAGE_CACHE = () -> InternalMessageCache.get().applySettings();

    private static final @NotNull
    @Unmodifiable List<Setting> SETTINGS = List.of(
            new Setting("enabled", "Starts the bot at all", Type.BOOLEAN, List.of(), "true", Apply.RESTART, NOTHING),
            new Setting("load-plugins", "Loads plugins", Type.BOOLEAN, List.of(), "true", Apply.RELOAD, NOTHING),
            new Setting("allowed-plugins", "Comma separated plugin names or uuids (optionally with !sha256=HASH), * for all",
                    Type.STRING, List.of(), "*", Apply.RELOAD, NOTHING),
            new Setting("bot-activity-name", "The bot's activity, empty for none", Type.STRING, List.of(), "ComitasBotJ",
                    Apply.LIVE, PRESENCE),
            new Setting("bot-activity-type", "How the activity is shown", Type.CHOICE, BotPresence.ACTIVITY_TYPES, "watching",
                    Apply.LIVE, PRESENCE),
            new Setting("bot-status", "The bot's online status", Type.CHOICE, BotPresence.STATUSES, "online",
                    Apply.LIVE, PRESENCE),
            new Setting("plugin-permission-default", "What new plugins are granted without asking", Type.CHOICE,
                    List.of("ask", "all", "required", "none"), "ask", Apply.LIVE, NOTHING),
            new Setting("prune-guild-commands", "Removes guild commands no plugin registered", Type.BOOLEAN, List.of(), "false",
                    Apply.RELOAD, NOTHING),
            new Setting("plugin-data-quota-mb", "Maximum size of each plugin's data folder in MB, 0 for no limit", Type.NUMBER,
                    List.of(), "0.0", Apply.RELOAD, NOTHING),
            new Setting("compatibility-layer", "Runs plugins built for older API versions", Type.BOOLEAN, List.of(), "true",
                    Apply.RELOAD, NOTHING),
            new Setting("message-cache", "Stores messages, so edited and deleted messages keep their content", Type.BOOLEAN,
                    List.of(), "false", Apply.LIVE, MESSAGE_CACHE),
            new Setting("message-cache-retention-days", "Days after which cached messages are removed", Type.NUMBER, List.of(),
                    "7.0", Apply.LIVE, MESSAGE_CACHE)
    );

    private static volatile @Nullable EventManager eventManager;

    private RuntimeSettings() {
    }

    public static void setEventManager(@NotNull EventManager eventManager) {
        RuntimeSettings.eventManager = eventManager;
    }

    @NotNull
    @Unmodifiable
    public static List<Setting> all() {
        return SETTINGS;
    }

    @Nullable
    public static Setting get(@NotNull String key) {
        String normalized = key.strip().toLowerCase(Locale.ROOT);
        return SETTINGS.stream().filter(setting -> setting.key().equals(normalized)).findFirst().orElse(null);
    }

    /**
     * Validates, saves and applies a new value.
     *
     * @return The saved (normalized) value
     * @throws IllegalArgumentException If the setting doesn't exist or the value isn't valid
     * @throws IOException              If server.properties couldn't be written
     */
    @NotNull
    public static String set(@NotNull String key, @NotNull String value) throws IOException {
        Setting setting = get(key);
        if (setting == null) throw new IllegalArgumentException("Unknown setting '" + key + "'");

        String normalized = setting.normalize(value);
        var conf = Main.conf();
        String old = conf.getRaw(setting.key());
        conf.setRaw(setting.key(), normalized);
        try {
            conf.save();
        } catch (IOException e) {
            if (old != null) conf.setRaw(setting.key(), old);
            throw e;
        }

        if (Objects.equals(old, normalized)) return normalized;
        setting.onChange().run();

        EventManager events = eventManager;
        if (events != null) events.callEvent(new InternalSettingChangedEvent(setting.key(), old, normalized));
        return normalized;
    }

    public enum Type {
        BOOLEAN, NUMBER, STRING, CHOICE
    }

    public enum Apply {
        LIVE("applies immediately"),
        RELOAD("applies on the next reload"),
        RESTART("applies after a restart");

        private final @NotNull String description;

        Apply(@NotNull String description) {
            this.description = description;
        }

        @NotNull
        public String description() {
            return description;
        }
    }

    /**
     * @param choices  The allowed values of a {@link Type#CHOICE}
     * @param onChange Applies the new value, run after it was saved
     */
    public record Setting(@NotNull String key, @NotNull String description, @NotNull Type type,
                          @NotNull @Unmodifiable List<String> choices, @NotNull String defaultValue,
                          @NotNull Apply apply, @NotNull Runnable onChange) {
        /**
         * @return The value as it is stored
         * @throws IllegalArgumentException If the value isn't valid for this setting
         */
        @NotNull
        public String normalize(@NotNull String value) {
            String stripped = value.strip();
            return switch (type) {
                case BOOLEAN -> switch (stripped.toLowerCase(Locale.ROOT)) {
                    case "true", "yes", "on" -> "true";
                    case "false", "no", "off" -> "false";
                    default ->
                            throw new IllegalArgumentException(key + " must be true or false, not '" + stripped + "'");
                };
                case NUMBER -> {
                    double number;
                    try {
                        number = Double.parseDouble(stripped);
                    } catch (NumberFormatException e) {
                        throw new IllegalArgumentException(key + " must be a number, not '" + stripped + "'");
                    }
                    if (number < 0 || !Double.isFinite(number))
                        throw new IllegalArgumentException(key + " must be 0 or greater");
                    yield Double.toString(number);
                }
                case CHOICE -> {
                    String lower = stripped.toLowerCase(Locale.ROOT);
                    if (!choices.contains(lower))
                        throw new IllegalArgumentException(key + " must be one of " + String.join(", ", choices)
                                + ", not '" + stripped + "'");
                    yield lower;
                }
                case STRING -> stripped;
            };
        }

        /**
         * @return Values to suggest on the console
         */
        @NotNull
        public List<String> suggestions() {
            return switch (type) {
                case BOOLEAN -> List.of("true", "false");
                case CHOICE -> choices;
                default -> List.of(defaultValue);
            };
        }
    }
}
