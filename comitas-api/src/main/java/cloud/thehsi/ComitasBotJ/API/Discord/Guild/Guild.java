package cloud.thehsi.ComitasBotJ.API.Discord.Guild;

import cloud.thehsi.ComitasBotJ.API.Discord.Channel.*;
import cloud.thehsi.ComitasBotJ.API.Discord.Permission;
import cloud.thehsi.ComitasBotJ.API.Discord.RequiresBotPermission;
import cloud.thehsi.ComitasBotJ.API.Discord.RequiresBotPermission.Scope;
import cloud.thehsi.ComitasBotJ.API.Discord.Role.Role;
import cloud.thehsi.ComitasBotJ.API.Discord.User.Member;
import cloud.thehsi.ComitasBotJ.API.Discord.User.User;
import cloud.thehsi.ComitasBotJ.API.Discord.Voice.VoiceConnection;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.Unmodifiable;

import java.awt.*;
import java.util.Collection;
import java.util.List;

/**
 * Represents a guild
 */
@SuppressWarnings("unused")
public interface Guild {
    /**
     * Returns the guild's Name.
     *
     * @return The guild's Name.
     */
    @NotNull
    String getName();

    /**
     * Returns the guild's ID.
     *
     * @return The guild's ID
     */
    long getId();

    /**
     * Get a channel in this guild by id
     *
     * @param id The channels id
     * @return The channel if found
     */
    @Nullable
    Channel getChannelById(long id);

    /**
     * Get a channel in this guild by id
     *
     * @param id The channels id
     * @return The channel if found
     */
    @Nullable
    Channel getChannelById(@NotNull String id);

    /**
     * Returns the default channel of the guild
     *
     * @return The default channel of this guild.
     */
    @Nullable
    GuildChannel getDefaultChannel();

    /**
     * Get the guild icon
     *
     * @return The url of the icon if present
     */
    @Nullable
    String getIconUrl();

    /**
     * Get the guild banner
     *
     * @return The url of the banner if present
     */
    @Nullable
    String getBannerUrl();

    /**
     * Get a member from user, if not a member returns null
     *
     * @param user The user to look up
     * @return The member or null
     */
    @Nullable
    Member getMember(@NotNull User user);

    /**
     * Returns a list of Invites of the guild.
     *
     * @return An invitation list of this guild.
     */
    @RequiresBotPermission(value = Permission.MANAGE_GUILD, scope = Scope.GUILD)
    @NotNull
    @Unmodifiable
    List<Invite> getInvites();

    /**
     * Returns a list of users who are banned in this guild.
     *
     * @return A list of banned users in this guild.
     */
    @RequiresBotPermission(value = Permission.BAN_MEMBERS, scope = Scope.GUILD)
    @NotNull
    @Unmodifiable
    List<Ban> getBans();

    /**
     * Returns a list of Members of the guild.
     *
     * @return A member list of this guild.
     */
    @NotNull
    @Unmodifiable
    List<Member> getMembers();

    /**
     * Returns a list of Roles of the guild.
     *
     * @return A role list of this guild.
     */
    @NotNull
    @Unmodifiable
    List<Role> getRoles();

    /**
     * Returns a role based on its id.
     *
     * @param id The role id
     * @return The role if existing.
     */
    @Nullable
    Role getRoleById(long id);

    /**
     * Returns a role based on its id.
     *
     * @param id The role id
     * @return The role if existing.
     */
    @Nullable
    Role getRoleById(@NotNull String id);

    /**
     * Returns the member count of the guild.
     *
     * @return The member count of the guild.
     */
    int getMemberCount();

    /**
     * Get the description of this guild
     *
     * @return This guilds description
     */
    @Nullable
    String getDescription();

    /**
     * Is this guild a community?
     *
     * @return Is this guild a community?
     */
    boolean isCommunity();

    /**
     * Returns a list of Channels of the guild.
     *
     * @return A channel list of this guild.
     */
    @NotNull
    @Unmodifiable
    List<Channel> getChannels();

    /**
     * Kick this member
     *
     * @param member The member to be kicked
     */
    @RequiresBotPermission(value = Permission.KICK_MEMBERS, scope = Scope.GUILD)
    void kick(@NotNull Member member);

    /**
     * Kick this member
     *
     * @param member The member to be kicked
     * @param reason The kick reason
     */
    @RequiresBotPermission(value = Permission.KICK_MEMBERS, scope = Scope.GUILD)
    void kick(@NotNull Member member, @Nullable String reason);

    /**
     * Ban a member
     *
     * @param member The member to be banned
     * @return The ban
     */
    @RequiresBotPermission(value = Permission.BAN_MEMBERS, scope = Scope.GUILD)
    @NotNull
    Ban ban(@NotNull Member member);

    /**
     * Ban a member
     *
     * @param member The member to be banned
     * @param reason The ban reason
     * @return The ban
     */
    @RequiresBotPermission(value = Permission.BAN_MEMBERS, scope = Scope.GUILD)
    @NotNull
    Ban ban(@NotNull Member member, @Nullable String reason);

