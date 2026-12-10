package cloud.thehsi.ComitasBotJ.Discord;

import cloud.thehsi.ComitasBotJ.API.Discord.Permission;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Unmodifiable;

import java.util.Collection;
import java.util.EnumSet;
import java.util.List;

/**
 * Converts between API and JDA permissions, by their raw value
 */
public final class PermissionConversion {
    private PermissionConversion() {
    }

    @NotNull
    public static EnumSet<net.dv8tion.jda.api.Permission> toJda(@NotNull Collection<Permission> permissions) {
        return net.dv8tion.jda.api.Permission.getPermissions(Permission.asLong(permissions.toArray(Permission[]::new)));
    }

    @NotNull
    @Unmodifiable
    public static List<Permission> fromJda(@NotNull Collection<net.dv8tion.jda.api.Permission> permissions) {
        return List.of(Permission.fromLong(net.dv8tion.jda.api.Permission.getRaw(permissions)));
    }
}
