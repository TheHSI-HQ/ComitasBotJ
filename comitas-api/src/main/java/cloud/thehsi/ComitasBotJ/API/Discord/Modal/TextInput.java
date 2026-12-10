package cloud.thehsi.ComitasBotJ.API.Discord.Modal;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Objects;

/**
 * A text field of a {@link Modal}
 */
@SuppressWarnings("unused")
public final class TextInput {
    /**
     * The maximum length of a label
     */
    public static final int LABEL_MAX_LENGTH = 45;
    /**
     * The maximum length of a description and a placeholder
     */
    public static final int DESCRIPTION_MAX_LENGTH = 100;
    /**
     * The maximum length of the entered text
     */
    public static final int VALUE_MAX_LENGTH = 4000;

    private final @NotNull String id;
    private final @NotNull String label;
    private final @NotNull Style style;
    private @Nullable String description;
    private @Nullable String placeholder;
    private @Nullable String value;
    private boolean required = true;
    private int minLength = 0;
    private int maxLength = VALUE_MAX_LENGTH;

    private TextInput(@NotNull String id, @NotNull String label, @NotNull Style style) {
        if (id.isBlank() || id.length() > Modal.ID_MAX_LENGTH)
            throw new IllegalArgumentException("The id must be 1-" + Modal.ID_MAX_LENGTH + " characters");
        if (label.isBlank() || label.length() > LABEL_MAX_LENGTH)
            throw new IllegalArgumentException("The label must be 1-" + LABEL_MAX_LENGTH + " characters");
        this.id = id;
        this.label = label;
        this.style = style;
    }

    /**
     * Create a single line text field
     *
     * @param id    Identifies the field in {@link ModalSubmittedContext#getValue(String)}, unique within the modal
     * @param label The label shown above the field
     * @return The text field, required by default
     */
    @NotNull
    public static TextInput shortText(@NotNull String id, @NotNull String label) {
        return new TextInput(id, label, Style.SHORT);
    }

    /**
     * Create a multi line text field
     *
     * @param id    Identifies the field in {@link ModalSubmittedContext#getValue(String)}, unique within the modal
     * @param label The label shown above the field
     * @return The text field, required by default
     */
    @NotNull
    public static TextInput paragraph(@NotNull String id, @NotNull String label) {
        return new TextInput(id, label, Style.PARAGRAPH);
    }

    /**
     * @return The id of the field
     */
    @NotNull
    public String getId() {
        return id;
    }

    /**
     * @return The label of the field
     */
    @NotNull
    public String getLabel() {
        return label;
    }

    /**
     * @return Is it a single or multi line field
     */
    @NotNull
    public Style getStyle() {
        return style;
    }

    /**
     * @return The description, null if there is none
     */
    @Nullable
    public String getDescription() {
        return description;
    }

    /**
     * Set a description, shown below the label
     *
     * @param description The description, up to {@link #DESCRIPTION_MAX_LENGTH} characters, null for none
     * @return This text field
     */
    @NotNull
    public TextInput setDescription(@Nullable String description) {
        if (description != null && description.length() > DESCRIPTION_MAX_LENGTH)
            throw new IllegalArgumentException("The description must be at most " + DESCRIPTION_MAX_LENGTH + " characters");
        this.description = description;
        return this;
    }

    /**
     * @return The placeholder, null if there is none
     */
    @Nullable
    public String getPlaceholder() {
        return placeholder;
    }

    /**
     * Set a placeholder, shown while the field is empty
     *
     * @param placeholder The placeholder, up to {@link #DESCRIPTION_MAX_LENGTH} characters, null for none
     * @return This text field
     */
    @NotNull
    public TextInput setPlaceholder(@Nullable String placeholder) {
        if (placeholder != null && placeholder.length() > DESCRIPTION_MAX_LENGTH)
            throw new IllegalArgumentException("The placeholder must be at most " + DESCRIPTION_MAX_LENGTH + " characters");
        this.placeholder = placeholder;
        return this;
    }

    /**
     * @return The pre-filled text, null if there is none
     */
    @Nullable
    public String getValue() {
        return value;
    }

    /**
     * Pre-fill the field
     *
     * @param value The text, null for an empty field
     * @return This text field
     */
    @NotNull
    public TextInput setValue(@Nullable String value) {
        if (value != null && value.length() > VALUE_MAX_LENGTH)
            throw new IllegalArgumentException("The value must be at most " + VALUE_MAX_LENGTH + " characters");
        this.value = value;
        return this;
    }

    /**
     * @return Does the field have to be filled in
     */
    public boolean isRequired() {
        return required;
    }

    /**
     * Set if the field has to be filled in
     *
     * @param required Is the field required, true by default
     * @return This text field
     */
    @NotNull
    public TextInput setRequired(boolean required) {
        this.required = required;
        return this;
    }

    /**
     * @return The minimum length of the entered text
     */
    public int getMinLength() {
        return minLength;
    }

    /**
     * Set the minimum length of the entered text
     *
     * @param minLength 0 to {@link #VALUE_MAX_LENGTH}
     * @return This text field
     */
    @NotNull
    public TextInput setMinLength(int minLength) {
        if (minLength < 0 || minLength > VALUE_MAX_LENGTH)
            throw new IllegalArgumentException("The minimum length must be 0-" + VALUE_MAX_LENGTH);
        this.minLength = minLength;
        return this;
    }

    /**
     * @return The maximum length of the entered text
     */
    public int getMaxLength() {
        return maxLength;
    }

    /**
     * Set the maximum length of the entered text
     *
     * @param maxLength 1 to {@link #VALUE_MAX_LENGTH}
     * @return This text field
     */
    @NotNull
    public TextInput setMaxLength(int maxLength) {
        if (maxLength < 1 || maxLength > VALUE_MAX_LENGTH)
            throw new IllegalArgumentException("The maximum length must be 1-" + VALUE_MAX_LENGTH);
        this.maxLength = maxLength;
        return this;
    }

    @Override
    public boolean equals(@Nullable Object o) {
        return o instanceof TextInput other && id.equals(other.id) && label.equals(other.label) && style == other.style
                && Objects.equals(description, other.description) && Objects.equals(placeholder, other.placeholder)
                && Objects.equals(value, other.value) && required == other.required && minLength == other.minLength
                && maxLength == other.maxLength;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, label, style, description, placeholder, value, required, minLength, maxLength);
    }

    /**
     * How many lines a {@link TextInput} has
     */
    public enum Style {
        /**
         * A single line
         */
        SHORT,
        /**
         * Multiple lines
         */
        PARAGRAPH
    }
}
