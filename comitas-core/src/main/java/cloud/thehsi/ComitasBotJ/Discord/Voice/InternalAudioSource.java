package cloud.thehsi.ComitasBotJ.Discord.Voice;

import cloud.thehsi.ComitasBotJ.API.Discord.Voice.AudioSource;
import cloud.thehsi.ComitasBotJ.API.Discord.Voice.UnsupportedAudioFormatException;
import cloud.thehsi.ComitasBotJ.App.DebugLogging;
import cloud.thehsi.ComitasBotJ.Discord.Message.Attachment.OggOpusAnalyzer;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.Unmodifiable;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.UnsupportedAudioFileException;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;

/**
 * Audio decoded into what Discord gets sent: 20 ms frames of 48 kHz 16 bit big endian stereo PCM (JDA encodes them),
 * or 20 ms Opus packets, which are sent as they are.
 */
public final class InternalAudioSource implements AudioSource {
    public static final int SAMPLE_RATE = 48_000;
    public static final int CHANNELS = 2;
    public static final int BYTES_PER_SAMPLE = 2;
    public static final int BYTES_PER_SECOND = SAMPLE_RATE * CHANNELS * BYTES_PER_SAMPLE;
    /**
     * One 20 ms frame of PCM
     */
    public static final int FRAME_BYTES = BYTES_PER_SECOND / 50;
    public static final @NotNull AudioFormat PCM_FORMAT = new AudioFormat(SAMPLE_RATE, 16, CHANNELS, true, true);
    private static final double FRAME_MS = 20;

    private final @NotNull String name;
    private final @NotNull String format;
    /**
     * PCM samples, null for Opus
     */
    private final byte @Nullable [] pcm;
    /**
     * Opus packets, null for PCM
     */
    private final @Nullable
    @Unmodifiable List<byte[]> opusFrames;

    private InternalAudioSource(@NotNull String name, @NotNull String format, byte @Nullable [] pcm,
                                @Nullable List<byte[]> opusFrames) {
        this.name = name;
        this.format = format;
        this.pcm = pcm;
        this.opusFrames = opusFrames == null ? null : List.copyOf(opusFrames);
    }

    /**
     * @throws UnsupportedAudioFormatException If the format isn't supported
     */
    @NotNull
    public static InternalAudioSource decode(@NotNull String name, byte[] data) {
        if (data.length >= 4 && "OggS".equals(new String(data, 0, 4, StandardCharsets.US_ASCII)))
            return decodeOggOpus(name, data);
        return decodeSampled(name, data);
    }

    @NotNull
    private static InternalAudioSource decodeOggOpus(@NotNull String name, byte[] data) {
        List<byte[]> packets;
        try {
            packets = OggOpusAnalyzer.audioPackets(data);
        } catch (IllegalArgumentException | IndexOutOfBoundsException e) {
            throw new UnsupportedAudioFormatException(name + " isn't a valid Ogg Opus file");
        }
        if (packets.isEmpty()) throw new UnsupportedAudioFormatException(name + " doesn't contain any audio");
        for (byte[] packet : packets)
            if (OggOpusAnalyzer.packetDurationMs(packet) != FRAME_MS)
                throw new UnsupportedAudioFormatException(name + " uses " + OggOpusAnalyzer.packetDurationMs(packet)
                        + " ms Opus frames, only 20 ms frames can be played (e.g. opusenc --framesize 20)");
        return new InternalAudioSource(name, "Ogg Opus", null, packets);
    }

