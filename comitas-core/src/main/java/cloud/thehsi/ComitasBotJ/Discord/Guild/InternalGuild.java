package cloud.thehsi.ComitasBotJ.Discord.Guild;

import cloud.thehsi.ComitasBotJ.API.Discord.Channel.*;
import cloud.thehsi.ComitasBotJ.API.Discord.Guild.Ban;
import cloud.thehsi.ComitasBotJ.API.Discord.Guild.Guild;
import cloud.thehsi.ComitasBotJ.API.Discord.Guild.Invite;
import cloud.thehsi.ComitasBotJ.API.Discord.Permission;
import cloud.thehsi.ComitasBotJ.API.Discord.Role.Role;
import cloud.thehsi.ComitasBotJ.API.Discord.User.Member;
import cloud.thehsi.ComitasBotJ.API.Discord.User.User;
import cloud.thehsi.ComitasBotJ.API.Discord.Voice.VoiceConnection;
import cloud.thehsi.ComitasBotJ.App.DebugLogging;
import cloud.thehsi.ComitasBotJ.Discord.Channel.*;
import cloud.thehsi.ComitasBotJ.Discord.PermissionConversion;
import cloud.thehsi.ComitasBotJ.Discord.Role.InternalRole;
import cloud.thehsi.ComitasBotJ.Discord.User.InternalMember;
import cloud.thehsi.ComitasBotJ.Discord.User.InternalUser;
import cloud.thehsi.ComitasBotJ.Discord.Voice.VoiceManager;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.awt.*;
import java.util.Collection;
import java.util.List;

public record InternalGuild(net.dv8tion.jda.api.entities.Guild guild) implements Guild {
    @Override
    public @NotNull String getName() {
        DebugLogging.action();
        return guild.getName();
    }

    @Override
    public long getId() {
        DebugLogging.action();
        return guild.getIdLong();
    }

    @Override
    public @Nullable Channel getChannelById(long id) {
        DebugLogging.action();
        return getChannelById(String.valueOf(id));
    }

    @Override
    public @Nullable Channel getChannelById(@NotNull String id) {
        DebugLogging.action();
        net.dv8tion.jda.api.entities.channel.middleman.GuildChannel channel =
                guild.getChannelById(net.dv8tion.jda.api.entities.channel.middleman.GuildChannel.class, id);
        if (channel == null) return null;
        return ChannelTypeResolver.resolve(channel);
    }

    @Override
    public @Nullable GuildChannel getDefaultChannel() {
        DebugLogging.action();
        net.dv8tion.jda.api.entities.channel.middleman.GuildChannel defaultChannel = guild.getDefaultChannel();

        if (defaultChannel == null) return null;

        Channel channel = ChannelTypeResolver.resolve(defaultChannel);

        if (channel instanceof GuildChannel guildChannel)
            return guildChannel;
        return null;
    }

    @Override
    public @Nullable String getIconUrl() {
        DebugLogging.action();
        return guild.getIconUrl();
    }

    @Override
    public @Nullable String getBannerUrl() {
        DebugLogging.action();
        return guild.getBannerUrl();
    }

    @Override
    public @Nullable Member getMember(@NotNull User user) {
        DebugLogging.action(user);
        net.dv8tion.jda.api.entities.User iUser = ((InternalUser) user).user;
        net.dv8tion.jda.api.entities.Member iMember = guild.getMember(iUser);

        return iMember == null ? null : new InternalMember(iMember);
    }

    @Override
    public @NotNull List<Invite> getInvites() {
        DebugLogging.action();
        return guild.retrieveInvites().complete().stream()
                .map(e -> (Invite) new InternalInvite(e))
                .toList();
    }

    @Override
    public @NotNull List<Ban> getBans() {
        DebugLogging.action();
        return guild.retrieveBanList().complete().stream()
                .map(e -> (Ban) (new InternalBan(
                        new InternalUser(e.getUser()),
                        e.getReason(),
                        this
                )))
                .toList();
    }

    @Override
    public @NotNull List<Member> getMembers() {
        DebugLogging.action();
        return guild.getMembers().stream()
                .map(e -> (Member) new InternalMember(e))
                .toList();
    }

    @Override
    public @NotNull List<Role> getRoles() {
        DebugLogging.action();
        return guild.getRoles().stream()
                .map(e -> (Role) new InternalRole(e))
                .toList();
    }

    @Override
    @Nullable
    public Role getRoleById(long id) {
        net.dv8tion.jda.api.entities.Role role = guild.getRoleById(id);
        if (role == null)
            return null;
        return new InternalRole(role);
    }

    @Override
    @Nullable
    public Role getRoleById(@NotNull String id) {
        DebugLogging.action(id);
        net.dv8tion.jda.api.entities.Role role = guild.getRoleById(id);
        if (role == null)
            return null;
        return new InternalRole(role);
    }

    @Override
    public int getMemberCount() {
        DebugLogging.action();
        return guild.getMemberCount();
    }

    @Override
    public @Nullable String getDescription() {
        DebugLogging.action();
        return guild().getDescription();
    }

