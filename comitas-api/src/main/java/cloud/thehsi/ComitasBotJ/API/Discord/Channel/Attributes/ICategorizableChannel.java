package cloud.thehsi.ComitasBotJ.API.Discord.Channel.Attributes;

import cloud.thehsi.ComitasBotJ.API.Discord.Channel.Category;
import cloud.thehsi.ComitasBotJ.API.Discord.Permission;
import cloud.thehsi.ComitasBotJ.API.Discord.RequiresBotPermission;
import org.jetbrains.annotations.Nullable;

/**
 * A guild channel, which can be placed in a {@link Category}
 */
@SuppressWarnings("unused")
public interface ICategorizableChannel extends IManageableChannel {
    /**
     * Get the category of this channel
     *
     * @return The category, or null if the channel isn't in one
     */
    @Nullable
    Category getCategory();

    /**
     * Move this channel into a category, its permission overrides stay as they are
     *
     * @param category The category, or null to move the channel out of its category
     * @throws IllegalArgumentException If the category belongs to another guild
     */
    @RequiresBotPermission(Permission.MANAGE_CHANNEL)
    void setCategory(@Nullable Category category);

    /**
     * Replace the permission overrides of this channel with the ones of its category
     *
     * @throws IllegalStateException If the channel isn't in a category
     */
    @RequiresBotPermission(value = {Permission.MANAGE_CHANNEL, Permission.MANAGE_ROLES})
    void syncPermissionsWithCategory();

    /**
     * Are the permission overrides of this channel the same as the ones of its category
     *
     * @return If the permissions are synced, false if the channel isn't in a category
     */
    boolean isSyncedWithCategory();
}
