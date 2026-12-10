package cloud.thehsi.ComitasBotJ.Discord.Voice;

import cloud.thehsi.ComitasBotJ.API.Bot.Comitas;
import cloud.thehsi.ComitasBotJ.API.Discord.Channel.Channel;
import cloud.thehsi.ComitasBotJ.API.Discord.Channel.VoiceChannel;
import cloud.thehsi.ComitasBotJ.API.Discord.Guild.Guild;
import cloud.thehsi.ComitasBotJ.API.Discord.Permission;
import cloud.thehsi.ComitasBotJ.API.Discord.User.User;
import cloud.thehsi.ComitasBotJ.API.Discord.Voice.*;
import cloud.thehsi.ComitasBotJ.API.Plugin.Plugin;
import cloud.thehsi.ComitasBotJ.API.Plugin.PluginPermission;
import cloud.thehsi.ComitasBotJ.App.DebugLogging;
import cloud.thehsi.ComitasBotJ.Discord.BotPermissions;
import cloud.thehsi.ComitasBotJ.Discord.Channel.ChannelTypeResolver;
import cloud.thehsi.ComitasBotJ.Discord.Guild.InternalGuild;
import cloud.thehsi.ComitasBotJ.Discord.User.InternalUser;
import cloud.thehsi.ComitasBotJ.Main;
import net.dv8tion.jda.api.audio.AudioReceiveHandler;
import net.dv8tion.jda.api.audio.AudioSendHandler;
import net.dv8tion.jda.api.audio.UserAudio;
import net.dv8tion.jda.api.audio.hooks.ConnectionListener;
import net.dv8tion.jda.api.audio.hooks.ConnectionStatus;
import net.dv8tion.jda.api.entities.channel.middleman.AudioChannel;
import net.dv8tion.jda.api.managers.AudioManager;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.Unmodifiable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.ByteBuffer;
import java.time.Duration;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * The bot's voice connection in one guild, the send and receive handler of its {@link AudioManager}
 */
public final class InternalVoiceConnection implements VoiceConnection, AudioSendHandler, AudioReceiveHandler, ConnectionListener {
    private static final @NotNull Logger logger = LoggerFactory.getLogger(Main.LOGGER_ROOT_PATH + ".Voice");
    private static final long POLL_MILLIS = 50;

    private final @NotNull net.dv8tion.jda.api.entities.Guild guild;
    private final @Nullable Plugin owner;
    private final @NotNull List<InternalRecording> recordings = new CopyOnWriteArrayList<>();
    private final @NotNull VoiceMixer mixer = new VoiceMixer();
    /**
     * Ticks the mixer every 20 ms while something is recorded, null otherwise
     */
    private @Nullable ScheduledExecutorService recordingClock;
    private volatile @Nullable InternalPlayback playback;
    private volatile @NotNull ConnectionStatus status = ConnectionStatus.NOT_CONNECTED;
    private volatile boolean closed;
    /**
     * Did this connection start connecting, statuses before belong to a previous connection
     */
    private volatile boolean connecting;

    InternalVoiceConnection(@NotNull net.dv8tion.jda.api.entities.Guild guild, @Nullable Plugin owner) {
        this.guild = guild;
        this.owner = owner;
    }

    @Nullable
    Plugin owner() {
        return owner;
    }

    boolean isClosed() {
        return closed;
    }

    @NotNull
    private AudioManager audioManager() {
        return guild.getAudioManager();
    }

    /**
     * Connects (or moves) to a channel, returns before the connection is established
     */
    void open(@NotNull AudioChannel channel) {
        AudioManager manager = audioManager();
        manager.setSendingHandler(this);
        manager.setReceivingHandler(this);
        manager.setConnectionListener(this);
        // A deafened bot receives no audio, the recordings would stay silent
        manager.setSelfDeafened(false);
        manager.openAudioConnection(channel);
    }

    // --- VoiceConnection ---