    @Override
    public boolean isCommunity() {
        DebugLogging.action();
        return guild.getFeatures().contains("COMMUNITY");
    }

    @Override
    public @NotNull List<Channel> getChannels() {
        DebugLogging.action();
        return guild.getChannels().stream()
                .map(ChannelTypeResolver::resolve)
                .toList();
    }

    @Override
    public void kick(@NotNull Member member) {
        DebugLogging.action(member);
        member.kick();
    }

    @Override
    public void kick(@NotNull Member member, @Nullable String reason) {
        DebugLogging.action(member, reason);
        if (reason == null)
            member.kick();
        else
            member.kick(reason);
    }

    @Override
    public @NotNull Ban ban(@NotNull Member member) {
        DebugLogging.action(member);
        return member.ban();
    }

    @Override
    public @NotNull Ban ban(@NotNull Member member, @Nullable String reason) {
        DebugLogging.action(member, reason);
        if (reason == null)
            return member.ban();
        return member.ban(reason);
    }

    @Override
    public @NotNull Ban ban(@NotNull Member member, @Nullable Integer deletionPeriodHours) {
        DebugLogging.action(member, deletionPeriodHours);
        if (deletionPeriodHours == null)
            return member.ban();
        return member.ban(deletionPeriodHours);
    }

    @Override
    public @NotNull Ban ban(@NotNull Member member, @Nullable String reason, @Nullable Integer deletionPeriodHours) {
        DebugLogging.action(member, reason, deletionPeriodHours);
        if (deletionPeriodHours == null && reason == null)
            return member.ban();
        else if (deletionPeriodHours == null)
            return member.ban(reason);
        else if (reason == null)
            return member.ban(deletionPeriodHours);
        return member.ban(reason, deletionPeriodHours);
    }

    @Override
    public void unban(@NotNull User user) {
        DebugLogging.action(user);
        guild.unban(((InternalUser) user).user).complete();
    }

    @Override
    public boolean amIMember() {
        DebugLogging.action();
        return guild().isMember(guild().getJDA().getSelfUser());
    }

    @Override
    public @NotNull Role getPublicRole() {
        DebugLogging.action();
        return new InternalRole(guild.getPublicRole());
    }

    @Override
    public @NotNull List<Category> getCategories() {
        DebugLogging.action();
        return guild.getCategories().stream()
                .map(category -> (Category) new InternalCategory(category))
                .toList();
    }

    @Override
    public @Nullable Category getCategoryById(long id) {
        DebugLogging.action(id);
        net.dv8tion.jda.api.entities.channel.concrete.Category category = guild.getCategoryById(id);
        return category == null ? null : new InternalCategory(category);
    }

    @Override
    public @NotNull Category createCategory(@NotNull String name) {
        DebugLogging.action(name);
        return new InternalCategory(guild.createCategory(name).complete());
    }

    @Override
    public @NotNull TextChannel createTextChannel(@NotNull String name, @Nullable Category category) {
        DebugLogging.action(name, category);
        return new InternalTextChannel(guild.createTextChannel(name, parent(category)).complete());
    }

    @Override
    public @NotNull VoiceChannel createVoiceChannel(@NotNull String name, @Nullable Category category) {
        DebugLogging.action(name, category);
        return new InternalVoiceChannel(guild.createVoiceChannel(name, parent(category)).complete());
    }

    @Override
    public @NotNull StageChannel createStageChannel(@NotNull String name, @Nullable Category category) {
        DebugLogging.action(name, category);
        return new InternalStageChannel(guild.createStageChannel(name, parent(category)).complete());
    }

    @Override
    public @NotNull NewsChannel createNewsChannel(@NotNull String name, @Nullable Category category) {
        DebugLogging.action(name, category);
        return new InternalNewsChannel(guild.createNewsChannel(name, parent(category)).complete());
    }

    @Override
    public @NotNull ForumChannel createForumChannel(@NotNull String name, @Nullable Category category) {
        DebugLogging.action(name, category);
        return new InternalForumChannel(guild.createForumChannel(name, parent(category)).complete());
    }

    @Nullable
    private net.dv8tion.jda.api.entities.channel.concrete.Category parent(@Nullable Category category) {
        if (category == null) return null;
        if (!(category instanceof InternalCategory internal))
            throw new IllegalArgumentException("Category was not created by Comitas");
        if (internal.category.getGuild().getIdLong() != guild.getIdLong())
            throw new IllegalArgumentException("The category belongs to another guild");
        return internal.category;
    }

    @Override
    public @NotNull Role createRole(@NotNull String name) {
        DebugLogging.action(name);
        return new InternalRole(guild.createRole().setName(name).setPermissions(0L).complete());
    }

    @Override
    public @NotNull Role createRole(@NotNull String name, @Nullable Color color, @NotNull Collection<Permission> permissions) {
        DebugLogging.action(name, color, permissions);
        return new InternalRole(guild.createRole()
                .setName(name)
                .setColor(color)
                .setPermissions(PermissionConversion.toJda(permissions))
                .complete());
    }

    @Override
    public @Nullable VoiceConnection getVoiceConnection() {
        DebugLogging.action();
        return VoiceManager.get(guild);
    }
}
