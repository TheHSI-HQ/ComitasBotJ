package cloud.thehsi.ComitasBotJ.API.Bot;

import cloud.thehsi.ComitasBotJ.API.Console.ConsoleCommandRegistry;
import cloud.thehsi.ComitasBotJ.API.Discord.Commands.CommandRegistry;
import cloud.thehsi.ComitasBotJ.API.Discord.Message.Cache.MessageCache;
import cloud.thehsi.ComitasBotJ.API.Plugin.PluginManager;
import cloud.thehsi.ComitasBotJ.API.Scheduler.Scheduler;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Objects;

/**
 * The comitas api, used for interaction with comitas backend, as well as the bot itself
 */
@SuppressWarnings("unused")
public class Comitas {
    private @NotNull
    static final Comitas INSTANCE = new Comitas();

    private volatile @Nullable InternalComitasImpl impl;

    private Comitas() {
    }

    /**
     * Fetches the utility backend (an api for plugins to initiate backend classes)
     * <p>
     * Not supposed to be used in plugins
     *
     * @return The Utility Backend
     * @hidden
     */
    @NotNull
    @ApiStatus.Internal
    public static UtilityBackend getUtilityBackend() {
        if (INSTANCE.impl == null)
            throw new IllegalStateException("Intance not initialized");
        return Objects.requireNonNull(INSTANCE.impl).getUtilityBackend();
    }

    /**
     * Shutdown the Bot.
     */
    public static void shutdown() {
        if (INSTANCE.impl == null)
            throw new IllegalStateException("Intance not initialized");
        Objects.requireNonNull(INSTANCE.impl).shutdown();
    }

    /**
     * Gets the Bot.
     *
     * @return The {@link Bot}.
     */
    @NotNull
    public static Bot getBot() {
        if (INSTANCE.impl == null)
            throw new IllegalStateException("Intance not initialized");
        return Objects.requireNonNull(INSTANCE.impl).getBot();
    }

    /**
     * Gets the instance of Comitas.
     * Should not be used
     *
     * @return Instance of {@link Comitas}.
     */
    @NotNull
    public static Comitas getInstance() {
        return INSTANCE;
    }

    /**
     * Gets the Server Version
     *
     * @return The Current Server Version.
     */
    @NotNull
    public static String getServerVersion() {
        if (INSTANCE.impl == null)
            throw new IllegalStateException("Intance not initialized");
        return Objects.requireNonNull(INSTANCE.impl).getServerVersion();
    }

    /**
     * Gets the {@link PluginManager}.
     * <p>
     * The {@link PluginManager} is used to register events and interact with the Plugin Loader.
     *
     * @return The {@link PluginManager} in use by {@link Comitas}
     */
    @NotNull
    public static PluginManager getPluginManager() {
        if (INSTANCE.impl == null)
            throw new IllegalStateException("Intance not initialized");
        return Objects.requireNonNull(INSTANCE.impl).getPluginManager();
    }

    /**
     * Gets the {@link CommandRegistry}.
     * <p>
     * The {@link CommandRegistry} is used to register Slash Commands.
     *
     * @return The {@link CommandRegistry} in use by {@link Comitas}
     */
    @NotNull
    public static CommandRegistry getCommandRegistry() {
        if (INSTANCE.impl == null)
            throw new IllegalStateException("Intance not initialized");
        return Objects.requireNonNull(INSTANCE.impl).getCommandRegistry();
    }

    /**
     * Gets the {@link ConsoleCommandRegistry}.
     * <p>
     * The {@link ConsoleCommandRegistry} is used to register Console Commands.
     *
     * @return The {@link ConsoleCommandRegistry} in use by {@link Comitas}
     */
    @NotNull
    public static ConsoleCommandRegistry getConsoleCommandRegistry() {
        if (INSTANCE.impl == null)
            throw new IllegalStateException("Intance not initialized");
        return Objects.requireNonNull(INSTANCE.impl).getConsoleCommandRegistry();
    }

    /**
     * Gets the {@link Scheduler}.
     * <p>
     * The {@link Scheduler} is used to run Tasks.
     *
     * @return The {@link Scheduler} in use by {@link Comitas}
     */
    @NotNull
    public static Scheduler getScheduler() {
        if (INSTANCE.impl == null)
            throw new IllegalStateException("Intance not initialized");
        return Objects.requireNonNull(INSTANCE.impl).getScheduler();
    }

    /**
     * Gets the {@link ServerSettings}.
     * <p>
     * The {@link ServerSettings} are the server owner's settings ({@code server.properties}), read only for plugins.
     *
     * @return The {@link ServerSettings} in use by {@link Comitas}
     */
    @NotNull
    public static ServerSettings getSettings() {
        if (INSTANCE.impl == null)
            throw new IllegalStateException("Intance not initialized");
        return Objects.requireNonNull(INSTANCE.impl).getSettings();
    }

    /**
     * Gets the {@link MessageCache}.
     * <p>
     * The {@link MessageCache} keeps the content of edited and deleted messages, if the server owner enabled it.
     *
     * @return The {@link MessageCache} in use by {@link Comitas}
     */
    @NotNull
    public static MessageCache getMessageCache() {
        if (INSTANCE.impl == null)
            throw new IllegalStateException("Intance not initialized");
        return Objects.requireNonNull(INSTANCE.impl).getMessageCache();
    }

    /**
     * Used to initiate the Comitas API, one use only.
     * <p>
     * DO NOT USE IN PLUGINS
     *
     * @param impl A Comitas Implementation Instance
     * @hidden
     */
    @ApiStatus.Internal
    public void init(@NotNull InternalComitasImpl impl) {
        if (INSTANCE.impl != null)
            throw new IllegalStateException("Intance already initialized");

        INSTANCE.impl = impl;

        Objects.requireNonNull(INSTANCE.impl).init();
    }
}