    @Override
    public @NotNull Guild getGuild() {
        DebugLogging.action();
        return new InternalGuild(guild);
    }

    @Override
    public @Nullable VoiceChannel getChannel() {
        DebugLogging.action();
        if (closed) return null;
        AudioChannel channel = audioManager().getConnectedChannel();
        if (channel == null) return null;
        Channel resolved = ChannelTypeResolver.resolve(channel);
        return resolved instanceof VoiceChannel voiceChannel ? voiceChannel : null;
    }

    @Override
    public boolean isConnected() {
        DebugLogging.action();
        return !closed && status == ConnectionStatus.CONNECTED;
    }

    @Override
    public boolean awaitConnection(@NotNull Duration timeout) throws InterruptedException {
        DebugLogging.action(timeout);
        if (Thread.currentThread().getName().contains("MainWS-"))
            throw new IllegalStateException("awaitConnection can't be called in event handlers, commands or interactions, "
                    + "they run on the thread, which receives the connection from Discord. Use a scheduler task instead.");

        long deadline = System.nanoTime() + timeout.toNanos();
        while (true) {
            if (closed) throw new VoiceConnectionException("The voice connection was closed (" + status + ")");
            if (status == ConnectionStatus.CONNECTED) return true;
            if (System.nanoTime() >= deadline) return false;
            //noinspection BusyWait // JDA has no future for the connection
            Thread.sleep(POLL_MILLIS);
        }
    }

    @Override
    public void disconnect() {
        DebugLogging.action();
        close();
        audioManager().closeAudioConnection();
    }

    @Override
    public @NotNull Playback play(@NotNull AudioSource source) {
        DebugLogging.action(source);
        if (closed) throw new IllegalStateException("The voice connection is closed");
        if (!(source instanceof InternalAudioSource internal))
            throw new IllegalArgumentException("AudioSource was not created by Comitas");

        AudioChannel channel = audioManager().getConnectedChannel();
        if (channel != null) BotPermissions.require(guild, channel, Permission.SPEAK);

        InternalPlayback started = new InternalPlayback(internal, Comitas.getPluginManager().getPlugin());
        InternalPlayback previous = playback;
        playback = started;
        if (previous != null) previous.finish();
        return started;
    }

    @Override
    public @Nullable Playback getPlayback() {
        DebugLogging.action();
        InternalPlayback current = playback;
        return current == null || current.isFinished() ? null : current;
    }

    @Override
    public void stopPlayback() {
        DebugLogging.action();
        InternalPlayback current = playback;
        playback = null;
        if (current != null) current.finish();
    }

    @Override
    public @NotNull Recording recordChannel(@NotNull Duration maxDuration) {
        DebugLogging.action(maxDuration);
        return startRecording(null, maxDuration);
    }

    @Override
    public @NotNull Recording recordUser(@NotNull User user, @NotNull Duration maxDuration) {
        DebugLogging.action(user, maxDuration);
        if (!(user instanceof InternalUser internal))
            throw new IllegalArgumentException("User was not created by Comitas");
        return startRecording(internal.user, maxDuration);
    }

    @NotNull
    private Recording startRecording(@Nullable net.dv8tion.jda.api.entities.User user, @NotNull Duration maxDuration) {
        if (!Comitas.getPluginManager().hasPermission(PluginPermission.VOICE_RECORDING))
            throw new SecurityException("Recording voice channels requires the " + PluginPermission.VOICE_RECORDING.getKey() + " permission");
        if (closed) throw new IllegalStateException("The voice connection is closed");
        if (maxDuration.isNegative() || maxDuration.isZero() || maxDuration.compareTo(MAX_RECORDING_DURATION) > 0)
            throw new IllegalArgumentException("The maximum duration must be positive and at most " + MAX_RECORDING_DURATION.toMinutes() + " minutes");

        InternalRecording recording = new InternalRecording(user, maxDuration, Comitas.getPluginManager().getPlugin());
        recordings.add(recording);
        startRecordingClock();
        return recording;
    }

