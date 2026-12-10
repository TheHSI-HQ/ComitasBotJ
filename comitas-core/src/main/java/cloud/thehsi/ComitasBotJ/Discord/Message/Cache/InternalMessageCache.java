package cloud.thehsi.ComitasBotJ.Discord.Message.Cache;

import cloud.thehsi.ComitasBotJ.API.Discord.Message.Cache.CachedMessage;
import cloud.thehsi.ComitasBotJ.API.Discord.Message.Cache.MessageCache;
import cloud.thehsi.ComitasBotJ.App.DebugLogging;
import cloud.thehsi.ComitasBotJ.Configuration.DataPaths;
import cloud.thehsi.ComitasBotJ.Main;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.Unmodifiable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.*;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;

/**
 * The opt-in message cache, stores every version of the messages the bot sees in an SQLite database.
 * <p>
 * Failures are logged and swallowed, the cache must never break event handling.
 */
public final class InternalMessageCache implements MessageCache {
    private static final @NotNull Logger logger = LoggerFactory.getLogger(Main.LOGGER_ROOT_PATH + ".MessageCache");
    private static final @NotNull InternalMessageCache INSTANCE = new InternalMessageCache(DataPaths.MESSAGE_CACHE);
    private static final @NotNull Duration CLEANUP_INTERVAL = Duration.ofHours(1);

    private final @NotNull Path file;
    private final @NotNull Object lock = new Object();
    private @Nullable Connection connection;
    private @Nullable ScheduledExecutorService cleanupExecutor;
    private @Nullable ScheduledFuture<?> cleanupTask;
    private volatile long retentionMillis = Duration.ofDays(7).toMillis();

    InternalMessageCache(@NotNull Path file) {
        this.file = file;
    }

    @NotNull
    public static InternalMessageCache get() {
        return INSTANCE;
    }

    @Nullable
    private static Instant instant(@NotNull ResultSet result, int column) throws SQLException {
        long value = result.getLong(column);
        return result.wasNull() ? null : Instant.ofEpochMilli(value);
    }

    /**
     * Opens or closes the database, depending on the {@code message-cache} setting.
     */
    public void applySettings() {
        var conf = Main.confIfLoaded();
        if (conf == null) return;
        setRetention(Duration.ofMillis((long) (conf.messageCacheRetentionDays.get() * Duration.ofDays(1).toMillis())));
        if (conf.messageCache.get()) enable();
        else disable();
    }

    void setRetention(@NotNull Duration retention) {
        retentionMillis = Math.max(0, retention.toMillis());
    }

    void enable() {
        synchronized (lock) {
            if (connection != null) {
                cleanup();
                return;
            }
            try {
                Path parent = file.toAbsolutePath().getParent();
                if (parent != null) Files.createDirectories(parent);
                // The driver is used directly, the shaded jar doesn't need the service registration
                Connection opened = new org.sqlite.JDBC().connect("jdbc:sqlite:" + file.toAbsolutePath(), new Properties());
                try (Statement statement = opened.createStatement()) {
                    statement.execute("PRAGMA journal_mode=WAL");
                    statement.execute("PRAGMA synchronous=NORMAL");
                    statement.execute("""
                            CREATE TABLE IF NOT EXISTS message_versions (
                                message_id INTEGER NOT NULL,
                                version    INTEGER NOT NULL,
                                channel_id INTEGER NOT NULL,
                                guild_id   INTEGER NOT NULL,
                                author_id  INTEGER NOT NULL,
                                content    TEXT    NOT NULL,
                                created_at INTEGER NOT NULL,
                                edited_at  INTEGER,
                                deleted_at INTEGER,
                                PRIMARY KEY (message_id, version)
                            )""");
                    statement.execute("CREATE INDEX IF NOT EXISTS message_versions_created ON message_versions (created_at)");
                }
                connection = opened;
            } catch (SQLException | IOException | LinkageError e) {
                logger.error("Couldn't open the message cache {}, it stays disabled", file.toAbsolutePath(), e);
                return;
            }

            cleanup();
            cleanupExecutor = Executors.newSingleThreadScheduledExecutor(r -> {
                Thread thread = new Thread(r, "ComitasMessageCacheCleanup");
                thread.setDaemon(true);
                return thread;
            });
            cleanupTask = cleanupExecutor.scheduleAtFixedRate(this::cleanup,
                    CLEANUP_INTERVAL.toMillis(), CLEANUP_INTERVAL.toMillis(), TimeUnit.MILLISECONDS);
            logger.info("Message cache enabled ({})", file);
        }
    }

    public void disable() {
        synchronized (lock) {
            if (cleanupTask != null) cleanupTask.cancel(false);
            if (cleanupExecutor != null) cleanupExecutor.shutdownNow();
            cleanupTask = null;
            cleanupExecutor = null;
            if (connection == null) return;
            try {
                connection.close();
            } catch (SQLException e) {
                logger.warn("Couldn't close the message cache", e);
            }
            connection = null;
            logger.info("Message cache disabled");
        }
    }

