package cloud.thehsi.ComitasBotJ.Discord.Voice;

import net.dv8tion.jda.api.audio.dave.PassthroughDaveSessionFactory;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class VoiceEncryptionTest {
    /**
     * The natives are bundled for Linux (x86-64, aarch64), Windows x86-64 and macOS, where the builds run
     */
    @Test
    void loadsTheDaveLibrary() {
        assertTrue(VoiceEncryption.isAvailable(), "libdave couldn't be loaded: " + VoiceEncryption.unavailableReason());
        assertFalse(VoiceEncryption.audioModuleConfig().getDaveSessionFactory() instanceof PassthroughDaveSessionFactory);
    }
}