    /**
     * Ban and delete the last {@code deletionPeriodHours} hours of message from a member
     *
     * @param member              The member to be banned
     * @param deletionPeriodHours The amount of hours of messages to delete alongside the ban
     * @return The ban
     */
    @RequiresBotPermission(value = Permission.BAN_MEMBERS, scope = Scope.GUILD)
    @NotNull
    Ban ban(@NotNull Member member, @Nullable Integer deletionPeriodHours);

    /**
     * Ban and delete the last {@code deletionPeriodHours} hours of message from a member
     *
     * @param member              The member to be banned
     * @param reason              The ban reason
     * @param deletionPeriodHours The amount of hours of messages to delete alongside the ban
     * @return The ban
     */
    @RequiresBotPermission(value = Permission.BAN_MEMBERS, scope = Scope.GUILD)
    @NotNull
    Ban ban(@NotNull Member member, @Nullable String reason, @Nullable Integer deletionPeriodHours);

    /**
     * Unban a user
     *
     * @param user The user to be unbanned
     */
    @RequiresBotPermission(value = Permission.BAN_MEMBERS, scope = Scope.GUILD)
    void unban(@NotNull User user);

    /**
     * Is the bot a member of this guild
     *
     * @return Is the bot a member of this guild
     */
    boolean amIMember();

    /**
     * Get the {@code @everyone} role, every member has it
     *
     * @return The public role
     */
    @NotNull
    Role getPublicRole();

    /**
     * Get the categories of this guild
     *
     * @return The categories, sorted by position
     */
    @NotNull
    @Unmodifiable
    List<Category> getCategories();

    /**
     * Get a category by id
     *
     * @param id The category id
     * @return The category, or null if there is none with that id
     */
    @Nullable
    Category getCategoryById(long id);

    /**
     * Create a category
     *
     * @param name The category name, 1-100 characters
     * @return The new category
     */
    @RequiresBotPermission(value = Permission.MANAGE_CHANNEL, scope = Scope.GUILD)
    @NotNull
    Category createCategory(@NotNull String name);

    /**
     * Create a text channel
     *
     * @param name     The channel name, 1-100 characters
     * @param category The category to create it in (it inherits the category's permission overrides), null for none
     * @return The new channel
     */
    @RequiresBotPermission(value = Permission.MANAGE_CHANNEL, scope = Scope.GUILD)
    @NotNull
    TextChannel createTextChannel(@NotNull String name, @Nullable Category category);

    /**
     * Create a voice channel
     *
     * @param name     The channel name, 1-100 characters
     * @param category The category to create it in (it inherits the category's permission overrides), null for none
     * @return The new channel
     */
    @RequiresBotPermission(value = Permission.MANAGE_CHANNEL, scope = Scope.GUILD)
    @NotNull
    VoiceChannel createVoiceChannel(@NotNull String name, @Nullable Category category);

    /**
     * Create a stage channel, requires the guild to be a community ({@link #isCommunity()})
     *
     * @param name     The channel name, 1-100 characters
     * @param category The category to create it in (it inherits the category's permission overrides), null for none
     * @return The new channel
     */
    @RequiresBotPermission(value = Permission.MANAGE_CHANNEL, scope = Scope.GUILD)
    @NotNull
    StageChannel createStageChannel(@NotNull String name, @Nullable Category category);

    /**
     * Create an announcement channel, requires the guild to be a community ({@link #isCommunity()})
     *
     * @param name     The channel name, 1-100 characters
     * @param category The category to create it in (it inherits the category's permission overrides), null for none
     * @return The new channel
     */
    @RequiresBotPermission(value = Permission.MANAGE_CHANNEL, scope = Scope.GUILD)
    @NotNull
    NewsChannel createNewsChannel(@NotNull String name, @Nullable Category category);

    /**
     * Create a forum channel
     *
     * @param name     The channel name, 1-100 characters
     * @param category The category to create it in (it inherits the category's permission overrides), null for none
     * @return The new channel
     */
    @RequiresBotPermission(value = Permission.MANAGE_CHANNEL, scope = Scope.GUILD)
    @NotNull
    ForumChannel createForumChannel(@NotNull String name, @Nullable Category category);

    /**
     * Create a role without permissions, it is placed above {@code @everyone}
     *
     * @param name The role name, 1-100 characters
     * @return The new role
     */
    @RequiresBotPermission(value = Permission.MANAGE_ROLES, scope = Scope.GUILD)
    @NotNull
    Role createRole(@NotNull String name);

    /**
     * Create a role, it is placed above {@code @everyone}. The bot can only grant permissions it has itself.
     *
     * @param name        The role name, 1-100 characters
     * @param color       The role color, null for none
     * @param permissions The permissions of the role
     * @return The new role
     */
    @RequiresBotPermission(value = Permission.MANAGE_ROLES, scope = Scope.GUILD)
    @NotNull
    Role createRole(@NotNull String name, @Nullable Color color, @NotNull Collection<Permission> permissions);

    /**
     * Get the bot's voice connection in this guild
     *
     * @return The connection, or null if the bot isn't connected to a voice channel of this guild
     */
    @Nullable
    VoiceConnection getVoiceConnection();
}
