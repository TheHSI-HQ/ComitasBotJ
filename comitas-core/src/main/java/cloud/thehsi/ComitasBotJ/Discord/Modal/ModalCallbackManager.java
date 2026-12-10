package cloud.thehsi.ComitasBotJ.Discord.Modal;

import cloud.thehsi.ComitasBotJ.API.Bot.Comitas;
import cloud.thehsi.ComitasBotJ.API.Discord.Modal.Modal;
import cloud.thehsi.ComitasBotJ.API.Discord.Modal.ModalSubmittedContext;
import cloud.thehsi.ComitasBotJ.API.Discord.Modal.TextInput;
import cloud.thehsi.ComitasBotJ.API.Plugin.Plugin;
import cloud.thehsi.ComitasBotJ.Main;
import cloud.thehsi.ComitasBotJ.Plugin.InternalPluginManager;
import net.dv8tion.jda.api.components.label.Label;
import net.dv8tion.jda.api.components.textinput.TextInputStyle;
import net.dv8tion.jda.api.events.interaction.ModalInteractionEvent;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.security.SecureRandom;
import java.util.Collections;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Consumer;

/**
 * Converts {@link Modal}s for JDA and runs their callbacks once they are submitted.
 * <p>
 * Every shown modal gets a unique custom id, so a modal of one plugin can't trigger the callback of another.
 */
public final class ModalCallbackManager {
    private static final @NotNull Logger logger = LoggerFactory.getLogger(Main.LOGGER_ROOT_PATH + ".Modal");
    private static final int MAX_CACHED_CALLBACKS = 10_000;
    private static final @NotNull SecureRandom random = new SecureRandom();

    private static final @NotNull Map<String, Registered> callbacks = Collections.synchronizedMap(
            new LinkedHashMap<>(16, 0.75f, false) {
                @Override
                protected boolean removeEldestEntry(@NotNull Map.Entry<String, Registered> eldest) {
                    return size() > MAX_CACHED_CALLBACKS;
                }
            }
    );

    private ModalCallbackManager() {
    }

    /**
     * Registers the modal's callback for the calling plugin
     *
     * @return The modal for JDA
     */
    @NotNull
    public static net.dv8tion.jda.api.modals.Modal register(@NotNull Modal modal) {
        if (modal.getTextInputs().isEmpty())
            throw new IllegalArgumentException("A modal needs at least one text field");

        byte[] bytes = new byte[8];
        random.nextBytes(bytes);
        // The prefix keeps the custom id within Discord's 100 characters (64 for the plugin's id)
        String customId = HexFormat.of().formatHex(bytes) + "#" + modal.getId();

        net.dv8tion.jda.api.modals.Modal.Builder builder = net.dv8tion.jda.api.modals.Modal.create(customId, modal.getTitle());
        for (TextInput input : modal.getTextInputs())
            builder.addComponents(toJda(input));

        callbacks.put(customId, new Registered(modal.getId(), modal.getOnSubmit(), Comitas.getPluginManager().getPlugin()));
        return builder.build();
    }

    @NotNull
    private static Label toJda(@NotNull TextInput input) {
        net.dv8tion.jda.api.components.textinput.TextInput.Builder builder = net.dv8tion.jda.api.components.textinput.TextInput
                .create(input.getId(), input.getStyle() == TextInput.Style.SHORT ? TextInputStyle.SHORT : TextInputStyle.PARAGRAPH)
                .setRequired(input.isRequired())
                .setRequiredRange(input.getMinLength(), input.getMaxLength());
        if (input.getPlaceholder() != null && !input.getPlaceholder().isEmpty())
            builder.setPlaceholder(input.getPlaceholder());
        if (input.getValue() != null && !input.getValue().isEmpty()) builder.setValue(input.getValue());

        return input.getDescription() == null || input.getDescription().isEmpty()
                ? Label.of(input.getLabel(), builder.build())
                : Label.of(input.getLabel(), input.getDescription(), builder.build());
    }

    public static void runCallback(@NotNull ModalInteractionEvent event) {
        Registered registered = callbacks.remove(event.getModalId());
        if (registered == null) return;

        Plugin previous = InternalPluginManager.setContextPlugin(registered.owner());
        try {
            registered.callback().accept(new InternalModalSubmittedContext(event, registered.modalId()));
        } catch (Exception | LinkageError e) {
            Plugin.PluginMetadata owner = Comitas.getPluginManager().lookupPlugin(registered.owner());
            logger.error("Error in a modal callback of plugin {}", owner == null ? "(unloaded)" : owner.name(), e);
        } finally {
            InternalPluginManager.restoreContextPlugin(previous);
        }
    }

    /**
     * Drops the callbacks of unloaded plugins, they must not run code of an unloaded plugin.
     */
    public static void unregisterAllExcept(@Nullable Plugin keep) {
        synchronized (callbacks) {
            callbacks.values().removeIf(registered -> registered.owner() != keep);
        }
    }

    /**
     * Removes the modal callbacks of one plugin.
     */
    public static void unregisterAll(@NotNull Plugin owner) {
        synchronized (callbacks) {
            callbacks.values().removeIf(registered -> registered.owner() == owner);
        }
    }

    private record Registered(@NotNull String modalId, @NotNull Consumer<ModalSubmittedContext> callback,
                              @NotNull Plugin owner) {
    }
}
