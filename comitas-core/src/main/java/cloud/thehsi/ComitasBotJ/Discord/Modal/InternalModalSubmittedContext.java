package cloud.thehsi.ComitasBotJ.Discord.Modal;

import cloud.thehsi.ComitasBotJ.API.Discord.Interaction.InteractionAlreadyUsedException;
import cloud.thehsi.ComitasBotJ.API.Discord.Message.Components.Component;
import cloud.thehsi.ComitasBotJ.API.Discord.Message.MessageData;
import cloud.thehsi.ComitasBotJ.API.Discord.Message.MyMessage;
import cloud.thehsi.ComitasBotJ.API.Discord.Modal.ModalSubmittedContext;
import cloud.thehsi.ComitasBotJ.API.Discord.User.Member;
import cloud.thehsi.ComitasBotJ.App.DebugLogging;
import cloud.thehsi.ComitasBotJ.Discord.InternalInteractionContext;
import cloud.thehsi.ComitasBotJ.Discord.Message.InternalMyMessage;
import cloud.thehsi.ComitasBotJ.Discord.Message.MessageDataParser;
import cloud.thehsi.ComitasBotJ.Discord.User.InternalMember;
import net.dv8tion.jda.api.events.interaction.ModalInteractionEvent;
import net.dv8tion.jda.api.interactions.modals.ModalInteraction;
import net.dv8tion.jda.api.interactions.modals.ModalMapping;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.LinkedHashMap;
import java.util.Map;

public class InternalModalSubmittedContext extends InternalInteractionContext implements ModalSubmittedContext {
    private final @NotNull ModalInteraction interaction;
    private final @NotNull String modalId;
    private final @NotNull Map<String, String> values;
    private boolean used = false;

    public InternalModalSubmittedContext(@NotNull ModalInteractionEvent event, @NotNull String modalId) {
        super(event.getInteraction());
        this.interaction = event.getInteraction();
        this.modalId = modalId;

        Map<String, String> values = new LinkedHashMap<>();
        for (ModalMapping mapping : interaction.getValues()) {
            String value = mapping.getAsOptionalString();
            if (value != null && !value.isEmpty()) values.put(mapping.getCustomId(), value);
        }
        this.values = Map.copyOf(values);
    }

    @Override
    public @NotNull String getModalId() {
        DebugLogging.action();
        return modalId;
    }

    @Override
    public @Nullable String getValue(@NotNull String textInputId) {
        DebugLogging.action(textInputId);
        return values.get(textInputId);
    }

    @Override
    public @NotNull Map<String, String> getValues() {
        DebugLogging.action();
        return values;
    }

    @Override
    public @Nullable Member getMember() {
        DebugLogging.action();
        return interaction.getMember() == null ? null : new InternalMember(interaction.getMember());
    }

    @Override
    public @Nullable MyMessage getMessage() {
        DebugLogging.action();
        return interaction.getMessage() == null ? null : new InternalMyMessage(interaction.getMessage());
    }

    @Override
    public void acknowledge() {
        DebugLogging.action();
        if (used) return;
        used = true;
        interaction.deferReply().complete();
    }

    @Override
    public @NotNull MyMessage reply(@NotNull Component message, boolean ephemeral) throws InteractionAlreadyUsedException {
        DebugLogging.action(message, ephemeral);
        return reply(message.asMessageData(), ephemeral);
    }

    @Override
    public @NotNull MyMessage reply(@NotNull MessageData messageData, boolean ephemeral) throws InteractionAlreadyUsedException {
        DebugLogging.action(messageData, ephemeral);
        if (used)
            // Follow up messages keep the ephemeral flag and work in channels the bot can't write to
            return MessageDataParser.send(messageData, data -> new InternalMyMessage(
                    interaction.getHook().sendMessage(data).setEphemeral(ephemeral).complete()
            ));
        used = true;

        return MessageDataParser.send(messageData, data -> new InternalMyMessage(
                interaction.reply(data).setEphemeral(ephemeral).complete().retrieveOriginal().complete()
        ));
    }

    @Override
    public @NotNull MyMessage reply(@NotNull Component message) throws InteractionAlreadyUsedException {
        DebugLogging.action(message);
        return reply(message, false);
    }

    @Override
    public @NotNull MyMessage reply(@NotNull MessageData messageData) throws InteractionAlreadyUsedException {
        DebugLogging.action(messageData);
        return reply(messageData, false);
    }

    @Override
    public @NotNull MyMessage replyEphemeral(@NotNull Component message) throws InteractionAlreadyUsedException {
        DebugLogging.action(message);
        return reply(message, true);
    }

    @Override
    public @NotNull MyMessage replyEphemeral(@NotNull MessageData messageData) throws InteractionAlreadyUsedException {
        DebugLogging.action(messageData);
        return reply(messageData, true);
    }
}
