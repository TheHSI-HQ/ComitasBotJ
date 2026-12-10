package cloud.thehsi.ComitasBotJ.Plugin;

import cloud.thehsi.ComitasBotJ.API.Event.Listener;
import cloud.thehsi.ComitasBotJ.API.Plugin.*;
import cloud.thehsi.ComitasBotJ.API.Plugin.Package;
import cloud.thehsi.ComitasBotJ.API.Plugin.PersistentData.PersistentDataStorage;
import cloud.thehsi.ComitasBotJ.App.DebugLogging;
import cloud.thehsi.ComitasBotJ.Bot.InternalComitas;
import cloud.thehsi.ComitasBotJ.Configuration.DataPaths;
import cloud.thehsi.ComitasBotJ.Console.ConsolePrompt;
import cloud.thehsi.ComitasBotJ.Console.InternalConsoleCommandRegistry;
import cloud.thehsi.ComitasBotJ.Discord.BotPermissionSnapshot;
import cloud.thehsi.ComitasBotJ.Discord.Commands.InternalCommandRegistry;
import cloud.thehsi.ComitasBotJ.Discord.DiscordAPI;
import cloud.thehsi.ComitasBotJ.Discord.Message.Actions.ButtonCallbackManager;
import cloud.thehsi.ComitasBotJ.Discord.Message.Cache.InternalMessageCache;
import cloud.thehsi.ComitasBotJ.Discord.Modal.ModalCallbackManager;
import cloud.thehsi.ComitasBotJ.Discord.Voice.VoiceManager;
import cloud.thehsi.ComitasBotJ.Event.EventManager;
import cloud.thehsi.ComitasBotJ.Event.Events.InternalPackageSentEvent;
import cloud.thehsi.ComitasBotJ.Main;
import cloud.thehsi.ComitasBotJ.Plugin.PersistentData.InternalPersistentDataStorage;
import cloud.thehsi.ComitasBotJ.Plugin.PersistentData.PersistentDataSerializer;
import cloud.thehsi.ComitasBotJ.Sandbox.PluginSandbox;
import cloud.thehsi.ComitasBotJ.Sandbox.SandboxPluginClassLoader;
import cloud.thehsi.ComitasBotJ.Scheduler.InternalScheduler;
import net.dv8tion.jda.api.JDA;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.Unmodifiable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.locks.ReentrantLock;

public class InternalPluginManager implements PluginManager {
    /**
     * Hidden frames are included: a method reference like {@code pluginManager::getDataFolder} is a hidden
     * lambda class of the plugin, without it a plugin could make calls without any of its frames on the stack.
     */
    private @NotNull
    static final StackWalker STACK_WALKER = StackWalker.getInstance(
            Set.of(StackWalker.Option.RETAIN_CLASS_REFERENCE, StackWalker.Option.SHOW_HIDDEN_FRAMES));
    private @NotNull
    static final ThreadLocal<Plugin> contextPlugin = new ThreadLocal<>();
    private @NotNull
    final ScheduledExecutorService dataAutoSaveExecutor;
    private @NotNull
    final PluginLoaderManager pluginLoaderManager;
    private @NotNull
    final EventManager eventManager;
    private @NotNull
    final InternalScheduler scheduler;
    private @NotNull
    final InternalCommandRegistry commandRegistry;
    private @NotNull
    final InternalConsoleCommandRegistry consoleCommandRegistry;
    private @NotNull
    final Map<UUID, InternalPersistentDataStorage> pluginDataStores = new ConcurrentHashMap<>();
    private @NotNull
    final ReentrantLock reloadLock = new ReentrantLock();
    private @NotNull
    final Logger debugLogger;
    private @NotNull
    final Logger logger;
    private @Nullable DiscordAPI discordAPI;

