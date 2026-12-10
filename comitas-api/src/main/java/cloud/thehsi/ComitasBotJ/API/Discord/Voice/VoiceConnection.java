package cloud.thehsi.ComitasBotJ.API.Discord.Voice;

import cloud.thehsi.ComitasBotJ.API.Discord.Channel.VoiceChannel;
import cloud.thehsi.ComitasBotJ.API.Discord.Guild.Guild;
import cloud.thehsi.ComitasBotJ.API.Discord.Permission;
import cloud.thehsi.ComitasBotJ.API.Discord.RequiresBotPermission;
import cloud.thehsi.ComitasBotJ.API.Discord.User.User;
import cloud.thehsi.ComitasBotJ.API.Plugin.PluginPermission;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.Unmodifiable;

import java.time.Duration;
import java.util.List;

/**
 * The bot's voice connection in a guild, see {@link VoiceChannel#join()}.
 * <p>
 * A guild has a single voice connection, shared by all plugins. Playing audio replaces what is playing,
 * recordings run next to each other. When a plugin is unloaded, its playback and recordings are stopped,
 * the connection is closed, if the plugin opened it.
 */
@SuppressWarnings("unused")
public interface VoiceConnection {
    /**
     * The longest a single recording can be, recordings are kept in memory (about 11 MB per minute)
     */
    @NotNull Duration MAX_RECORDING_DURATION = Duration.ofMinutes(15);

    /**
     * @return The guild of this connection
     */
    @NotNull
    Guild getGuild();

    /**
     * @return The channel the bot is connected to, null once disconnected
     */
    @Nullable
    VoiceChannel getChannel();

    /**
     * @return Is the connection established, false while connecting and after it was closed
     */
    boolean isConnected();

    /**
     * Wait until the connection is established.
     * <p>
     * Not possible in event handlers, commands and other interactions: they run on the thread, which receives
     * the connection details from Discord. Use a task of the {@link cloud.thehsi.ComitasBotJ.API.Scheduler.Scheduler}
     * there, or simply play audio right away, it starts once the bot is connected.
     *
     * @param timeout The longest to wait
     * @return True if connected, false if the timeout passed first
     * @throws VoiceConnectionException If the connection failed or was closed
     * @throws IllegalStateException    If called on Discord's event thread
     * @throws InterruptedException     If the thread was interrupted while waiting
     */
    boolean awaitConnection(@NotNull Duration timeout) throws InterruptedException;

    /**
     * Leave the voice channel, stops the playback and all recordings
     */
    void disconnect();

    /**
     * Play audio in the channel, replacing what is playing. Returns immediately, the audio plays in the background.
     *
     * @param source The audio to play
     * @return The playback, to pause, stop or wait for it
     * @throws IllegalStateException If the connection is closed
     */
    @RequiresBotPermission(Permission.SPEAK)
    @NotNull
    Playback play(@NotNull AudioSource source);

    /**
     * @return What is playing, null if nothing is
     */
    @Nullable
    Playback getPlayback();

    /**
     * Stop what is playing, if anything
     */
    void stopPlayback();

    /**
     * Record everyone in the channel, mixed into one track. Requires the {@link PluginPermission#VOICE_RECORDING} permission.
     * <p>
     * Only record people who agreed to it.
     *
     * @param maxDuration When the recording stops at the latest, up to {@link #MAX_RECORDING_DURATION}
     * @return The running recording
     * @throws SecurityException     If the plugin wasn't granted {@link PluginPermission#VOICE_RECORDING}
     * @throws IllegalStateException If the connection is closed
     */
    @NotNull
    Recording recordChannel(@NotNull Duration maxDuration);

    /**
     * Record a single user. Requires the {@link PluginPermission#VOICE_RECORDING} permission.
     * <p>
     * The time the user is silent is recorded as silence, so the recording matches the conversation.
     * Only record people who agreed to it.
     *
     * @param user        The user to record
     * @param maxDuration When the recording stops at the latest, up to {@link #MAX_RECORDING_DURATION}
     * @return The running recording
     * @throws SecurityException     If the plugin wasn't granted {@link PluginPermission#VOICE_RECORDING}
     * @throws IllegalStateException If the connection is closed
     */
    @NotNull
    Recording recordUser(@NotNull User user, @NotNull Duration maxDuration);

    /**
     * @return The recordings, which are still running
     */
    @NotNull
    @Unmodifiable
    List<Recording> getRecordings();
}
