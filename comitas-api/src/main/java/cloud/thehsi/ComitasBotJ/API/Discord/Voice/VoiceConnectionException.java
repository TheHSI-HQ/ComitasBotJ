package cloud.thehsi.ComitasBotJ.API.Discord.Voice;

import org.jetbrains.annotations.Nullable;

/**
 * Thrown if the bot couldn't connect to a voice channel
 */
public class VoiceConnectionException extends RuntimeException {
    /**
     * @param message Why the connection failed
     */
    public VoiceConnectionException(@Nullable String message) {
        super(message);
    }
}