    public InternalPluginManager(
            @NotNull PluginLoaderManager pluginLoaderManager,
            @NotNull EventManager eventManager,
            @NotNull InternalScheduler scheduler,
            @NotNull InternalCommandRegistry commandRegistry,
            @NotNull InternalConsoleCommandRegistry consoleCommandRegistry
    ) {
        this.pluginLoaderManager = pluginLoaderManager;
        this.eventManager = eventManager;
        this.scheduler = scheduler;
        this.commandRegistry = commandRegistry;
        this.consoleCommandRegistry = consoleCommandRegistry;
        this.debugLogger = DebugLogging.getLogger();
        this.logger = LoggerFactory.getLogger(Main.LOGGER_ROOT_PATH + ".PluginManager");

        if (DebugLogging.isBasicEnabled()) debugLogger.debug("Populating Plugin Loader Manager");
        this.pluginLoaderManager.initPluginManager(this);

        if (DebugLogging.isBasicEnabled()) debugLogger.debug("Starting Plugin Data Auto Save on 5 Minute interval");
        this.dataAutoSaveExecutor = Executors.newScheduledThreadPool(
                4,
                r -> {
                    Thread t = new Thread(r, "ComitasPluginDataSaver");
                    t.setDaemon(false);
                    return t;
                }
        );

        this.dataAutoSaveExecutor.scheduleAtFixedRate(
                this::autoSaveAllPluginData,
                5, 5, TimeUnit.MINUTES
        );

        InternalComitas.addShutdownCall(() -> {
            if (DebugLogging.isBasicEnabled())
                debugLogger.debug("Shutting down plugin data save executor");
            dataAutoSaveExecutor.shutdown();
            try {
                if (!dataAutoSaveExecutor.awaitTermination(30, TimeUnit.SECONDS)) {
                    logger.warn("Plugin data save executor did not terminate in time, forcing shutdown");
                    dataAutoSaveExecutor.shutdownNow();
                }
            } catch (InterruptedException e) {
                dataAutoSaveExecutor.shutdownNow();
                Thread.currentThread().interrupt();
            }
        });
    }

    private void autoSaveAllPluginData() {
        for (Plugin.PluginMetadata metadata : getAllPluginMetadata()) {
            dataAutoSaveExecutor.submit(() -> {
                try {
                    saveDataStore(metadata.uuid());
                } catch (Exception e) {
                    logger.error("Error auto-saving data for plugin {}", metadata.name(), e);
                }
            });
        }
    }

    @Override
    public int countPlugins() {
        DebugLogging.action();
        return pluginLoaderManager.count();
    }

    @Override
    public @NotNull List<Plugin.PluginMetadata> getAllPluginMetadata() {
        DebugLogging.action();
        return pluginLoaderManager.pluginMetadataList();
    }

    /**
     * Sets the plugin, on whose behalf the current thread runs.
     *
     * @return The previous context plugin, to be passed to {@link #restoreContextPlugin(Plugin)}
     */
    @Nullable
    public static Plugin setContextPlugin(@NotNull Plugin plugin) {
        Plugin previous = contextPlugin.get();
        contextPlugin.set(plugin);
        return previous;
    }

    public static void restoreContextPlugin(@Nullable Plugin previous) {
        if (previous == null) contextPlugin.remove();
        else contextPlugin.set(previous);
    }

    /**
     * Ensures a plugin only acts on behalf of itself, e.g. when registering listeners or tasks.
     */
    public void requireCaller(@NotNull Plugin plugin) {
        if (getPlugin() != plugin)
            throw new IllegalArgumentException("Plugins may only register listeners and tasks for themselves");
    }

    /**
     * @throws SecurityException If the calling plugin wasn't granted {@link PluginPermission#SERVER_CONTROL}
     */
    public void requireServerControl(@NotNull String action) {
        if (!hasPermission(PluginPermission.SERVER_CONTROL))
            throw new SecurityException("Plugin " + Objects.requireNonNull(lookupPlugin(getPlugin())).name()
                    + " may not " + action + ", it requires the " + PluginPermission.SERVER_CONTROL.getKey() + " permission");
    }

    @Override
    public @NotNull Plugin getPlugin() {
        DebugLogging.action();

        Plugin cached = contextPlugin.get();
        if (cached != null) {
            return cached;
        }

        if (DebugLogging.isActionEnabled()) debugLogger.debug("Fetching calling plugin...");
        Plugin plugin = STACK_WALKER
                .walk(frames -> frames
                        .map(StackWalker.StackFrame::getDeclaringClass)
                        .map(Class::getClassLoader)
                        .filter(Objects::nonNull)
                        .map(pluginLoaderManager::getPlugin)
                        .filter(Objects::nonNull)
                        .findFirst()
                        .orElseGet(pluginLoaderManager::getBasePlugin)
                );
        if (plugin == null)
            throw new RuntimeException("Plugin Query didn't find a plugin");

        return plugin;
    }

