package cloud.thehsi.ComitasBotJ.API.Discord.Channel.Attributes;

import cloud.thehsi.ComitasBotJ.API.Discord.Channel.PermissionOverride;
import cloud.thehsi.ComitasBotJ.API.Discord.Permission;
import cloud.thehsi.ComitasBotJ.API.Discord.RequiresBotPermission;
import cloud.thehsi.ComitasBotJ.API.Discord.Role.Role;
import cloud.thehsi.ComitasBotJ.API.Discord.User.Member;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;

/**
 * A guild channel, which can be renamed, moved, deleted and has permission overrides (every guild channel except threads)
 */
@SuppressWarnings("unused")
public interface IManageableChannel {
    /**
     * Rename this channel
     *
     * @param name The new name, 1-100 characters
     */
    @RequiresBotPermission(Permission.MANAGE_CHANNEL)
    void setName(@NotNull String name);

    /**
     * Get the position of this channel in the channel list
     *
     * @return The position, the lowest is shown at the top
     */
    int getPosition();

    /**
     * Move this channel in the channel list
     *
     * @param position The new position, the lowest is shown at the top
     */
    @RequiresBotPermission(Permission.MANAGE_CHANNEL)
    void setPosition(int position);

    /**
     * Delete this channel. Deleting a category doesn't delete its channels, they are moved out of it.
     */
    @RequiresBotPermission(Permission.MANAGE_CHANNEL)
    void delete();

    /**
     * Get the permissions this channel overrides for a role
     *
     * @param role The role
     * @return The override, or null if the channel doesn't override any permission of the role
     */
    @Nullable
    PermissionOverride getPermissionOverride(@NotNull Role role);

    /**
     * Get the permissions this channel overrides for a member
     *
     * @param member The member
     * @return The override, or null if the channel doesn't override any permission of the member
     */
    @Nullable
    PermissionOverride getPermissionOverride(@NotNull Member member);

    /**
     * Allow and deny permissions for a role in this channel, replacing its previous override.
     * <p>
     * Deny {@link Permission#VIEW_CHANNEL} to the {@code @everyone} role
     * ({@link cloud.thehsi.ComitasBotJ.API.Discord.Guild.Guild#getPublicRole()}) to make a channel private.
     * The bot can only allow or deny permissions it has itself.
     *
     * @param role    The role
     * @param allowed The explicitly allowed permissions
     * @param denied  The explicitly denied permissions
     */
    @RequiresBotPermission(Permission.MANAGE_ROLES)
    void setPermissionOverride(@NotNull Role role, @NotNull Collection<Permission> allowed, @NotNull Collection<Permission> denied);

    /**
     * Allow and deny permissions for a member in this channel, replacing their previous override.
     * The bot can only allow or deny permissions it has itself.
     *
     * @param member  The member
     * @param allowed The explicitly allowed permissions
     * @param denied  The explicitly denied permissions
     */
    @RequiresBotPermission(Permission.MANAGE_ROLES)
    void setPermissionOverride(@NotNull Member member, @NotNull Collection<Permission> allowed, @NotNull Collection<Permission> denied);

    /**
     * Remove the override of a role, it inherits its guild wide permissions again
     *
     * @param role The role
     */
    @RequiresBotPermission(Permission.MANAGE_ROLES)
    void removePermissionOverride(@NotNull Role role);

    /**
     * Remove the override of a member, they inherit their guild wide permissions again
     *
     * @param member The member
     */
    @RequiresBotPermission(Permission.MANAGE_ROLES)
    void removePermissionOverride(@NotNull Member member);
}