    @NotNull
    private static InternalAudioSource decodeSampled(@NotNull String name, byte[] data) {
        try (AudioInputStream input = AudioSystem.getAudioInputStream(new ByteArrayInputStream(data))) {
            String type = AudioSystem.getAudioFileFormat(new ByteArrayInputStream(data)).getType().toString();
            AudioFormat source = input.getFormat();
            if (source.getChannels() < 1)
                throw new UnsupportedAudioFormatException(name + " has no audio channels");

            // Decoded to 16 bit at the original rate and channel count (sign, size and endianness conversions
            // are always supported), the resampling and channel mapping are done here
            AudioFormat decoded = new AudioFormat(source.getSampleRate(), 16, source.getChannels(), true, true);
            byte[] samples;
            try (AudioInputStream converted = AudioSystem.getAudioInputStream(decoded, input)) {
                samples = converted.readAllBytes();
            } catch (IllegalArgumentException e) {
                throw new UnsupportedAudioFormatException(name + " uses " + source.getEncoding()
                        + ", which can't be converted to PCM");
            }
            return new InternalAudioSource(name, type,
                    toOutputFormat(samples, source.getSampleRate(), source.getChannels()), null);
        } catch (UnsupportedAudioFileException e) {
            throw new UnsupportedAudioFormatException(name + " isn't a supported audio file, play WAV, AIFF, AU or Ogg Opus files");
        } catch (IOException e) {
            throw new UnsupportedAudioFormatException(name + " couldn't be read: " + e.getMessage());
        }
    }

    /**
     * Resamples (linear interpolation) and maps the channels (mono is duplicated, only the first two are kept)
     *
     * @param samples 16 bit big endian PCM
     * @return 48 kHz 16 bit big endian stereo PCM
     */
    static byte[] toOutputFormat(byte[] samples, float sampleRate, int channels) {
        int frameSize = channels * BYTES_PER_SAMPLE;
        int inputFrames = samples.length / frameSize;
        if (inputFrames == 0) return new byte[0];

        long outputFrames = Math.max(1, Math.round(inputFrames * (double) SAMPLE_RATE / sampleRate));
        if (outputFrames * CHANNELS * BYTES_PER_SAMPLE > Integer.MAX_VALUE - 8)
            throw new UnsupportedAudioFormatException("The audio is too long");

        byte[] output = new byte[(int) (outputFrames * CHANNELS * BYTES_PER_SAMPLE)];
        double step = sampleRate / SAMPLE_RATE;
        for (int frame = 0; frame < outputFrames; frame++) {
            double position = frame * step;
            int index = (int) position;
            double fraction = position - index;
            int next = Math.min(index + 1, inputFrames - 1);
            index = Math.min(index, inputFrames - 1);

            for (int channel = 0; channel < CHANNELS; channel++) {
                int sourceChannel = Math.min(channel, channels - 1);
                int a = sample(samples, index * frameSize + sourceChannel * BYTES_PER_SAMPLE);
                int b = sample(samples, next * frameSize + sourceChannel * BYTES_PER_SAMPLE);
                int value = (int) Math.round(a + (b - a) * fraction);
                int offset = (frame * CHANNELS + channel) * BYTES_PER_SAMPLE;
                output[offset] = (byte) (value >> 8);
                output[offset + 1] = (byte) value;
            }
        }
        return output;
    }

    private static int sample(byte[] samples, int offset) {
        return (short) ((samples[offset] << 8) | (samples[offset + 1] & 0xFF));
    }

    public boolean isOpus() {
        return opusFrames != null;
    }

    /**
     * @return The amount of 20 ms frames
     */
    public int frameCount() {
        if (opusFrames != null) return opusFrames.size();
        assert pcm != null;
        return (pcm.length + FRAME_BYTES - 1) / FRAME_BYTES;
    }

    /**
     * @param index The frame, 0 to {@link #frameCount()} - 1
     * @return An Opus packet, or 20 ms of PCM (the last frame is padded with silence)
     */
    public byte[] frame(int index) {
        if (opusFrames != null) return opusFrames.get(index);
        assert pcm != null;
        byte[] frame = new byte[FRAME_BYTES];
        int start = index * FRAME_BYTES;
        System.arraycopy(pcm, start, frame, 0, Math.min(FRAME_BYTES, pcm.length - start));
        return frame;
    }

    @Override
    public @NotNull String getName() {
        DebugLogging.action();
        return name;
    }

    @Override
    public @NotNull String getFormat() {
        DebugLogging.action();
        return format;
    }

    @Override
    public @NotNull Duration getDuration() {
        DebugLogging.action();
        if (pcm != null) return Duration.ofNanos(pcm.length * 1_000_000_000L / BYTES_PER_SECOND);
        return Duration.ofMillis((long) (frameCount() * FRAME_MS));
    }

    @Override
    @NotNull
    public String toString() {
        return "InternalAudioSource{" + name + ", " + format + "}";
    }
}