    @Override
    public @NotNull PersistentDataStorage getPersistentDataStorage() {
        DebugLogging.action();
        Plugin plugin = getPlugin();
        Plugin.PluginMetadata metadata = lookupPlugin(plugin);
        if (metadata == null)
            throw new IllegalStateException("No plugin metadata found");

        if (DebugLogging.isBasicEnabled()) debugLogger.debug("{} requested persistant data storage.", metadata.name());

        populateDataStore(metadata.uuid());

        return pluginDataStores.get(metadata.uuid());
    }

    @Override
    public @NotNull Path getDataFolder() {
        DebugLogging.action();
        return requireSandbox().getDataFolder();
    }

    @Override
    public @Nullable Path getMount(@NotNull String name) {
        DebugLogging.action(name);
        return requireSandbox().getMount(name);
    }

    @Override
    public @NotNull @Unmodifiable List<PluginMount> getMounts() {
        DebugLogging.action();
        return requireSandbox().getMounts();
    }

    @Override
    public @NotNull CompletableFuture<@Nullable Path> requestMount(@NotNull String name, @NotNull String reason, boolean readOnly) {
        DebugLogging.action(name, reason, readOnly);
        return pluginLoaderManager.security().requestMount(requireSandbox(), name, reason, readOnly);
    }

    @Override
    public @NotNull CompletableFuture<@Nullable Path> requestMount(@NotNull String name, @NotNull String reason,
                                                                   boolean readOnly, boolean mapped) {
        DebugLogging.action(name, reason, readOnly, mapped);
        return pluginLoaderManager.security().requestMount(requireSandbox(), name, reason, readOnly, mapped);
    }

    @Override
    public @NotNull String getHostPath(@NotNull Path path) throws IOException {
        DebugLogging.action(path);
        return requireSandbox().hostPath(path);
    }

    @Override
    public @NotNull JavaApplication loadJavaApplication(@NotNull Path jar, @Nullable String mainClass) throws IOException {
        DebugLogging.action(jar, mainClass);
        SandboxPluginClassLoader loader = pluginLoaderManager.getLoader(getPlugin());
        if (loader == null)
            throw new IllegalStateException("Only sandboxed plugins can load Java applications");
        return loader.loadApplication(jar, mainClass);
    }

    @Override
    public boolean hasPermission(@NotNull PluginPermission permission) {
        DebugLogging.action(permission);
        PluginSandbox sandbox = pluginLoaderManager.getSandbox(getPlugin());
        // The base plugin is part of Comitas and isn't sandboxed
        return sandbox == null || sandbox.has(permission);
    }

    @NotNull
    private PluginSandbox requireSandbox() {
        PluginSandbox sandbox = pluginLoaderManager.getSandbox(getPlugin());
        if (sandbox == null)
            throw new IllegalStateException("Only sandboxed plugins have a data folder and mount points");
        return sandbox;
    }

    public void populateDataStore(@NotNull UUID pluginUUID) {
        pluginDataStores.computeIfAbsent(pluginUUID, uuid -> new InternalPersistentDataStorage());
    }

    public void loadDataStore(@NotNull UUID pluginUUID) {
        if (DebugLogging.isBasicEnabled()) debugLogger.debug("Loading data stores for {}.", pluginUUID);
        Path dataDirectory = DataPaths.PLUGIN_DATA;
        Path dataFile = DataPaths.pluginDataFile(pluginUUID);

        try {
            if (DebugLogging.isBasicEnabled())
                debugLogger.debug("Creating plugin data directory if it doesn't exist.");
            Files.createDirectories(dataDirectory);

            if (Files.notExists(dataFile)) {
                if (DebugLogging.isBasicEnabled()) debugLogger.debug("Initializing empty data store for {}, as no ore-existing one was found.", pluginUUID);
                pluginDataStores.put(
                        pluginUUID,
                        new InternalPersistentDataStorage()
                );

                return;
            }

            if (DebugLogging.isBasicEnabled()) debugLogger.debug("Reading raw data store file of {}.", pluginUUID);
            byte[] serializedData = Files.readAllBytes(dataFile);

            if (DebugLogging.isBasicEnabled()) debugLogger.debug("Parsing read data into data store for {}.", pluginUUID);
            Map<String, InternalPersistentDataStorage.Entry> data;
            try {
                data = PersistentDataSerializer.deserializeData(serializedData);
            } catch (RuntimeException e) {
                throw new IOException("The data store " + dataFile + " is corrupt, fix or remove it", e);
            }

            if (DebugLogging.isBasicEnabled()) debugLogger.debug("Registering data store for {}.", pluginUUID);
            pluginDataStores.put(
                    pluginUUID,
                    new InternalPersistentDataStorage(data)
            );

        } catch (IOException e) {
            throw new RuntimeException(
                    "Failed to load plugin data store for "
                            + pluginUUID,
                    e
            );
        }
    }

