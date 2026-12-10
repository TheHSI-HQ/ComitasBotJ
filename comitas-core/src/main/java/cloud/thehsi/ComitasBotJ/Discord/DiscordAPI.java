package cloud.thehsi.ComitasBotJ.Discord;

import ch.qos.logback.classic.Level;
import cloud.thehsi.ComitasBotJ.App.DebugLogging;
import cloud.thehsi.ComitasBotJ.Discord.Commands.InternalCommandRegistry;
import cloud.thehsi.ComitasBotJ.Discord.Voice.VoiceEncryption;
import cloud.thehsi.ComitasBotJ.Event.EventManager;
import cloud.thehsi.ComitasBotJ.Main;
import cloud.thehsi.ComitasBotJ.Plugin.InternalPluginManager;
import net.dv8tion.jda.api.JDA;
import net.dv8tion.jda.api.JDABuilder;
import net.dv8tion.jda.api.OnlineStatus;
import net.dv8tion.jda.api.exceptions.ErrorResponseException;
import net.dv8tion.jda.api.requests.GatewayIntent;
import net.dv8tion.jda.api.utils.ChunkingFilter;
import net.dv8tion.jda.api.utils.MemberCachePolicy;
import net.dv8tion.jda.api.utils.cache.CacheFlag;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.concurrent.TimeUnit;

public class DiscordAPI {
    @NotNull
    private static final Logger debugLogger = DebugLogging.getLogger();
    @Nullable
    static JDA api;
    @NotNull
    final Logger logger = LoggerFactory.getLogger(Main.LOGGER_ROOT_PATH + ".DiscordAPI");
    @Nullable
    final DiscordAPIListeners listeners;
    @Nullable
    private final String BOT_TOKEN;

    public DiscordAPI(@NotNull String BOT_TOKEN, @NotNull EventManager eventManager, @NotNull InternalCommandRegistry commandRegistry, @NotNull InternalPluginManager pluginManager, @NotNull InstanceLock instanceLock) {
        this.BOT_TOKEN = BOT_TOKEN;

        this.listeners = new DiscordAPIListeners(this, eventManager, commandRegistry, pluginManager, instanceLock);

        connect();
    }

    private DiscordAPI() {
        this.listeners = null;
        this.BOT_TOKEN = null;
    }

    @NotNull
    public static JDA api() {
        if (api == null)
            throw new IllegalStateException("API not initialized");

        return api;
    }

    @Nullable
    public static JDA nullableApi() {
        return api;
    }

    @NotNull
    public static DiscordAPI performMinimalStartup(@NotNull String BOT_TOKEN, boolean silent) {
        ch.qos.logback.classic.Logger jdaLogger =
                (ch.qos.logback.classic.Logger)
                        LoggerFactory.getLogger("net.dv8tion.jda");

        if (DebugLogging.isAPIEnabled())
            jdaLogger.setLevel(
                    Level.DEBUG
            );
        else if (silent)
            jdaLogger.setLevel(
                    Level.WARN
            );
        else
            jdaLogger.setLevel(
                    Level.INFO
            );

        if (DebugLogging.isBasicEnabled()) debugLogger.debug("Connecting to Discord Bot in minimal mode");

        JDA api = JDABuilder.createLight(BOT_TOKEN).build();

        try {
            api.awaitReady();
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }

        DiscordAPI.api = api;
        return new DiscordAPI();
    }

    public static void disconnect() {
        if (api == null) return;

        api.shutdown();
    }

    private void connect() {
        ch.qos.logback.classic.Logger jdaLogger =
                (ch.qos.logback.classic.Logger)
                        LoggerFactory.getLogger("net.dv8tion.jda");

        jdaLogger.setLevel(
                DebugLogging.isAPIEnabled() ? Level.DEBUG :
                        Main.props().quiet() ? Level.WARN : Level.INFO
        );

        // Received voice packets, which DAVE can't decrypt (e.g. around key changes when someone joins or leaves), are
        // dropped and logged as a warning each. They only happen while recording and don't affect the recording,
        // so they are only shown with API debug logging
        Level decryptLevel = DebugLogging.isAPIEnabled() ? Level.DEBUG : Level.ERROR;
        ((ch.qos.logback.classic.Logger) LoggerFactory.getLogger("club.minnced.discord.jdave.DaveDecryptor")).setLevel(decryptLevel);
        ((ch.qos.logback.classic.Logger) LoggerFactory.getLogger("net.dv8tion.jda.internal.audio.AudioPacket")).setLevel(decryptLevel);

        if (DebugLogging.isBasicEnabled()) debugLogger.debug("Connecting to Discord Bot");
        try {
            api = JDABuilder.createDefault(BOT_TOKEN)
                    .enableIntents(
                            GatewayIntent.GUILD_MEMBERS,
                            GatewayIntent.MESSAGE_CONTENT,
                            GatewayIntent.GUILD_PRESENCES
                    )
                    .enableCache(CacheFlag.ONLINE_STATUS, CacheFlag.ACTIVITY)
                    .setMemberCachePolicy(MemberCachePolicy.ALL)
                    .setChunkingFilter(ChunkingFilter.ALL)
                    .setAudioModuleConfig(VoiceEncryption.audioModuleConfig())
                    .setEventPassthrough(true)
                    .addEventListeners(listeners)
                    .setEnableShutdownHook(false)
                    .setStatus(OnlineStatus.INVISIBLE)
                    .build();
        } catch (ErrorResponseException e) {
            logger.error("Unable to connect to discord. Aborting!", e);
            System.exit(1);
        }
    }

    public void reconnect() throws InterruptedException {
        if (DebugLogging.isBasicEnabled()) debugLogger.debug("Reconnecting to Discord Bot");
        if (api != null) {
            if (DebugLogging.isBasicEnabled()) debugLogger.debug("Shutting bot down.");
            api.shutdown();

            if (!api.awaitShutdown(30, TimeUnit.SECONDS)) {
                if (DebugLogging.isBasicEnabled()) debugLogger.debug("Bot shutdown exceeded timeout, forcing shutdown.");
                api.shutdownNow();
            }
        }

        connect();
        if (DebugLogging.isBasicEnabled()) debugLogger.debug("Awaiting bot to be ready.");

        if (api == null)
            throw new IllegalStateException("API not initialized, despide it was started");

        api.awaitReady();
    }
}
