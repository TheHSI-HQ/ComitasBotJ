package cloud.thehsi.ComitasBotJ.Discord.Commands;

import cloud.thehsi.ComitasBotJ.API.Discord.Channel.MessageChannel;
import cloud.thehsi.ComitasBotJ.API.Discord.Commands.CommandRanContext;
import cloud.thehsi.ComitasBotJ.API.Discord.Guild.Guild;
import cloud.thehsi.ComitasBotJ.API.Discord.Interaction.InteractionAlreadyUsedException;
import cloud.thehsi.ComitasBotJ.API.Discord.Message.Components.Component;
import cloud.thehsi.ComitasBotJ.API.Discord.Message.MessageData;
import cloud.thehsi.ComitasBotJ.API.Discord.Message.MyMessage;
import cloud.thehsi.ComitasBotJ.API.Discord.Modal.Modal;
import cloud.thehsi.ComitasBotJ.API.Discord.User.Member;
import cloud.thehsi.ComitasBotJ.App.DebugLogging;
import cloud.thehsi.ComitasBotJ.Discord.Channel.InternalMessageChannel;
import cloud.thehsi.ComitasBotJ.Discord.Guild.InternalGuild;
import cloud.thehsi.ComitasBotJ.Discord.InternalInteractionContext;
import cloud.thehsi.ComitasBotJ.Discord.Message.InternalMyMessage;
import cloud.thehsi.ComitasBotJ.Discord.Message.MessageDataParser;
import cloud.thehsi.ComitasBotJ.Discord.Modal.ModalCallbackManager;
import cloud.thehsi.ComitasBotJ.Discord.User.InternalMember;
import cloud.thehsi.ComitasBotJ.Main;
import net.dv8tion.jda.api.interactions.commands.SlashCommandInteraction;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class InternalCommandRanContext extends InternalInteractionContext implements CommandRanContext {
    final @Nullable Guild guild;
    final @Nullable Member sender;
    final @NotNull MessageChannel channel;
    @NotNull
    final String commandName;
    @Nullable
    final String subcommandName;
    @Nullable
    final String subcommandGroup;
    @NotNull
    final SlashCommandInteraction interaction;
    boolean used = false;
    private @NotNull
    final Logger logger = LoggerFactory.getLogger(Main.LOGGER_ROOT_PATH + ".Command.CommandRanContext");

    public InternalCommandRanContext(@NotNull SlashCommandInteraction interaction) {
        super(interaction);
        this.sender = interaction.getMember() == null ? null : new InternalMember(interaction.getMember());
        this.channel = new InternalMessageChannel(interaction.getMessageChannel());
        this.guild = interaction.getGuild() == null ? null : new InternalGuild(interaction.getGuild());
        this.commandName = interaction.getName();
        this.subcommandName = interaction.getSubcommandName();
        this.subcommandGroup = interaction.getSubcommandGroup();

        this.interaction = interaction;
    }

    @Override
    @Nullable
    public Member getSender() {
        DebugLogging.action();
        return sender;
    }

    @Override
    public void acknowledge() {
        DebugLogging.action();
        if (used)
            return;
        used = true;
        interaction.deferReply().complete();
    }

    @Override
    public void replyModal(@NotNull Modal modal) throws InteractionAlreadyUsedException {
        DebugLogging.action(modal);
        if (used)
            throw new InteractionAlreadyUsedException("A modal has to be the first reply to an interaction");
        net.dv8tion.jda.api.modals.Modal jdaModal = ModalCallbackManager.register(modal);
        used = true;
        interaction.replyModal(jdaModal).complete();
    }

    @Override
    public @NotNull MessageChannel getChannel() {
        DebugLogging.action();
        return channel;
    }

    @Override
    @Nullable
    public Guild getGuild() {
        DebugLogging.action();
        return guild;
    }

    @Override
    public @NotNull String getCommandName() {
        DebugLogging.action();
        return commandName;
    }

    @Override
    public @Nullable String getSubcommandName() {
        DebugLogging.action();
        return subcommandName;
    }

    @Override
    public @Nullable String getSubcommandGroup() {
        DebugLogging.action();
        return subcommandGroup;
    }

    @Override
    public @NotNull MyMessage reply(@NotNull Component message, boolean ephemeral) throws InteractionAlreadyUsedException {
        DebugLogging.action(message, ephemeral);
        return reply(message.asMessageData(), ephemeral);
    }

    @Override
    public @NotNull MyMessage reply(@NotNull MessageData messageData, boolean ephemeral) throws InteractionAlreadyUsedException {
        DebugLogging.action(messageData, ephemeral);
        if (used) {
            // Follow up messages keep the ephemeral flag and work in channels the bot can't write to
            if (DebugLogging.isBasicEnabled())
                logger.debug("[{}] This interaction has already been acknowledged or replied to, sending a follow up message", interaction.getFullCommandName());
            return MessageDataParser.send(messageData, data -> new InternalMyMessage(
                    this.interaction.getHook().sendMessage(data).setEphemeral(ephemeral).complete()
            ));
        }
        used = true;

        return MessageDataParser.send(messageData, data -> new InternalMyMessage(
                this.interaction.reply(data).setEphemeral(ephemeral).complete().retrieveOriginal().complete()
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