    public void saveDataStore(@NotNull UUID pluginUUID) {
        if (DebugLogging.isBasicEnabled()) debugLogger.debug("Saving data store to disk for {}.", pluginUUID);
        InternalPersistentDataStorage dataStore =
                pluginDataStores.get(pluginUUID);

        if (dataStore == null) {
            if (DebugLogging.isBasicEnabled()) debugLogger.debug("No data store found for {}, skipping.", pluginUUID);
            return;
        }

        Path directory = DataPaths.PLUGIN_DATA;
        Path target = DataPaths.pluginDataFile(pluginUUID);
        Path temporary = directory.resolve(
                pluginUUID + ".dat.tmp"
        );

        if (DebugLogging.isBasicEnabled()) debugLogger.debug("Serializing data store of {}.", pluginUUID);
        byte[] data =
                PersistentDataSerializer.serializeData(
                        dataStore.getData()
                ).getBytes();

        int attempts = 1;

        while (true) {
            try {
                if (DebugLogging.isBasicEnabled())//noinspection LoggingSimilarMessage
                    debugLogger.debug("Creating plugin data directory if it doesn't exist.");
                Files.createDirectories(directory);

                // Write the complete data first
                if (DebugLogging.isBasicEnabled()) debugLogger.debug("Writing data store into temporary file for {}.", pluginUUID);
                Files.write(
                        temporary,
                        data
                );

                // Only replace the real file after the write succeeds
                if (DebugLogging.isBasicEnabled()) debugLogger.debug("Overwriting data store file for {}.", pluginUUID);
                Files.move(
                        temporary,
                        target,
                        StandardCopyOption.REPLACE_EXISTING,
                        StandardCopyOption.ATOMIC_MOVE
                );

                if (attempts > 1)
                    logger.info(
                            "Plugin data for {} was saved (After {} attempts). ",
                            pluginUUID,
                            attempts
                    );

                return;
            } catch (IOException e) {
                attempts++;
                logger.error(
                        "CRITICAL: Failed to save plugin data for {}. " +
                                "The server will continue retrying until the data " +
                                "can be safely saved. (Attempt {})",
                        pluginUUID,
                        attempts,
                        e
                );
            }

            try {
                if (DebugLogging.isBasicEnabled()) debugLogger.debug("Waiting 1s to retry saving data for {}.", pluginUUID);
                //noinspection BusyWait
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();

                logger.error(
                        "CRITICAL: Save operation interrupted for {}. " +
                                "Data may be lost!",
                        pluginUUID
                );

                return;
            }
        }
    }

    @Override
    public @Nullable Plugin.PluginMetadata lookupPlugin(@NotNull Plugin plugin) {
        DebugLogging.action(plugin);
        return pluginLoaderManager.lookupPlugin(plugin);
    }

    private void unloadPlugins() {
        // Grab the base plugin before unloading, as it isn't re-enabled on load and keeps its console commands and tasks
        Plugin basePlugin = pluginLoaderManager.getBasePlugin();
        pluginLoaderManager.unloadPlugins();
        if (DebugLogging.isBasicEnabled()) debugLogger.debug("Clearing all Command Handlers");
        commandRegistry.clearHandlers();
        if (DebugLogging.isBasicEnabled()) debugLogger.debug("Clearing all Plugin Console Commands");
        consoleCommandRegistry.unregisterAllExcept(basePlugin);
        if (DebugLogging.isBasicEnabled()) debugLogger.debug("Canceling all Schedulers");
        scheduler.cancelAllExcept(basePlugin);
        if (DebugLogging.isBasicEnabled()) debugLogger.debug("Clearing all Button Callbacks");
        ButtonCallbackManager.unregisterAllExcept(basePlugin);
        ModalCallbackManager.unregisterAllExcept(basePlugin);
        if (DebugLogging.isBasicEnabled()) debugLogger.debug("Stopping plugin voice playbacks and recordings");
        VoiceManager.unregisterAllExcept(basePlugin);
        if (DebugLogging.isBasicEnabled()) debugLogger.debug("Clearing all Events");
        eventManager.clearEventListeners();
    }

