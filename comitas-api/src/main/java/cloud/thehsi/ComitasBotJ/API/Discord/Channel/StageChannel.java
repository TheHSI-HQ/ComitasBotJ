package cloud.thehsi.ComitasBotJ.API.Discord.Channel;

import cloud.thehsi.ComitasBotJ.API.Discord.Permission;
import cloud.thehsi.ComitasBotJ.API.Discord.RequiresBotPermission;
import cloud.thehsi.ComitasBotJ.API.Discord.Stage.StageInstance;
import cloud.thehsi.ComitasBotJ.API.Discord.User.Member;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.Unmodifiable;

import java.util.List;

/**
 * Represents a stage channel, a voice channel with speakers and an audience.
 * <p>
 * A stage is live while it has a {@link StageInstance}, members join the audience and become speakers
 * once a stage moderator approves them.
 */
@SuppressWarnings("unused")
public interface StageChannel extends VoiceChannel {
    /**
     * Get the live stage of this channel
     *
     * @return The stage, or null if the stage isn't live
     */
    @Nullable
    StageInstance getStageInstance();

    /**
     * Start the stage (go live)
     *
     * @param topic The topic of the stage, 1-120 characters
     * @return The live stage
     * @throws IllegalStateException If the stage is live already
     */
    @RequiresBotPermission(value = {Permission.MANAGE_CHANNEL, Permission.MUTE_MEMBERS, Permission.MOVE_MEMBERS})
    @NotNull
    StageInstance startStage(@NotNull String topic);

    /**
     * Get the members, who are allowed to speak
     *
     * @return The speakers
     */
    @NotNull
    @Unmodifiable
    List<Member> getSpeakers();

    /**
     * Get the members, who listen
     *
     * @return The audience
     */
    @NotNull
    @Unmodifiable
    List<Member> getAudience();

    /**
     * Get the members of the audience, who raised their hand to speak
     *
     * @return The members requesting to speak, the earliest first
     */
    @NotNull
    @Unmodifiable
    List<Member> getRequestsToSpeak();

    /**
     * Let a member speak: approves their request to speak, or invites them to speak if they didn't request it
     *
     * @param member A member of the audience
     * @throws cloud.thehsi.ComitasBotJ.API.Discord.Exceptions.MemberNotInVoiceException If the member isn't in this channel
     */
    @RequiresBotPermission(Permission.MUTE_MEMBERS)
    void approveSpeaker(@NotNull Member member);

    /**
     * Move a speaker back to the audience, or decline their request to speak
     *
     * @param member A member of this channel
     * @throws cloud.thehsi.ComitasBotJ.API.Discord.Exceptions.MemberNotInVoiceException If the member isn't in this channel
     */
    @RequiresBotPermission(Permission.MUTE_MEMBERS)
    void moveToAudience(@NotNull Member member);

    /**
     * Let the bot speak, it has to be connected to this channel (see {@link #join()}).
     * <p>
     * With {@link Permission#MUTE_MEMBERS} the bot becomes a speaker immediately,
     * otherwise it raises its hand and a stage moderator has to approve it.
     */
    @RequiresBotPermission(anyOf = {Permission.MUTE_MEMBERS, Permission.REQUEST_TO_SPEAK})
    void requestToSpeak();

    /**
     * Move the bot back to the audience, or lower its raised hand
     */
    void cancelRequestToSpeak();
}
