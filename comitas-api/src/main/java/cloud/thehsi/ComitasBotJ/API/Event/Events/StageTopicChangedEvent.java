package cloud.thehsi.ComitasBotJ.API.Event.Events;

import cloud.thehsi.ComitasBotJ.API.Discord.Stage.StageInstance;
import org.jetbrains.annotations.NotNull;

/**
 * An {@link Event} triggered when the topic of a live stage changes
 */
@SuppressWarnings("unused")
public interface StageTopicChangedEvent extends Event {
    /**
     * @return The live stage
     */
    @NotNull
    StageInstance getStageInstance();

    /**
     * @return The previous topic
     */
    @NotNull
    String getOldTopic();

    /**
     * @return The new topic
     */
    @NotNull
    String getNewTopic();
}
