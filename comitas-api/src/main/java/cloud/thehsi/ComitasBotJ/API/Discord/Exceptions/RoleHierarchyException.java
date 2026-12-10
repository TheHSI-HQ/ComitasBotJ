package cloud.thehsi.ComitasBotJ.API.Discord.Exceptions;

import org.jetbrains.annotations.Nullable;

/**
 * Thrown if the bot tries to edit a role (or member), which isn't below its own highest role
 */
public class RoleHierarchyException extends RuntimeException {
    /**
     * @param message The exception message
     * @param cause   The cause, if any
     */
    public RoleHierarchyException(@Nullable String message, @Nullable Throwable cause) {
        super(message, cause);
    }
}
