package cloud.thehsi.ComitasBotJ.Event.Events;

import cloud.thehsi.ComitasBotJ.API.Discord.Channel.StageChannel;
import cloud.thehsi.ComitasBotJ.API.Discord.Stage.StageInstance;
import cloud.thehsi.ComitasBotJ.API.Event.Events.StageEndedEvent;
import cloud.thehsi.ComitasBotJ.API.Event.Events.StageStartedEvent;
import cloud.thehsi.ComitasBotJ.API.Event.Events.StageTopicChangedEvent;
import cloud.thehsi.ComitasBotJ.App.DebugLogging;
import org.jetbrains.annotations.NotNull;

/**
 * The stage instance events
 */
public final class InternalStageEvents {
    private InternalStageEvents() {
    }

    public record Started(@NotNull StageInstance stageInstance) implements StageStartedEvent {
        @Override
        public @NotNull StageInstance getStageInstance() {
            DebugLogging.action();
            return stageInstance;
        }

        @Override
        public @NotNull StageChannel getChannel() {
            DebugLogging.action();
            return stageInstance.getChannel();
        }
    }

    public record Ended(@NotNull StageChannel channel, @NotNull String topic) implements StageEndedEvent {
        @Override
        public @NotNull StageChannel getChannel() {
            DebugLogging.action();
            return channel;
        }

        @Override
        public @NotNull String getTopic() {
            DebugLogging.action();
            return topic;
        }
    }

    public record TopicChanged(@NotNull StageInstance stageInstance, @NotNull String oldTopic,
                               @NotNull String newTopic) implements StageTopicChangedEvent {
        @Override
        public @NotNull StageInstance getStageInstance() {
            DebugLogging.action();
            return stageInstance;
        }

        @Override
        public @NotNull String getOldTopic() {
            DebugLogging.action();
            return oldTopic;
        }

        @Override
        public @NotNull String getNewTopic() {
            DebugLogging.action();
            return newTopic;
        }
    }
}
