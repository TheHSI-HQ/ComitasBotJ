package cloud.thehsi.ComitasBotJ.API.Discord.Modal;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Unmodifiable;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * A popup form with text fields, shown in response to a command or a button press,
 * see {@link ModalCapableInteraction#replyModal(Modal)}.
 * <pre>{@code
 * ctx.replyModal(Modal.create("feedback", "Send feedback", submitted ->
 *                 submitted.replyEphemeral(Component.text("Thanks, " + submitted.getValue("name"))))
 *         .addTextInput(TextInput.shortText("name", "Your name").setMaxLength(32))
 *         .addTextInput(TextInput.paragraph("text", "Feedback").setRequired(false)));
 * }</pre>
 * The callback runs, once the user submits the modal. Users can close it without submitting, the callback doesn't run then.
 */
@SuppressWarnings("unused")
public final class Modal {
    /**
     * The maximum length of a title
     */
    public static final int TITLE_MAX_LENGTH = 45;
    /**
     * The maximum length of the modal's and the text fields' ids
     */
    public static final int ID_MAX_LENGTH = 64;
    /**
     * The maximum amount of text fields
     */
    public static final int MAX_TEXT_INPUTS = 5;

    private final @NotNull String id;
    private final @NotNull String title;
    private final @NotNull Consumer<ModalSubmittedContext> onSubmit;
    private final @NotNull List<TextInput> textInputs = new ArrayList<>();

    private Modal(@NotNull String id, @NotNull String title, @NotNull Consumer<ModalSubmittedContext> onSubmit) {
        if (id.isBlank() || id.length() > ID_MAX_LENGTH)
            throw new IllegalArgumentException("The id must be 1-" + ID_MAX_LENGTH + " characters");
        if (title.isBlank() || title.length() > TITLE_MAX_LENGTH)
            throw new IllegalArgumentException("The title must be 1-" + TITLE_MAX_LENGTH + " characters");
        this.id = id;
        this.title = title;
        this.onSubmit = onSubmit;
    }

    /**
     * Create a modal, add at least one text field before showing it
     *
     * @param id       Identifies the modal in {@link ModalSubmittedContext#getModalId()}
     * @param title    The title, up to {@link #TITLE_MAX_LENGTH} characters
     * @param onSubmit Runs once the user submits the modal
     * @return The modal
     */
    @NotNull
    public static Modal create(@NotNull String id, @NotNull String title, @NotNull Consumer<ModalSubmittedContext> onSubmit) {
        return new Modal(id, title, onSubmit);
    }

    /**
     * Add a text field below the others
     *
     * @param textInput The text field
     * @return This modal
     * @throws IllegalArgumentException If the modal has {@link #MAX_TEXT_INPUTS} fields, or one with the same id
     */
    @NotNull
    public Modal addTextInput(@NotNull TextInput textInput) {
        if (textInputs.size() >= MAX_TEXT_INPUTS)
            throw new IllegalArgumentException("A modal can't have more than " + MAX_TEXT_INPUTS + " text fields");
        if (textInputs.stream().anyMatch(existing -> existing.getId().equals(textInput.getId())))
            throw new IllegalArgumentException("The modal already has a text field with the id '" + textInput.getId() + "'");
        textInputs.add(textInput);
        return this;
    }

    /**
     * @return The id of the modal
     */
    @NotNull
    public String getId() {
        return id;
    }

    /**
     * @return The title of the modal
     */
    @NotNull
    public String getTitle() {
        return title;
    }

    /**
     * @return The callback, which runs once the modal is submitted
     */
    @NotNull
    public Consumer<ModalSubmittedContext> getOnSubmit() {
        return onSubmit;
    }

    /**
     * @return The text fields, from top to bottom
     */
    @NotNull
    @Unmodifiable
    public List<TextInput> getTextInputs() {
        return List.copyOf(textInputs);
    }
}
