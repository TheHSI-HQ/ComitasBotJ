package cloud.thehsi.ComitasBotJ.API.Discord.Voice;

import org.jetbrains.annotations.Nullable;

/**
 * Thrown if audio isn't in a format {@link AudioSource} supports
 */
public class UnsupportedAudioFormatException extends IllegalArgumentException {
    /**
     * @param message What isn't supported
     */
    public UnsupportedAudioFormatException(@Nullable String message) {
        super(message);
    }
}
