package cloud.thehsi.ComitasBotJ.Discord.Message.Cache;

import cloud.thehsi.ComitasBotJ.API.Discord.Message.Cache.CachedMessage;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.time.Duration;
import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class InternalMessageCacheTest {
    @TempDir
    Path directory;
    private InternalMessageCache cache;

    @BeforeEach
    void open() {
        cache = new InternalMessageCache(directory.resolve("messages.db"));
        cache.enable();
    }

    @AfterEach
    void close() {
        cache.disable();
    }

    @Test
    void keepsEveryVersion() {
        Instant created = Instant.now().minusSeconds(10);
        cache.recordSent(1, 2, 3, 4, "first", created);

        CachedMessage previous = cache.recordEdited(1, 2, 3, 4, "second", created, Instant.now());
        assertNotNull(previous);
        assertEquals("first", previous.getRawContent());
        assertNull(previous.getEditedAt());

        assertEquals("second", cache.recordEdited(1, 2, 3, 4, "third", created, Instant.now()).getRawContent());

        List<CachedMessage> versions = cache.getVersions(1);
        assertEquals(List.of("first", "second", "third"), versions.stream().map(CachedMessage::getRawContent).toList());
        assertEquals(2, versions.getLast().getChannelId());
        assertEquals(3, versions.getLast().getGuildId());
        assertEquals(4, versions.getLast().getAuthorId());
        assertEquals(created.toEpochMilli(), versions.getLast().getCreatedAt().toEpochMilli());
        assertNotNull(versions.getLast().getEditedAt());
    }

    @Test
    void ignoresUpdatesWithoutContentChange() {
        cache.recordSent(1, 2, 0, 4, "same", Instant.now());
        // e.g. a link preview loaded
        cache.recordEdited(1, 2, 0, 4, "same", Instant.now(), null);
        assertEquals(1, cache.getVersions(1).size());
    }

    @Test
    void marksDeletedMessages() {
        cache.recordSent(1, 2, 3, 4, "secret", Instant.now());
        CachedMessage deleted = cache.recordDeleted(1);

        assertNotNull(deleted);
        assertEquals("secret", deleted.getRawContent());
        assertNotNull(deleted.getDeletedAt());
        assertNull(cache.recordDeleted(99));
    }

    @Test
    void editsOfUnknownMessagesStartTheHistory() {
        assertNull(cache.recordEdited(5, 2, 3, 4, "edited", Instant.now(), Instant.now()));
        assertEquals("edited", cache.getMessage(5).getRawContent());
    }

    @Test
    void removesOldMessages() {
        cache.setRetention(Duration.ofDays(1));
        cache.recordSent(1, 2, 3, 4, "old", Instant.now().minus(Duration.ofDays(2)));
        cache.recordSent(2, 2, 3, 4, "new", Instant.now());

        cache.cleanup();

        assertNull(cache.getMessage(1));
        assertNotNull(cache.getMessage(2));
    }

    @Test
    void disabledCacheKnowsNothing() {
        cache.recordSent(1, 2, 3, 4, "kept", Instant.now());
        cache.disable();

        assertFalse(cache.isEnabled());
        assertNull(cache.getMessage(1));
        assertNull(cache.recordEdited(1, 2, 3, 4, "x", Instant.now(), null));
        cache.recordSent(6, 2, 3, 4, "dropped", Instant.now());

        // The database survives disabling
        cache.enable();
        assertEquals("kept", cache.getMessage(1).getRawContent());
        assertNull(cache.getMessage(6));
    }
}