    /**
     * Removes the messages older than the retention period.
     */
    void cleanup() {
        synchronized (lock) {
            if (connection == null) return;
            try (PreparedStatement statement = connection.prepareStatement("DELETE FROM message_versions WHERE created_at < ?")) {
                statement.setLong(1, System.currentTimeMillis() - retentionMillis);
                int removed = statement.executeUpdate();
                if (removed > 0 && DebugLogging.isBasicEnabled())
                    logger.debug("Removed {} cached message version(s) older than the retention period", removed);
            } catch (SQLException e) {
                logger.warn("Couldn't clean up the message cache", e);
            }
        }
    }

    /**
     * Stores a newly sent message.
     */
    public void recordSent(long id, long channelId, long guildId, long authorId, @NotNull String content, @NotNull Instant createdAt) {
        synchronized (lock) {
            if (connection == null) return;
            insert(id, 0, channelId, guildId, authorId, content, createdAt, null);
        }
    }

    /**
     * Stores a new version of an edited message.
     *
     * @return The version before the edit, null if the message wasn't cached
     */
    @Nullable
    public CachedMessage recordEdited(long id, long channelId, long guildId, long authorId, @NotNull String content,
                                      @NotNull Instant createdAt, @Nullable Instant editedAt) {
        synchronized (lock) {
            if (connection == null) return null;
            CachedMessage previous = getMessage(id);
            // Embeds loading after sending update the message as well, without changing the content
            if (previous != null && previous.getRawContent().equals(content)) return previous;

            int version = previous == null ? 0 : latestVersion(id) + 1;
            insert(id, version, channelId, guildId, authorId, content, createdAt,
                    editedAt == null ? Instant.now() : editedAt);
            return previous;
        }
    }

    /**
     * Marks a message as deleted.
     *
     * @return The latest version of the deleted message, null if it wasn't cached
     */
    @Nullable
    public CachedMessage recordDeleted(long id) {
        synchronized (lock) {
            if (connection == null) return null;
            try (PreparedStatement statement = connection.prepareStatement(
                    "UPDATE message_versions SET deleted_at = ? WHERE message_id = ? AND deleted_at IS NULL")) {
                statement.setLong(1, System.currentTimeMillis());
                statement.setLong(2, id);
                statement.executeUpdate();
            } catch (SQLException e) {
                logger.warn("Couldn't mark message {} as deleted in the message cache", id, e);
            }
            return getMessage(id);
        }
    }

    private void insert(long id, int version, long channelId, long guildId, long authorId, @NotNull String content,
                        @NotNull Instant createdAt, @Nullable Instant editedAt) {
        assert connection != null;
        try (PreparedStatement statement = connection.prepareStatement("""
                INSERT OR IGNORE INTO message_versions
                    (message_id, version, channel_id, guild_id, author_id, content, created_at, edited_at)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?)""")) {
            statement.setLong(1, id);
            statement.setInt(2, version);
            statement.setLong(3, channelId);
            statement.setLong(4, guildId);
            statement.setLong(5, authorId);
            statement.setString(6, content);
            statement.setLong(7, createdAt.toEpochMilli());
            if (editedAt == null) statement.setNull(8, Types.INTEGER);
            else statement.setLong(8, editedAt.toEpochMilli());
            statement.executeUpdate();
        } catch (SQLException e) {
            logger.warn("Couldn't store message {} in the message cache", id, e);
        }
    }

    private int latestVersion(long id) {
        assert connection != null;
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT MAX(version) FROM message_versions WHERE message_id = ?")) {
            statement.setLong(1, id);
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? result.getInt(1) : -1;
            }
        } catch (SQLException e) {
            logger.warn("Couldn't read message {} from the message cache", id, e);
            return -1;
        }
    }

    @Override
    public boolean isEnabled() {
        DebugLogging.action();
        synchronized (lock) {
            return connection != null;
        }
    }

    @Override
    public @Nullable CachedMessage getMessage(long id) {
        DebugLogging.action(id);
        List<CachedMessage> versions = getVersions(id);
        return versions.isEmpty() ? null : versions.getLast();
    }

    @Override
    public @NotNull @Unmodifiable List<CachedMessage> getVersions(long id) {
        DebugLogging.action(id);
        synchronized (lock) {
            if (connection == null) return List.of();
            List<CachedMessage> versions = new ArrayList<>();
            try (PreparedStatement statement = connection.prepareStatement("""
                    SELECT message_id, channel_id, guild_id, author_id, content, created_at, edited_at, deleted_at
                    FROM message_versions WHERE message_id = ? ORDER BY version""")) {
                statement.setLong(1, id);
                try (ResultSet result = statement.executeQuery()) {
                    while (result.next())
                        versions.add(new InternalCachedMessage(
                                result.getLong(1), result.getLong(2), result.getLong(3), result.getLong(4),
                                result.getString(5), Instant.ofEpochMilli(result.getLong(6)),
                                instant(result, 7), instant(result, 8)));
                }
            } catch (SQLException e) {
                logger.warn("Couldn't read message {} from the message cache", id, e);
            }
            return List.copyOf(versions);
        }
    }
}
