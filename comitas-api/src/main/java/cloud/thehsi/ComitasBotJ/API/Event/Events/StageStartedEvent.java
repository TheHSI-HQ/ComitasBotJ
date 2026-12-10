package cloud.thehsi.ComitasBotJ.API.Event.Events;

import cloud.thehsi.ComitasBotJ.API.Discord.Channel.StageChannel;
import cloud.thehsi.ComitasBotJ.API.Discord.Stage.StageInstance;
import org.jetbrains.annotations.NotNull;

/**
 * An {@link Event} triggered when a stage goes live (by anyone, including the bot)
 */
@SuppressWarnings("unused")
public interface StageStartedEvent extends Event {
    /**
     * @return The live stage
     */
    @NotNull
    StageInstance getStageInstance();

    /**
     * @return The channel the stage is live in
     */
    @NotNull
    StageChannel getChannel();
}
