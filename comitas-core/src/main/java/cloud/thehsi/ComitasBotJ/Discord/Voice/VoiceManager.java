package cloud.thehsi.ComitasBotJ.Discord.Voice;

import cloud.thehsi.ComitasBotJ.API.Bot.Comitas;
import cloud.thehsi.ComitasBotJ.API.Discord.Permission;
import cloud.thehsi.ComitasBotJ.API.Discord.Voice.VoiceConnection;
import cloud.thehsi.ComitasBotJ.API.Discord.Voice.VoiceConnectionException;
import cloud.thehsi.ComitasBotJ.API.Plugin.Plugin;
import cloud.thehsi.ComitasBotJ.Discord.BotPermissions;
import net.dv8tion.jda.api.entities.Guild;
import net.dv8tion.jda.api.entities.channel.middleman.AudioChannel;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * The bot's voice connections, one per guild
 */
public final class VoiceManager {
    private static final @NotNull Map<Long, InternalVoiceConnection> connections = new ConcurrentHashMap<>();

    private VoiceManager() {
    }

    /**
     * Connects to a channel, or moves the guild's connection there
     */
    @NotNull
    public static VoiceConnection join(@NotNull AudioChannel channel) {
        String unavailable = VoiceEncryption.unavailableReason();
        if (unavailable != null)
            throw new VoiceConnectionException("Voice is unavailable on this server, the DAVE encryption library couldn't be loaded: " + unavailable);

        Guild guild = channel.getGuild();
        BotPermissions.require(guild, channel, Permission.CONNECT);

        InternalVoiceConnection connection = connections.compute(guild.getIdLong(), (id, existing) ->
                existing != null && !existing.isClosed() ? existing : new InternalVoiceConnection(guild, Comitas.getPluginManager().getPlugin()));
        connection.open(channel);
        return connection;
    }

    /**
     * @return The guild's open connection, null if there is none
     */
    @Nullable
    public static VoiceConnection get(@NotNull Guild guild) {
        InternalVoiceConnection connection = connections.get(guild.getIdLong());
        return connection == null || connection.isClosed() ? null : connection;
    }

    static void remove(@NotNull InternalVoiceConnection connection) {
        connections.values().remove(connection);
    }

    /**
     * Stops the playbacks and recordings of an unloaded plugin, and closes the connections it opened
     */
    public static void unregisterAll(@NotNull Plugin plugin) {
        for (InternalVoiceConnection connection : List.copyOf(connections.values())) {
            if (connection.owner() == plugin) connection.disconnect();
            else connection.stopOwnedBy(plugin);
        }
    }

    /**
     * Like {@link #unregisterAll(Plugin)}, for every plugin except one
     */
    public static void unregisterAllExcept(@Nullable Plugin keep) {
        for (InternalVoiceConnection connection : List.copyOf(connections.values())) {
            if (connection.owner() != keep) connection.disconnect();
        }
    }

    /**
     * Closes every connection, when shutting down
     */
    public static void shutdown() {
        for (InternalVoiceConnection connection : List.copyOf(connections.values()))
            connection.disconnect();
    }
}