    /**
     * Reloads run on the console thread, when started there (permission prompts are answered there).
     * Otherwise, e.g. from a plugin's event handler on a JDA thread, they run on their own thread,
     * as a hard reload shuts down JDA and unloads the calling plugin.
     */
    private void reload(@NotNull String name, @NotNull Runnable reload) {
        Runnable guarded = () -> {
            if (!reloadLock.tryLock()) {
                logger.warn("A reload is already running, ignoring the {} reload", name);
                return;
            }
            try {
                reload.run();
            } catch (RuntimeException e) {
                logger.error("{} reload failed", name, e);
            } finally {
                reloadLock.unlock();
            }
        };

        if (ConsolePrompt.isConsoleThread()) guarded.run();
        else Thread.ofPlatform().name("ComitasReload").start(guarded);
    }

    @Override
    public void reloadSoft() {
        DebugLogging.action();
        requireServerControl("reload the server");
        reload("soft", this::performReloadSoft);
    }

    private void performReloadSoft() {
        long reloadTime = System.currentTimeMillis();
        if (DebugLogging.isBasicEnabled()) debugLogger.debug("Unloading Plugins in soft mode");
        unloadPlugins();
        if (DebugLogging.isBasicEnabled())
            debugLogger.debug("Loading Plugins");
        pluginLoaderManager.loadPlugins();

        // The bot stays connected, so plugins can be enabled right away
        if (DiscordAPI.nullableApi() != null) {
            enablePlugins();

            // Plugins re-registered their commands in onEnable, drop everything else
            commandRegistry.pruneUnusedCommands();
        }
        logger.info("Reloaded (Soft) in {}s", (System.currentTimeMillis() - reloadTime) / 1000d);
    }

    // --- Single plugins, used by the plugins console command ---

    @NotNull
    PluginLoaderManager pluginLoaderManager() {
        return pluginLoaderManager;
    }

    /**
     * @return The jar names of the loaded plugins, which can be unloaded (not the base plugin)
     */
    @NotNull
    public List<String> unloadableJarNames() {
        return pluginLoaderManager.loadedPlugins().stream()
                .filter(info -> !info.base())
                .map(info -> info.metadata().jarName())
                .toList();
    }

    /**
     * @return The jar names of the plugins folder, which aren't loaded
     */
    @NotNull
    public List<String> loadableJarNames() {
        return pluginLoaderManager.notLoadedJars().stream()
                .map(PluginLoaderManager.JarStatus::jarName)
                .toList();
    }

    /**
     * Unloads one plugin, it stays unloaded on reloads until it is loaded again.
     *
     * @param id The plugin's uuid, jar name or name
     */
    public void unloadPlugin(@NotNull String id) {
        DebugLogging.action(id);
        requireServerControl("unload plugins");
        reload("unload", () -> runSinglePluginAction(() -> {
            pluginLoaderManager.unloadPlugin(id, true, this::removeRegistrations);
            pruneCommands();
        }));
    }

    /**
     * Loads one jar of the plugins folder and enables it, if the bot is connected.
     *
     * @param jarName The jar's file name, .jar is optional
     */
    public void loadPlugin(@NotNull String jarName) {
        DebugLogging.action(jarName);
        requireServerControl("load plugins");
        reload("load", () -> runSinglePluginAction(() -> loadAndEnable(jarName)));
    }

    /**
     * Unloads one plugin and loads its jar again, e.g. after it was replaced.
     * The plugins depending on it are reloaded as well.
     *
     * @param id The plugin's uuid, jar name or name
     */
    public void reloadPlugin(@NotNull String id) {
        DebugLogging.action(id);
        requireServerControl("reload plugins");
        reload("plugin", () -> runSinglePluginAction(() -> {
            long reloadTime = System.currentTimeMillis();
            List<Plugin.PluginMetadata> unloaded = pluginLoaderManager.unloadPlugin(id, false, this::removeRegistrations);
            // The plugin itself was unloaded last, it's loaded first, then its dependents
            Plugin.PluginMetadata loaded = loadAndEnable(unloaded.getLast().jarName());
            if (loaded != null)
                for (Plugin.PluginMetadata dependent : unloaded.subList(0, unloaded.size() - 1).reversed())
                    // Loading a dependent also loads the dependents it depends on
                    if (!pluginLoaderManager.isJarLoaded(dependent.jarName())) loadAndEnable(dependent.jarName());
            // The plugin re-registered its commands in onEnable, drop the ones it doesn't register anymore
            pruneCommands();
            if (loaded != null)
                logger.info("Reloaded {} in {}s", loaded.name(), (System.currentTimeMillis() - reloadTime) / 1000d);
        }));
    }

