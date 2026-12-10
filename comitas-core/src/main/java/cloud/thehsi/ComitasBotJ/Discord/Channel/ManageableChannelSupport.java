package cloud.thehsi.ComitasBotJ.Discord.Channel;

import cloud.thehsi.ComitasBotJ.API.Discord.Channel.Attributes.IManageableChannel;
import cloud.thehsi.ComitasBotJ.API.Discord.Channel.PermissionOverride;
import cloud.thehsi.ComitasBotJ.API.Discord.Permission;
import cloud.thehsi.ComitasBotJ.API.Discord.Role.Role;
import cloud.thehsi.ComitasBotJ.API.Discord.User.Member;
import cloud.thehsi.ComitasBotJ.App.DebugLogging;
import cloud.thehsi.ComitasBotJ.Discord.PermissionConversion;
import cloud.thehsi.ComitasBotJ.Discord.Role.InternalRole;
import cloud.thehsi.ComitasBotJ.Discord.User.InternalMember;
import net.dv8tion.jda.api.entities.IPermissionHolder;
import net.dv8tion.jda.api.entities.channel.attribute.IPermissionContainer;
import net.dv8tion.jda.api.entities.channel.attribute.IPositionableChannel;
import net.dv8tion.jda.api.entities.channel.middleman.GuildChannel;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;

/**
 * Implements {@link IManageableChannel} for every channel class, which has a JDA channel with permissions and a position
 */
public interface ManageableChannelSupport extends IManageableChannel {
    /**
     * @return The JDA channel, an {@link IPermissionContainer} and {@link IPositionableChannel}
     */
    @NotNull
    GuildChannel manageableChannel();

    @NotNull
    private IPermissionContainer permissionContainer() {
        return (IPermissionContainer) manageableChannel();
    }

    @Override
    default void setName(@NotNull String name) {
        DebugLogging.action(name);
        manageableChannel().getManager().setName(name).complete();
    }

    @Override
    default int getPosition() {
        DebugLogging.action();
        return ((IPositionableChannel) manageableChannel()).getPosition();
    }

    @Override
    default void setPosition(int position) {
        DebugLogging.action(position);
        ((IPositionableChannel) manageableChannel()).getManager().setPosition(position).complete();
    }

    @Override
    default void delete() {
        DebugLogging.action();
        manageableChannel().delete().complete();
    }

    @Override
    default @Nullable PermissionOverride getPermissionOverride(@NotNull Role role) {
        DebugLogging.action(role);
        return permissionOverride(holder(role));
    }

    @Override
    default @Nullable PermissionOverride getPermissionOverride(@NotNull Member member) {
        DebugLogging.action(member);
        return permissionOverride(holder(member));
    }

    @Override
    default void setPermissionOverride(@NotNull Role role, @NotNull Collection<Permission> allowed, @NotNull Collection<Permission> denied) {
        DebugLogging.action(role, allowed, denied);
        putPermissionOverride(holder(role), allowed, denied);
    }

    @Override
    default void setPermissionOverride(@NotNull Member member, @NotNull Collection<Permission> allowed, @NotNull Collection<Permission> denied) {
        DebugLogging.action(member, allowed, denied);
        putPermissionOverride(holder(member), allowed, denied);
    }

    @Override
    default void removePermissionOverride(@NotNull Role role) {
        DebugLogging.action(role);
        permissionContainer().getManager().removePermissionOverride(holder(role)).complete();
    }

    @Override
    default void removePermissionOverride(@NotNull Member member) {
        DebugLogging.action(member);
        permissionContainer().getManager().removePermissionOverride(holder(member)).complete();
    }

    @Nullable
    private PermissionOverride permissionOverride(@NotNull IPermissionHolder holder) {
        net.dv8tion.jda.api.entities.PermissionOverride override = permissionContainer().getPermissionOverride(holder);
        if (override == null) return null;
        return new PermissionOverride(PermissionConversion.fromJda(override.getAllowed()), PermissionConversion.fromJda(override.getDenied()));
    }

    private void putPermissionOverride(@NotNull IPermissionHolder holder, @NotNull Collection<Permission> allowed,
                                       @NotNull Collection<Permission> denied) {
        permissionContainer().getManager()
                .putPermissionOverride(holder, PermissionConversion.toJda(allowed), PermissionConversion.toJda(denied))
                .complete();
    }

    @NotNull
    private IPermissionHolder holder(@NotNull Role role) {
        if (!(role instanceof InternalRole(net.dv8tion.jda.api.entities.Role iRole)))
            throw new IllegalArgumentException("Role was not created by Comitas");
        if (iRole.getGuild().getIdLong() != manageableChannel().getGuild().getIdLong())
            throw new IllegalArgumentException("The role belongs to another guild");
        return iRole;
    }

    @NotNull
    private IPermissionHolder holder(@NotNull Member member) {
        if (!(member instanceof InternalMember internal))
            throw new IllegalArgumentException("Member was not created by Comitas");
        if (internal.member.getGuild().getIdLong() != manageableChannel().getGuild().getIdLong())
            throw new IllegalArgumentException("The member belongs to another guild");
        return internal.member;
    }
}
