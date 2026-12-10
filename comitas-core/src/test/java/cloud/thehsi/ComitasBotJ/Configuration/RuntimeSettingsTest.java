package cloud.thehsi.ComitasBotJ.Configuration;

import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

class RuntimeSettingsTest {
    private static RuntimeSettings.Setting setting(String key) {
        RuntimeSettings.Setting setting = RuntimeSettings.get(key);
        assertNotNull(setting, key);
        return setting;
    }

    @Test
    void normalizesValues() {
        assertEquals("true", setting("message-cache").normalize(" Yes "));
        assertEquals("false", setting("message-cache").normalize("off"));
        assertEquals("14.0", setting("message-cache-retention-days").normalize("14"));
        assertEquals("dnd", setting("bot-status").normalize("DND"));
        assertEquals("Hello World", setting("bot-activity-name").normalize("  Hello World "));
        assertEquals("", setting("bot-activity-name").normalize(""));
    }

    @Test
    void rejectsInvalidValues() {
        assertThrows(IllegalArgumentException.class, () -> setting("message-cache").normalize("maybe"));
        assertThrows(IllegalArgumentException.class, () -> setting("message-cache-retention-days").normalize("-1"));
        assertThrows(IllegalArgumentException.class, () -> setting("message-cache-retention-days").normalize("NaN"));
        // Invisible would hide the bot from the instance lock
        assertThrows(IllegalArgumentException.class, () -> setting("bot-status").normalize("invisible"));
        assertThrows(IllegalArgumentException.class, () -> setting("plugin-permission-default").normalize("sometimes"));
    }

    @Test
    void defaultsAreValidAndMatchTheParsedConfig() {
        for (RuntimeSettings.Setting setting : RuntimeSettings.all())
            assertEquals(setting.defaultValue(), setting.normalize(setting.defaultValue()), setting.key());

        Map<String, RuntimeSettings.Setting> byKey = RuntimeSettings.all().stream()
                .collect(Collectors.toMap(RuntimeSettings.Setting::key, Function.identity()));
        assertEquals(RuntimeSettings.all().size(), byKey.size(), "Duplicate keys");
    }

    @Test
    void looksUpCaseInsensitive() {
        assertNotNull(RuntimeSettings.get("Bot-Activity-Name"));
        assertNull(RuntimeSettings.get("token"));
    }
}
