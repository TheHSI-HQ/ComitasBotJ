package cloud.thehsi.ComitasBotJ.Discord.Stage;

import cloud.thehsi.ComitasBotJ.API.Discord.Channel.StageChannel;
import cloud.thehsi.ComitasBotJ.API.Discord.Guild.Guild;
import cloud.thehsi.ComitasBotJ.API.Discord.Stage.StageInstance;
import cloud.thehsi.ComitasBotJ.App.DebugLogging;
import cloud.thehsi.ComitasBotJ.Discord.Channel.InternalStageChannel;
import cloud.thehsi.ComitasBotJ.Discord.Guild.InternalGuild;
import org.jetbrains.annotations.NotNull;

public record InternalStageInstance(
        @NotNull net.dv8tion.jda.api.entities.StageInstance instance) implements StageInstance {
    @Override
    public long getId() {
        DebugLogging.action();
        return instance.getIdLong();
    }

    @Override
    public @NotNull StageChannel getChannel() {
        DebugLogging.action();
        return new InternalStageChannel(instance.getChannel());
    }

    @Override
    public @NotNull Guild getGuild() {
        DebugLogging.action();
        return new InternalGuild(instance.getGuild());
    }

    @Override
    public @NotNull String getTopic() {
        DebugLogging.action();
        return instance.getTopic();
    }

    @Override
    public void setTopic(@NotNull String topic) {
        DebugLogging.action(topic);
        instance.getManager().setTopic(topic).complete();
    }

    @Override
    public void end() {
        DebugLogging.action();
        instance.delete().complete();
    }
}
