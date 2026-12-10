package cloud.thehsi.ComitasBotJ.API.Discord.Voice;

import cloud.thehsi.ComitasBotJ.API.Discord.User.User;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.time.Duration;

/**
 * A recording of a voice channel or a single user, see {@link VoiceConnection#recordChannel(Duration)}.
 * <p>
 * The audio is recorded as 48 kHz, 16 bit stereo PCM and kept in memory, until the recording is garbage collected.
 */
@SuppressWarnings("unused")
public interface Recording {
    /**
     * @return The recorded user, null if the whole channel is recorded
     */
    @Nullable
    User getUser();

    /**
     * @return Is the recording still running
     */
    boolean isRecording();

    /**
     * Stop the recording, the audio recorded so far is kept
     */
    void stop();

    /**
     * @return How much audio was recorded
     */
    @NotNull
    Duration getDuration();

    /**
     * @return When the recording stops at the latest
     */
    @NotNull
    Duration getMaxDuration();

    /**
     * Get the recorded audio as a WAV file, e.g. to upload it as an attachment or to play it with
     * {@link AudioSource#fromBytes(String, byte[])}. Works while the recording is running as well.
     *
     * @return The content of a WAV file (48 kHz, 16 bit, stereo)
     */
    byte[] toWav();

    /**
     * Get the recorded audio as raw samples
     *
     * @return 48 kHz, 16 bit signed big endian stereo PCM samples
     */
    byte[] toPcm();

    /**
     * Run code once the recording has stopped (by {@link #stop()}, the maximum duration or a disconnect),
     * immediately if it has already. The callback runs on a background thread.
     *
     * @param callback The code to run
     */
    void onFinish(@NotNull Runnable callback);
}
