package cloud.thehsi.ComitasBotJ.Discord.Voice;

import cloud.thehsi.ComitasBotJ.Main;
import club.minnced.discord.jdave.ffi.LibDave;
import club.minnced.discord.jdave.interop.JDaveSessionFactory;
import net.dv8tion.jda.api.audio.AudioModuleConfig;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Discord only accepts voice connections, which are end-to-end encrypted with the DAVE protocol.
 * JDA doesn't implement it, JDAVE does on top of Discord's native libdave.
 */
public final class VoiceEncryption {
    private static final @NotNull Logger logger = LoggerFactory.getLogger(Main.LOGGER_ROOT_PATH + ".Voice");
    private static volatile @Nullable String unavailableReason;
    private static volatile boolean checked;

    private VoiceEncryption() {
    }

    /**
     * @return The audio config for JDA, with DAVE if the native library can be loaded on this platform
     */
    @NotNull
    public static AudioModuleConfig audioModuleConfig() {
        if (!isAvailable()) return new AudioModuleConfig();
        return new AudioModuleConfig().withDaveSessionFactory(new JDaveSessionFactory());
    }

    /**
     * @return Can voice connections be established, loads libdave on the first call
     */
    public static boolean isAvailable() {
        if (!checked) {
            synchronized (VoiceEncryption.class) {
                if (!checked) {
                    try {
                        // Loads the native library, fails on unsupported platforms
                        LibDave.getMaxSupportedProtocolVersion();
                    } catch (Throwable e) {
                        unavailableReason = e.toString();
                        logger.warn("Voice is unavailable, the DAVE library couldn't be loaded: {}", e.toString());
                    }
                    checked = true;
                }
            }
        }
        return unavailableReason == null;
    }

    /**
     * @return Why voice is unavailable, null if it is available
     */
    @Nullable
    public static String unavailableReason() {
        isAvailable();
        return unavailableReason;
    }
}