    @Override
    public @NotNull @Unmodifiable List<Recording> getRecordings() {
        DebugLogging.action();
        return recordings.stream().filter(InternalRecording::isRecording).map(e -> (Recording) e).toList();
    }

    private synchronized void startRecordingClock() {
        if (recordingClock != null) return;
        recordingClock = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread thread = new Thread(r, "ComitasVoiceRecording (" + guild.getName() + ")");
            thread.setDaemon(true);
            return thread;
        });
        // Fixed rate catches up after a delay, so every 20 ms of real time gets exactly one frame
        recordingClock.scheduleAtFixedRate(this::recordingTick, 20, 20, TimeUnit.MILLISECONDS);
    }

    private void recordingTick() {
        try {
            recordings.removeIf(recording -> !recording.isRecording());
            if (recordings.isEmpty()) {
                stopRecordingClock();
                return;
            }
            mixer.tick(recordings);
        } catch (RuntimeException e) {
            // An exception would cancel the clock, and with it every recording
            logger.error("Error while recording in {}", guild.getName(), e);
        }
    }

    private synchronized void stopRecordingClock() {
        if (recordingClock == null) return;
        recordingClock.shutdown();
        recordingClock = null;
        mixer.clear();
    }

    /**
     * Ends the playback and the recordings, the connection can't be used anymore
     */
    void close() {
        if (closed) return;
        closed = true;
        stopPlayback();
        recordings.forEach(InternalRecording::stop);
        stopRecordingClock();
        VoiceManager.remove(this);
    }

    /**
     * Stops what a plugin started, called when it is unloaded
     */
    void stopOwnedBy(@NotNull Plugin plugin) {
        InternalPlayback current = playback;
        if (current != null && current.owner() == plugin) stopPlayback();
        recordings.stream().filter(recording -> recording.owner() == plugin).forEach(InternalRecording::stop);
    }

    // --- AudioSendHandler, called by JDA every 20 ms ---

    @Override
    public boolean canProvide() {
        InternalPlayback current = playback;
        return current != null && current.canProvide();
    }

    @Override
    public @Nullable ByteBuffer provide20MsAudio() {
        InternalPlayback current = playback;
        if (current == null) return null;
        byte[] frame = current.nextFrame();
        return frame == null ? null : ByteBuffer.wrap(frame);
    }

    @Override
    public boolean isOpus() {
        InternalPlayback current = playback;
        return current != null && current.isOpus();
    }

    // --- AudioReceiveHandler ---

    @Override
    public boolean canReceiveCombined() {
        // The mixer mixes channel recordings itself
        return false;
    }

    @Override
    public boolean canReceiveUser() {
        return !recordings.isEmpty();
    }

    @Override
    public void handleUserAudio(@NotNull UserAudio userAudio) {
        long userId = userAudio.getUser().getIdLong();
        // Only buffered for recordings, which need the user: their own, or one of the whole channel
        if (recordings.stream().noneMatch(recording -> recording.userId() == 0 || recording.userId() == userId)) return;
        mixer.receive(userId, userAudio.getAudioData(1.0));
    }

    // --- ConnectionListener ---

    @Override
    public void onStatusChange(@NotNull ConnectionStatus status) {
        if (DebugLogging.isBasicEnabled()) logger.debug("Voice connection in {} is {}", guild.getName(), status);
        if (status.shouldReconnect()) {
            connecting = true;
            this.status = status;
            return;
        }
        // A previous connection of the guild, which is still shutting down, reports to the new listener
        if (!connecting) return;

        this.status = status;
        if (status != ConnectionStatus.SHUTTING_DOWN && status != ConnectionStatus.NOT_CONNECTED)
            logger.warn("The voice connection in {} was closed: {}", guild.getName(), status);
        close();
    }
}
