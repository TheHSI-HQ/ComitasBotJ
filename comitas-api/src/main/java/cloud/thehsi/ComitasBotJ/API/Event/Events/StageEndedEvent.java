package cloud.thehsi.ComitasBotJ.API.Event.Events;

import cloud.thehsi.ComitasBotJ.API.Discord.Channel.StageChannel;
import org.jetbrains.annotations.NotNull;

/**
 * An {@link Event} triggered when a stage ends (by anyone, including the bot)
 */
@SuppressWarnings("unused")
public interface StageEndedEvent extends Event {
    /**
     * @return The channel the stage was live in
     */
    @NotNull
    StageChannel getChannel();

    /**
     * @return The topic the stage had
     */
    @NotNull
    String getTopic();
}
