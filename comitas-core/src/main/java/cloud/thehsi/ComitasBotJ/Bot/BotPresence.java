package cloud.thehsi.ComitasBotJ.Bot;

import cloud.thehsi.ComitasBotJ.Main;
import net.dv8tion.jda.api.JDA;
import net.dv8tion.jda.api.OnlineStatus;
import net.dv8tion.jda.api.entities.Activity;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Locale;

/**
 * Applies the presence configured in server.properties ({@code bot-status}, {@code bot-activity-type}, {@code bot-activity-name}).
 */
public final class BotPresence {
    /**
     * Invisible isn't offered, the instance lock detects running instances by their online status
     */
    public static final @NotNull List<String> STATUSES = List.of("online", "idle", "dnd");
    public static final @NotNull List<String> ACTIVITY_TYPES = List.of("watching", "playing", "listening", "competing", "custom");

    private BotPresence() {
    }

    public static void apply(@Nullable JDA jda) {
        var conf = Main.confIfLoaded();
        if (jda == null || conf == null) return;

        jda.getPresence().setPresence(status(conf.botStatus.get()),
                activity(conf.botActivityType.get(), conf.botActivityName.get()));
    }

    @NotNull
    static OnlineStatus status(@NotNull String key) {
        return switch (key.strip().toLowerCase(Locale.ROOT)) {
            case "idle" -> OnlineStatus.IDLE;
            case "dnd" -> OnlineStatus.DO_NOT_DISTURB;
            default -> OnlineStatus.ONLINE;
        };
    }

    @Nullable
    static Activity activity(@NotNull String type, @NotNull String name) {
        if (name.isBlank()) return null;
        return switch (type.strip().toLowerCase(Locale.ROOT)) {
            case "playing" -> Activity.playing(name);
            case "listening" -> Activity.listening(name);
            case "competing" -> Activity.competing(name);
            case "custom" -> Activity.customStatus(name);
            default -> Activity.watching(name);
        };
    }
}