    /**
     * Wrong input (unknown plugin, ...) is logged without a stack trace.
     */
    private void runSinglePluginAction(@NotNull Runnable action) {
        try {
            action.run();
        } catch (IllegalArgumentException e) {
            logger.error(e.getMessage());
        }
    }

    @Nullable
    private Plugin.PluginMetadata loadAndEnable(@NotNull String jarName) {
        Plugin.PluginMetadata loaded = pluginLoaderManager.loadPlugin(jarName);
        if (loaded == null) {
            String reason = pluginLoaderManager.failureReason(jarName);
            logger.error("Plugin {} wasn't loaded{}", jarName, reason == null ? "" : ": " + reason);
            return null;
        }
        // Before the bot is connected, plugins are enabled once it is
        if (DiscordAPI.nullableApi() != null) enablePlugins();
        return loaded;
    }

    private void pruneCommands() {
        if (DiscordAPI.nullableApi() != null) commandRegistry.pruneUnusedCommands();
    }

    /**
     * Removes everything a single plugin registered.
     */
    private void removeRegistrations(@NotNull Plugin plugin, @NotNull ClassLoader loader) {
        commandRegistry.clearHandlers(loader);
        consoleCommandRegistry.unregisterAll(plugin);
        scheduler.cancelAll(plugin);
        ButtonCallbackManager.unregisterAll(plugin);
        ModalCallbackManager.unregisterAll(plugin);
        VoiceManager.unregisterAll(plugin);
        eventManager.unregisterListeners(plugin);
    }

    /**
     * Enables all loaded plugins, called once the bot is connected.
     */
    public void enablePlugins() {
        JDA jda = DiscordAPI.nullableApi();
        if (jda != null) {
            // The bot's permissions are only known once it is connected, so the declared ones are checked here
            if (DebugLogging.isBasicEnabled()) debugLogger.debug("Checking the Discord permissions of plugins");
            pluginLoaderManager.refuseUnsatisfiedPlugins(BotPermissionSnapshot.capture(jda),
                    permissions -> jda.getInviteUrl(net.dv8tion.jda.api.Permission.getPermissions(
                            cloud.thehsi.ComitasBotJ.API.Discord.Permission.asLong(permissions))),
                    this::removeRegistrations);
        }

        if (DebugLogging.isBasicEnabled()) debugLogger.debug("Enabling Plugins");
        pluginLoaderManager.enablePlugins();
    }

    @Override
    public void reloadHard() {
        DebugLogging.action();
        requireServerControl("reload the server");
        reload("hard", this::performReloadHard);
    }

    private void performReloadHard() {
        long reloadTime = System.currentTimeMillis();
        if (DebugLogging.isBasicEnabled()) debugLogger.debug("Unloading Plugins in hard mode");
        unloadPlugins();

        try {
            if (DebugLogging.isBasicEnabled()) debugLogger.debug("Reloading Config");
            Main.conf().load();
            try {
                if (DebugLogging.isBasicEnabled()) debugLogger.debug("Rewriting Config");
                Main.conf().save();
            } catch (IOException e) {
                logger.warn("Error during config save: ", e);
            }
        } catch (IOException e) {
            logger.warn("Error during config reload: ", e);
            logger.warn("Old config will be preserved");
        }
        // The presence is applied once the bot is connected again
        InternalMessageCache.get().applySettings();


        if (DebugLogging.isBasicEnabled())//noinspection LoggingSimilarMessage
            debugLogger.debug("Loading Plugins");
        pluginLoaderManager.loadPlugins();

        try {
            if (discordAPI != null) {
                if (DebugLogging.isBasicEnabled()) debugLogger.debug("Reconnecting DiscordAPI");
                discordAPI.reconnect();
            }

        } catch (InterruptedException e) {
            throw new RuntimeException("Reload aborted");
        }

        logger.info("Reloaded (Hard) in {}s", (System.currentTimeMillis() - reloadTime) / 1000d);
    }

    @Override
    public void registerEvents(@NotNull Plugin plugin, @NotNull Listener listener) {
        DebugLogging.action(plugin, listener);
        requireCaller(plugin);
        eventManager.registerListener(plugin, listener);
    }

    @Override
    public <T extends Package> void sendPackage(@NotNull T pack) {
        eventManager.callEvent(new InternalPackageSentEvent<>(pack));
    }

    public void setDiscordApi(@NotNull DiscordAPI api) {
        discordAPI = api;
    }
}

