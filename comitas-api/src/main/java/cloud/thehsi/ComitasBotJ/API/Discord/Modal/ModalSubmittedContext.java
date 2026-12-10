package cloud.thehsi.ComitasBotJ.API.Discord.Modal;

import cloud.thehsi.ComitasBotJ.API.Discord.Interaction.RepliableInteraction;
import cloud.thehsi.ComitasBotJ.API.Discord.Message.MyMessage;
import cloud.thehsi.ComitasBotJ.API.Discord.User.Member;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.Unmodifiable;

import java.util.Map;

/**
 * Provides the entered values of a submitted {@link Modal}, the submission can be replied to
 */
@SuppressWarnings("unused")
public interface ModalSubmittedContext extends RepliableInteraction {
    /**
     * @return The id of the submitted modal
     */
    @NotNull
    String getModalId();

    /**
     * Get the text a user entered in a field
     *
     * @param textInputId The id of the {@link TextInput}
     * @return The entered text, null if the field doesn't exist or an optional field was left empty
     */
    @Nullable
    String getValue(@NotNull String textInputId);

    /**
     * @return The entered text of every field, by the id of the {@link TextInput} (empty fields are left out)
     */
    @NotNull
    @Unmodifiable
    Map<String, String> getValues();

    /**
     * @return The user as a member of the guild, null outside of guilds
     */
    @Nullable
    Member getMember();

    /**
     * @return The message with the button, which opened the modal, null if a command opened it
     */
    @Nullable
    MyMessage getMessage();
}
