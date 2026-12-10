package cloud.thehsi.ComitasBotJ.API.Discord.Voice;

import cloud.thehsi.ComitasBotJ.API.Bot.Comitas;
import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.nio.file.Path;
import java.time.Duration;

/**
 * Audio, which can be played in a voice channel, see {@link VoiceConnection#play(AudioSource)}.
 * <p>
 * Supported formats:
 * <ul>
 *     <li>WAV, AIFF and AU with PCM samples, any sample rate and 1 or 2 channels (converted to 48 kHz stereo)</li>
 *     <li>Ogg Opus with 20 ms frames (the default of most encoders, e.g. {@code opusenc} or {@code ffmpeg -c:a libopus}),
 *     played without re-encoding</li>
 * </ul>
 * Convert other formats (MP3, AAC, FLAC, ...) to one of these first. The whole file is loaded into memory.
 */
@SuppressWarnings("unused")
public interface AudioSource {
    /**
     * Load an audio file, the format is detected from its content
     *
     * @param path The file, e.g. in the plugin's data folder
     * @return The audio
     * @throws IOException                     If the file can't be read
     * @throws UnsupportedAudioFormatException If the format isn't supported
     */
    @NotNull
    static AudioSource fromFile(@NotNull Path path) throws IOException {
        return Comitas.getUtilityBackend().createAudioSource(path);
    }

    /**
     * Load audio from memory, the format is detected from the content
     *
     * @param name A name for the audio, e.g. the file name, used in log messages
     * @param data The content of an audio file
     * @return The audio
     * @throws UnsupportedAudioFormatException If the format isn't supported
     */
    @NotNull
    static AudioSource fromBytes(@NotNull String name, byte[] data) {
        return Comitas.getUtilityBackend().createAudioSource(name, data);
    }

    /**
     * @return The name of the audio, e.g. the file name
     */
    @NotNull
    String getName();

    /**
     * @return The detected format, e.g. {@code WAVE} or {@code Ogg Opus}
     */
    @NotNull
    String getFormat();

    /**
     * @return How long the audio plays
     */
    @NotNull
    Duration getDuration();
}
