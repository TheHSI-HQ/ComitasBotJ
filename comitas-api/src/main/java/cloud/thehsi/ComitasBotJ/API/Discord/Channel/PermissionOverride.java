package cloud.thehsi.ComitasBotJ.API.Discord.Channel;

import cloud.thehsi.ComitasBotJ.API.Discord.Permission;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Unmodifiable;

import java.util.List;

/**
 * The permissions a channel explicitly allows or denies a role or member, overriding the guild wide permissions.
 * <p>
 * Permissions in neither list are inherited.
 *
 * @param allowed The explicitly allowed permissions
 * @param denied  The explicitly denied permissions
 */
public record PermissionOverride(@NotNull @Unmodifiable List<Permission> allowed,
                                 @NotNull @Unmodifiable List<Permission> denied) {
    /**
     * @param allowed The explicitly allowed permissions
     * @param denied  The explicitly denied permissions
     */
    public PermissionOverride {
        allowed = List.copyOf(allowed);
        denied = List.copyOf(denied);
    }
}
