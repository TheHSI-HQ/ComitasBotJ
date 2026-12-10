package cloud.thehsi.ComitasBotJ.Discord.Voice;

import cloud.thehsi.ComitasBotJ.API.Discord.User.User;
import cloud.thehsi.ComitasBotJ.API.Discord.Voice.Recording;
import cloud.thehsi.ComitasBotJ.API.Plugin.Plugin;
import cloud.thehsi.ComitasBotJ.App.DebugLogging;
import cloud.thehsi.ComitasBotJ.Discord.User.InternalUser;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import javax.sound.sampled.AudioFileFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.time.Duration;

/**
 * Records 48 kHz 16 bit big endian stereo PCM.
 * <p>
 * The connection's {@link VoiceMixer} appends exactly one 20 ms frame per tick (silence, if nobody speaks),
 * so the recording keeps the timing of the conversation and ends after its maximum duration.
 */
public final class InternalRecording implements Recording {
    private final @Nullable net.dv8tion.jda.api.entities.User user;
    private final @NotNull Duration maxDuration;
    private final long maxBytes;
    private final @Nullable Plugin owner;
    private final @NotNull VoiceCallbacks callbacks = new VoiceCallbacks();
    private final @NotNull ByteArrayOutputStream pcm = new ByteArrayOutputStream();

    InternalRecording(@Nullable net.dv8tion.jda.api.entities.User user, @NotNull Duration maxDuration, @Nullable Plugin owner) {
        this.user = user;
        this.maxDuration = maxDuration;
        // At least one frame, rounded down to whole frames
        this.maxBytes = Math.max(1, maxDuration.toMillis() / 20) * InternalAudioSource.FRAME_BYTES;
        this.owner = owner;
    }

    @Nullable
    Plugin owner() {
        return owner;
    }

    /**
     * @return The recorded user's id, 0 for channel recordings
     */
    long userId() {
        return user == null ? 0 : user.getIdLong();
    }

    /**
     * Appends the next 20 ms, stops the recording once the maximum duration is reached
     *
     * @param frame 20 ms of 48 kHz 16 bit big endian stereo PCM
     */
    void append(byte[] frame) {
        boolean full;
        synchronized (pcm) {
            if (callbacks.isFinished()) return;
            pcm.write(frame, 0, (int) Math.min(frame.length, maxBytes - pcm.size()));
            full = pcm.size() >= maxBytes;
        }
        if (full) stop();
    }

    @Override
    public @Nullable User getUser() {
        DebugLogging.action();
        return user == null ? null : new InternalUser(user);
    }

    @Override
    public boolean isRecording() {
        DebugLogging.action();
        return !callbacks.isFinished();
    }

    @Override
    public void stop() {
        DebugLogging.action();
        // Waits for an append in progress, so the callbacks see the complete recording
        synchronized (pcm) {
            if (callbacks.isFinished()) return;
        }
        callbacks.finish();
    }

    @Override
    public @NotNull Duration getDuration() {
        DebugLogging.action();
        synchronized (pcm) {
            return Duration.ofMillis(pcm.size() * 1000L / InternalAudioSource.BYTES_PER_SECOND);
        }
    }

    @Override
    public @NotNull Duration getMaxDuration() {
        DebugLogging.action();
        return maxDuration;
    }

    @Override
    public byte[] toWav() {
        DebugLogging.action();
        byte[] samples = toPcm();
        AudioInputStream stream = new AudioInputStream(new ByteArrayInputStream(samples), InternalAudioSource.PCM_FORMAT,
                samples.length / InternalAudioSource.PCM_FORMAT.getFrameSize());
        ByteArrayOutputStream wav = new ByteArrayOutputStream(samples.length + 64);
        try {
            AudioSystem.write(stream, AudioFileFormat.Type.WAVE, wav);
        } catch (IOException e) {
            throw new UncheckedIOException("Couldn't write the recording as WAV", e);
        }
        return wav.toByteArray();
    }

    @Override
    public byte[] toPcm() {
        DebugLogging.action();
        synchronized (pcm) {
            return pcm.toByteArray();
        }
    }

    @Override
    public void onFinish(@NotNull Runnable callback) {
        DebugLogging.action(callback);
        callbacks.add(callback);
    }

    @Override
    @NotNull
    public String toString() {
        return "InternalRecording{user=" + (user == null ? "channel" : user.getName()) + ", bytes=" + pcm.size() + "}";
    }
}
