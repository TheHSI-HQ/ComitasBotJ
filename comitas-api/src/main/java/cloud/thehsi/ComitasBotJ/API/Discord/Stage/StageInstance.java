package cloud.thehsi.ComitasBotJ.API.Discord.Stage;

import cloud.thehsi.ComitasBotJ.API.Discord.Channel.StageChannel;
import cloud.thehsi.ComitasBotJ.API.Discord.Guild.Guild;
import cloud.thehsi.ComitasBotJ.API.Discord.Permission;
import cloud.thehsi.ComitasBotJ.API.Discord.RequiresBotPermission;
import org.jetbrains.annotations.NotNull;

/**
 * A live stage, see {@link StageChannel#startStage(String)}
 */
@SuppressWarnings("unused")
public interface StageInstance {
    /**
     * @return The id of the stage instance
     */
    long getId();

    /**
     * @return The channel the stage is live in
     */
    @NotNull
    StageChannel getChannel();

    /**
     * @return The guild of the stage
     */
    @NotNull
    Guild getGuild();

    /**
     * @return The topic of the stage
     */
    @NotNull
    String getTopic();

    /**
     * Change the topic of the stage
     *
     * @param topic The new topic, 1-120 characters
     */
    @RequiresBotPermission(value = {Permission.MANAGE_CHANNEL, Permission.MUTE_MEMBERS, Permission.MOVE_MEMBERS})
    void setTopic(@NotNull String topic);

    /**
     * End the stage, the channel stays, but nobody can speak until it is started again
     */
    @RequiresBotPermission(value = {Permission.MANAGE_CHANNEL, Permission.MUTE_MEMBERS, Permission.MOVE_MEMBERS})
    void end();
}
