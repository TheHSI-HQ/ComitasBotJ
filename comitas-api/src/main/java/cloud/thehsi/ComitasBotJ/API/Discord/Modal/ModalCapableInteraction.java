package cloud.thehsi.ComitasBotJ.API.Discord.Modal;

import cloud.thehsi.ComitasBotJ.API.Discord.Interaction.InteractionAlreadyUsedException;
import cloud.thehsi.ComitasBotJ.API.Discord.Interaction.RepliableInteraction;
import org.jetbrains.annotations.NotNull;

/**
 * An interaction, which can be answered with a {@link Modal} (commands and button presses)
 */
@SuppressWarnings("unused")
public interface ModalCapableInteraction extends RepliableInteraction {
    /**
     * Show a modal to the user. This has to be the first reply, it isn't possible after
     * {@link #acknowledge()} or another reply, and has to happen within 3 seconds of the interaction.
     *
     * @param modal The modal to show, with at least one text field
     * @throws InteractionAlreadyUsedException If the interaction was already acknowledged or replied to
     * @throws IllegalArgumentException        If the modal has no text field
     */
    void replyModal(@NotNull Modal modal) throws InteractionAlreadyUsedException;
}
