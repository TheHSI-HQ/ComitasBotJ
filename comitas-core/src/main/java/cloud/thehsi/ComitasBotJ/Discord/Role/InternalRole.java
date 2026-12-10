package cloud.thehsi.ComitasBotJ.Discord.Role;

import cloud.thehsi.ComitasBotJ.API.Console.ConsoleColor;
import cloud.thehsi.ComitasBotJ.API.Discord.Guild.Guild;
import cloud.thehsi.ComitasBotJ.API.Discord.Message.Components.Component;
import cloud.thehsi.ComitasBotJ.API.Discord.Permission;
import cloud.thehsi.ComitasBotJ.API.Discord.Role.Role;
import cloud.thehsi.ComitasBotJ.App.DebugLogging;
import cloud.thehsi.ComitasBotJ.Discord.Guild.InternalGuild;
import cloud.thehsi.ComitasBotJ.Discord.PermissionConversion;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.awt.*;
import java.util.Collection;
import java.util.List;
import java.util.Objects;

public record InternalRole(net.dv8tion.jda.api.entities.Role role) implements Role {
    @Override
    public @NotNull String getName() {
        DebugLogging.action();
        return role.getName();
    }

    @Override
    public long getId() {
        DebugLogging.action();
        return role.getIdLong();
    }

    @Override
    public int getPosition() {
        DebugLogging.action();
        return role.getPosition();
    }

    @Override
    public @NotNull Component mention() {
        DebugLogging.action();
        return Component.raw(role.getAsMention());
    }

    @Override
    @Nullable
    public Color getPrimaryColor() {
        DebugLogging.action();
        return role.getColors().getPrimary();
    }

    @Override
    @Nullable
    public Color getSecondaryColor() {
        DebugLogging.action();
        return role.getColors().getSecondary();
    }

    @Override
    @Nullable
    public Color getTertiaryColor() {
        DebugLogging.action();
        return role.getColors().getTertiary();
    }

    @Override
    public @NotNull String getConsoleLoggableName() {
        DebugLogging.action();
        Color color = Objects.requireNonNullElse(getPrimaryColor(), new Color(153, 170, 181));

        return ConsoleColor.of(color) + getName() + ConsoleColor.RESET;
    }

    @Override
    public @NotNull List<Permission> getPermissions() {
        DebugLogging.action();
        return role.getPermissions().stream()
                .map(e -> Permission.fromValue(e.name()))
                .toList();
    }

    @Override
    public @NotNull Guild getGuild() {
        DebugLogging.action();
        return new InternalGuild(role.getGuild());
    }

    @Override
    public boolean isHoisted() {
        DebugLogging.action();
        return role.isHoisted();
    }

    @Override
    public void setHoisted(boolean hoisted) {
        DebugLogging.action(hoisted);
        role.getManager().setHoisted(hoisted).complete();
    }

    @Override
    public boolean isMentionable() {
        DebugLogging.action();
        return role.isMentionable();
    }

    @Override
    public void setMentionable(boolean mentionable) {
        DebugLogging.action(mentionable);
        role.getManager().setMentionable(mentionable).complete();
    }

    @Override
    public boolean isManaged() {
        DebugLogging.action();
        return role.isManaged();
    }

    @Override
    public boolean isPublicRole() {
        DebugLogging.action();
        return role.isPublicRole();
    }

    @Override
    public void setName(@NotNull String name) {
        DebugLogging.action(name);
        role.getManager().setName(name).complete();
    }

    @Override
    public void setColor(@Nullable Color color) {
        DebugLogging.action(color);
        role.getManager().setColor(color).complete();
    }

    @Override
    public void setPermissions(@NotNull Collection<Permission> permissions) {
        DebugLogging.action(permissions);
        role.getManager().setPermissions(PermissionConversion.toJda(permissions)).complete();
    }

    @Override
    public void setPosition(int position) {
        DebugLogging.action(position);
        // The order action leaves out @everyone, 0 is directly above it
        role.getGuild().modifyRolePositions().selectPosition(role).moveTo(position).complete();
    }

    @Override
    public void delete() {
        DebugLogging.action();
        role.delete().complete();
    }
}
