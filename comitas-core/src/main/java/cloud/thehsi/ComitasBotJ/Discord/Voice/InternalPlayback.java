package cloud.thehsi.ComitasBotJ.Discord.Voice;

import cloud.thehsi.ComitasBotJ.API.Discord.Voice.AudioSource;
import cloud.thehsi.ComitasBotJ.API.Discord.Voice.Playback;
import cloud.thehsi.ComitasBotJ.API.Plugin.Plugin;
import cloud.thehsi.ComitasBotJ.App.DebugLogging;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.time.Duration;
import java.util.concurrent.TimeUnit;

public final class InternalPlayback implements Playback {
    private final @NotNull InternalAudioSource source;
    private final @Nullable Plugin owner;
    private final @NotNull VoiceCallbacks callbacks = new VoiceCallbacks();
    private volatile int position;
    private volatile boolean paused;

    InternalPlayback(@NotNull InternalAudioSource source, @Nullable Plugin owner) {
        this.source = source;
        this.owner = owner;
    }

    @Nullable
    Plugin owner() {
        return owner;
    }

    boolean isOpus() {
        return source.isOpus();
    }

    /**
     * @return Can a frame be sent right now
     */
    boolean canProvide() {
        return !paused && !callbacks.isFinished() && position < source.frameCount();
    }

    /**
     * @return The next 20 ms, null if the playback is paused or over
     */
    byte @Nullable [] nextFrame() {
        if (!canProvide()) return null;
        byte[] frame = source.frame(position++);
        if (position >= source.frameCount()) finish();
        return frame;
    }

    void finish() {
        callbacks.finish();
    }

    @Override
    public @NotNull AudioSource getSource() {
        DebugLogging.action();
        return source;
    }

    @Override
    public @NotNull Duration getPosition() {
        DebugLogging.action();
        return Duration.ofMillis(position * 20L);
    }

    @Override
    public boolean isPaused() {
        DebugLogging.action();
        return paused;
    }

    @Override
    public void setPaused(boolean paused) {
        DebugLogging.action(paused);
        this.paused = paused;
    }

    @Override
    public void stop() {
        DebugLogging.action();
        finish();
    }

    @Override
    public boolean isFinished() {
        DebugLogging.action();
        return callbacks.isFinished();
    }

    @Override
    public void onFinish(@NotNull Runnable callback) {
        DebugLogging.action(callback);
        callbacks.add(callback);
    }

    @Override
    public boolean awaitFinish(@NotNull Duration timeout) throws InterruptedException {
        DebugLogging.action(timeout);
        return callbacks.latch().await(timeout.toNanos(), TimeUnit.NANOSECONDS);
    }
}
