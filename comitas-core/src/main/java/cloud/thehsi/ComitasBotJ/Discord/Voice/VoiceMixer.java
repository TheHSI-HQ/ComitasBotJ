package cloud.thehsi.ComitasBotJ.Discord.Voice;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Feeds the recordings of a voice connection, one 20 ms frame per {@link #tick(List)}.
 * <p>
 * JDA hands out received audio the moment a packet arrives, network jitter makes it come in bursts. Each user
 * gets a small jitter buffer instead: playout starts once {@link #JITTER_FRAMES} frames are buffered, and every tick
 * takes one frame per user (silence while a user doesn't speak). That keeps the timing exact and the speech
 * continuous. JDA's own mixer (combined audio) isn't used, it only starts if the receive handler wants combined
 * audio when the connection is set up.
 */
final class VoiceMixer {
    /**
     * Frames buffered before a user's audio plays out (60 ms), absorbs network jitter
     */
    static final int JITTER_FRAMES = 3;
    /**
     * Frames kept at most per user (1 s), older ones are dropped if a user sends faster than real time
     */
    static final int MAX_BUFFERED_FRAMES = 50;
    private static final byte @NotNull [] SILENCE = new byte[InternalAudioSource.FRAME_BYTES];

    private final @NotNull Map<Long, Buffer> buffers = new HashMap<>();

    /**
     * Adds up the samples, clipping instead of overflowing
     */
    static byte @NotNull [] mix(@NotNull Iterable<byte[]> frames) {
        byte @Nullable [] single = null;
        int count = 0;
        int[] sums = new int[InternalAudioSource.FRAME_BYTES / 2];
        for (byte[] frame : frames) {
            single = frame;
            count++;
            for (int i = 0; i + 1 < frame.length && i / 2 < sums.length; i += 2)
                sums[i / 2] += (short) ((frame[i] << 8) | (frame[i + 1] & 0xFF));
        }
        if (count == 0) return SILENCE;
        if (count == 1) return single;

        byte[] mixed = new byte[InternalAudioSource.FRAME_BYTES];
        for (int i = 0; i < sums.length; i++) {
            int sample = Math.clamp(sums[i], Short.MIN_VALUE, Short.MAX_VALUE);
            mixed[i * 2] = (byte) (sample >> 8);
            mixed[i * 2 + 1] = (byte) sample;
        }
        return mixed;
    }

    /**
     * Buffers a user's received audio
     *
     * @param frame 20 ms of 48 kHz 16 bit big endian stereo PCM
     */
    synchronized void receive(long userId, byte @NotNull [] frame) {
        Buffer buffer = buffers.computeIfAbsent(userId, id -> new Buffer());
        buffer.frames.addLast(frame);
        while (buffer.frames.size() > MAX_BUFFERED_FRAMES) buffer.frames.removeFirst();
    }

    /**
     * Takes the next 20 ms of every user and appends them to the recordings
     */
    void tick(@NotNull List<InternalRecording> recordings) {
        Map<Long, byte[]> frames = new HashMap<>();
        synchronized (this) {
            for (Map.Entry<Long, Buffer> entry : buffers.entrySet()) {
                Buffer buffer = entry.getValue();
                if (!buffer.playing && buffer.frames.size() >= JITTER_FRAMES) buffer.playing = true;
                if (!buffer.playing) continue;

                byte[] frame = buffer.frames.pollFirst();
                // Ran dry, the user stopped speaking (or packets were lost), buffer again before playing on
                if (frame == null) buffer.playing = false;
                else frames.put(entry.getKey(), frame);
            }
            buffers.values().removeIf(buffer -> !buffer.playing && buffer.frames.isEmpty());
        }

        byte[] mixed = null;
        for (InternalRecording recording : recordings) {
            if (recording.userId() != 0) {
                recording.append(frames.getOrDefault(recording.userId(), SILENCE));
                continue;
            }
            if (mixed == null) mixed = mix(frames.values());
            recording.append(mixed);
        }
    }

    synchronized void clear() {
        buffers.clear();
    }

    private static final class Buffer {
        final @NotNull ArrayDeque<byte[]> frames = new ArrayDeque<>();
        boolean playing;
    }
}
