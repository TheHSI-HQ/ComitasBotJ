package cloud.thehsi.ComitasBotJ.API.Discord.Channel;

import cloud.thehsi.ComitasBotJ.API.Discord.Channel.Attributes.IManageableChannel;
import cloud.thehsi.ComitasBotJ.API.Discord.Permission;
import cloud.thehsi.ComitasBotJ.API.Discord.RequiresBotPermission;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Unmodifiable;

import java.util.List;

/**
 * Represents a category, which groups channels in the channel list
 */
@SuppressWarnings("unused")
public interface Category extends Channel, GuildChannel, IManageableChannel {
    /**
     * Get the channels in this category
     *
     * @return The channels, sorted by position
     */
    @NotNull
    @Unmodifiable
    List<Channel> getChannels();

    /**
     * Create a text channel in this category, it inherits the permission overrides of the category
     *
     * @param name The channel name
     * @return The new channel
     */
    @RequiresBotPermission(Permission.MANAGE_CHANNEL)
    @NotNull
    TextChannel createTextChannel(@NotNull String name);

    /**
     * Create a voice channel in this category, it inherits the permission overrides of the category
     *
     * @param name The channel name
     * @return The new channel
     */
    @RequiresBotPermission(Permission.MANAGE_CHANNEL)
    @NotNull
    VoiceChannel createVoiceChannel(@NotNull String name);
}
