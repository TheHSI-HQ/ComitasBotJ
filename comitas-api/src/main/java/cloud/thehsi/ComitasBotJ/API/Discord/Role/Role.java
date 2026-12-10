package cloud.thehsi.ComitasBotJ.API.Discord.Role;

import cloud.thehsi.ComitasBotJ.API.Discord.Guild.Guild;
import cloud.thehsi.ComitasBotJ.API.Discord.Message.Components.Component;
import cloud.thehsi.ComitasBotJ.API.Discord.Permission;
import cloud.thehsi.ComitasBotJ.API.Discord.RequiresBotPermission;
import cloud.thehsi.ComitasBotJ.API.Discord.RequiresBotPermission.Scope;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.Unmodifiable;

import java.awt.*;
import java.util.Collection;
import java.util.List;

/**
 * Represents a role
 */
@SuppressWarnings("unused")
public interface Role {
    /**
     * Returns the role's Name.
     *
     * @return The role's Name.
     */
    @NotNull
    String getName();

    /**
     * Returns the role's ID.
     *
     * @return The role's ID
     */
    long getId();

    /**
     * Get the position of the role
     *
     * @return The position of the role
     */
    int getPosition();

    /**
     * Generates a Mention-String ({@code <@&ROLEID>}).
     * <p>
     * Putting this String in any Discord Message, will mention this Role.
     *
     * @return The generated Mention-Component
     */
    @NotNull
    Component mention();

    /**
     * Returns the role primary color.
     *
     * @return The role primary color
     */
    @Nullable
    Color getPrimaryColor();

    /**
     * Returns the role secondary color.
     *
     * @return The role secondary color
     */
    @Nullable
    Color getSecondaryColor();

    /**
     * Returns the role tertiary color.
     *
     * @return The role tertiary color
     */
    @Nullable
    Color getTertiaryColor();

    /**
     * Returns the role's name in its color in console ascii codes.
     * <p>
     * This is meant for printing the role to the console whilst preserving
     * the role's colors as it would be shown in discord.
     *
     * @return The role's name with its color for console logging
     */
    @NotNull
    String getConsoleLoggableName();

    /**
     * Generates a list of all role permissions
     *
     * @return The generated list of permissions
     */
    @NotNull
    @Unmodifiable
    List<Permission> getPermissions();

    /**
     * Get the guild of this role
     *
     * @return The role's guild
     */
    @NotNull
    Guild getGuild();

    /**
     * Are members with this role shown separately in the member list
     *
     * @return Is the role hoisted
     */
    boolean isHoisted();

    /**
     * Show members with this role separately in the member list. The bot can only edit roles below its highest role.
     *
     * @param hoisted Should the role be hoisted
     * @throws cloud.thehsi.ComitasBotJ.API.Discord.Exceptions.RoleHierarchyException If the role isn't below the bot's highest role
     */
    @RequiresBotPermission(value = Permission.MANAGE_ROLES, scope = Scope.GUILD)
    void setHoisted(boolean hoisted);

    /**
     * Can everyone mention this role
     *
     * @return Is the role mentionable
     */
    boolean isMentionable();

    /**
     * Allow everyone to mention this role. The bot can only edit roles below its highest role.
     *
     * @param mentionable Should the role be mentionable
     * @throws cloud.thehsi.ComitasBotJ.API.Discord.Exceptions.RoleHierarchyException If the role isn't below the bot's highest role
     */
    @RequiresBotPermission(value = Permission.MANAGE_ROLES, scope = Scope.GUILD)
    void setMentionable(boolean mentionable);

    /**
     * Is this role managed by an integration (e.g. a bot's own role or the booster role), managed roles can't be edited
     *
     * @return Is the role managed
     */
    boolean isManaged();

    /**
     * Is this the {@code @everyone} role
     *
     * @return Is this the public role
     */
    boolean isPublicRole();

    /**
     * Rename this role. The bot can only edit roles below its highest role.
     *
     * @param name The new name, 1-100 characters
     * @throws cloud.thehsi.ComitasBotJ.API.Discord.Exceptions.RoleHierarchyException If the role isn't below the bot's highest role
     */
    @RequiresBotPermission(value = Permission.MANAGE_ROLES, scope = Scope.GUILD)
    void setName(@NotNull String name);

    /**
     * Set the (primary) color of this role. The bot can only edit roles below its highest role.
     *
     * @param color The new color, null for none
     * @throws cloud.thehsi.ComitasBotJ.API.Discord.Exceptions.RoleHierarchyException If the role isn't below the bot's highest role
     */
    @RequiresBotPermission(value = Permission.MANAGE_ROLES, scope = Scope.GUILD)
    void setColor(@Nullable Color color);

    /**
     * Replace the permissions of this role. The bot can only edit roles below its highest role,
     * and only grant permissions it has itself.
     *
     * @param permissions The new permissions
     * @throws cloud.thehsi.ComitasBotJ.API.Discord.Exceptions.RoleHierarchyException If the role isn't below the bot's highest role
     */
    @RequiresBotPermission(value = Permission.MANAGE_ROLES, scope = Scope.GUILD)
    void setPermissions(@NotNull Collection<Permission> permissions);

    /**
     * Move this role in the role list. The bot can only move roles below its highest role, and only below it.
     *
     * @param position The new position, see {@link #getPosition()}, 0 is directly above {@code @everyone}
     * @throws cloud.thehsi.ComitasBotJ.API.Discord.Exceptions.RoleHierarchyException If the role or the position isn't below the bot's highest role
     */
    @RequiresBotPermission(value = Permission.MANAGE_ROLES, scope = Scope.GUILD)
    void setPosition(int position);

    /**
     * Delete this role, members lose it. The bot can only delete roles below its highest role.
     *
     * @throws cloud.thehsi.ComitasBotJ.API.Discord.Exceptions.RoleHierarchyException If the role isn't below the bot's highest role
     */
    @RequiresBotPermission(value = Permission.MANAGE_ROLES, scope = Scope.GUILD)
    void delete();
}
