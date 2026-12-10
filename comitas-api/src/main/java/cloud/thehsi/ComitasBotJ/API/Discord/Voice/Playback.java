package cloud.thehsi.ComitasBotJ.API.Discord.Voice;

import org.jetbrains.annotations.NotNull;

import java.time.Duration;

/**
 * Audio playing in a voice channel, see {@link VoiceConnection#play(AudioSource)}
 */
@SuppressWarnings("unused")
public interface Playback {
    /**
     * @return The audio, which is played
     */
    @NotNull
    AudioSource getSource();

    /**
     * @return How much of the audio was played
     */
    @NotNull
    Duration getPosition();

    /**
     * @return Is the playback paused
     */
    boolean isPaused();

    /**
     * Pause or resume the playback
     *
     * @param paused Should the playback be paused
     */
    void setPaused(boolean paused);

    /**
     * Stop the playback, it can't be resumed afterward
     */
    void stop();

    /**
     * @return Has the playback ended (played completely, stopped, replaced or disconnected)
     */
    boolean isFinished();

    /**
     * Run code once the playback has ended, immediately if it has already.
     * The callback runs on a background thread.
     *
     * @param callback The code to run
     */
    void onFinish(@NotNull Runnable callback);

    /**
     * Wait for the playback to end
     *
     * @param timeout The longest to wait
     * @return True if the playback has ended, false if the timeout passed first
     * @throws InterruptedException If the thread was interrupted while waiting
     */
    boolean awaitFinish(@NotNull Duration timeout) throws InterruptedException;
}
