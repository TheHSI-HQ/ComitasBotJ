package cloud.thehsi.ComitasBotJ.API.Discord.Channel;

import cloud.thehsi.ComitasBotJ.API.Discord.Channel.Attributes.ICategorizableChannel;
import cloud.thehsi.ComitasBotJ.API.Discord.Permission;
import cloud.thehsi.ComitasBotJ.API.Discord.RequiresBotPermission;
import cloud.thehsi.ComitasBotJ.API.Discord.User.Member;
import cloud.thehsi.ComitasBotJ.API.Discord.Voice.VoiceConnection;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Unmodifiable;

import java.util.List;

/**
 * Represents a voice or stage channel, including its text chat. Stage channels are {@link StageChannel}s.
 */
@SuppressWarnings("unused")
public interface VoiceChannel extends MessageChannel, GuildChannel, ICategorizableChannel {
    /**
     * Get the members currently connected to this channel
     *
     * @return The connected members
     */
    @Override
    @NotNull
    @Unmodifiable
    List<Member> getMembers();

    /**
     * Get the maximum amount of connected members
     *
     * @return The user limit, 0 if there is none
     */
    int getUserLimit();

    /**
     * Set the maximum amount of connected members
     *
     * @param limit The new amount of max members
     */
    @RequiresBotPermission(value = Permission.MANAGE_CHANNEL)
    void setUserLimit(int limit);

    /**
     * Is this a stage channel
     *
     * @return If this is a stage channel, it is a {@link StageChannel} then
     */
    boolean isStage();

    /**
     * Get the audio bitrate of this channel
     *
     * @return The bitrate in bits per second
     */
    int getBitrate();

    /**
     * Set the audio bitrate of this channel
     *
     * @param bitrate The bitrate in bits per second, 8000 up to the guild's boost limit (96000 without boosts)
     */
    @RequiresBotPermission(Permission.MANAGE_CHANNEL)
    void setBitrate(int bitrate);

    /**
     * Mark or unmark this channel as NSFW (age restricted)
     *
     * @param nsfw Is the channel NSFW
     */
    @RequiresBotPermission(Permission.MANAGE_CHANNEL)
    void setNSFW(boolean nsfw);

    /**
     * Connect the bot to this channel. Returns immediately, the connection is established in the background
     * (audio played before it is connected starts once it is), use
     * {@link VoiceConnection#awaitConnection(java.time.Duration)} to wait for it.
     * <p>
     * A guild has one voice connection, if the bot is connected to another channel of the guild already, it moves here.
     * In a stage channel the bot joins the audience, use {@link StageChannel#requestToSpeak()} to play audio.
     *
     * @return The voice connection
     * @throws cloud.thehsi.ComitasBotJ.API.Discord.Exceptions.MissingBotPermissionException If the bot lacks {@link Permission#CONNECT},
     *                                                                                       or {@link Permission#MOVE_MEMBERS} when the channel is full
     * @throws cloud.thehsi.ComitasBotJ.API.Discord.Voice.VoiceConnectionException           If voice isn't available on this server
     *                                                                                       (the DAVE encryption library couldn't be loaded)
     */
    @RequiresBotPermission(value = Permission.CONNECT, conditional = Permission.MOVE_MEMBERS)
    @NotNull
    VoiceConnection join();
}
