package cloud.thehsi.ComitasBotJ.Discord;

import cloud.thehsi.ComitasBotJ.API.Discord.Message.Message;
import cloud.thehsi.ComitasBotJ.API.Discord.Message.Reaction.ReactionAction;
import cloud.thehsi.ComitasBotJ.API.Discord.User.User;
import cloud.thehsi.ComitasBotJ.API.Event.EventOrigin;
import cloud.thehsi.ComitasBotJ.API.Event.Events.*;
import cloud.thehsi.ComitasBotJ.App.DebugLogging;
import cloud.thehsi.ComitasBotJ.Bot.BotPresence;
import cloud.thehsi.ComitasBotJ.Bot.InternalBot;
import cloud.thehsi.ComitasBotJ.Discord.Channel.InternalStageChannel;
import cloud.thehsi.ComitasBotJ.Discord.Commands.InternalCommandRegistry;
import cloud.thehsi.ComitasBotJ.Discord.Guild.InternalGuild;
import cloud.thehsi.ComitasBotJ.Discord.Message.Actions.ButtonCallbackManager;
import cloud.thehsi.ComitasBotJ.Discord.Message.Cache.InternalMessageCache;
import cloud.thehsi.ComitasBotJ.Discord.Message.InternalMessage;
import cloud.thehsi.ComitasBotJ.Discord.Message.Reaction.InternalReaction;
import cloud.thehsi.ComitasBotJ.Discord.Modal.ModalCallbackManager;
import cloud.thehsi.ComitasBotJ.Discord.Role.InternalRole;
import cloud.thehsi.ComitasBotJ.Discord.Stage.InternalStageInstance;
import cloud.thehsi.ComitasBotJ.Discord.User.InternalMember;
import cloud.thehsi.ComitasBotJ.Discord.User.InternalUser;
import cloud.thehsi.ComitasBotJ.Event.EventManager;
import cloud.thehsi.ComitasBotJ.Event.Events.*;
import cloud.thehsi.ComitasBotJ.Main;
import cloud.thehsi.ComitasBotJ.Plugin.InternalPluginManager;
import net.dv8tion.jda.api.audit.ActionType;
import net.dv8tion.jda.api.entities.Role;
import net.dv8tion.jda.api.events.guild.GuildAuditLogEntryCreateEvent;
import net.dv8tion.jda.api.events.guild.GuildBanEvent;
import net.dv8tion.jda.api.events.guild.GuildUnbanEvent;
import net.dv8tion.jda.api.events.guild.member.GuildMemberJoinEvent;
import net.dv8tion.jda.api.events.guild.member.GuildMemberRemoveEvent;
import net.dv8tion.jda.api.events.guild.member.GuildMemberRoleAddEvent;
import net.dv8tion.jda.api.events.guild.member.GuildMemberRoleRemoveEvent;
import net.dv8tion.jda.api.events.guild.member.update.GuildMemberUpdateNicknameEvent;
import net.dv8tion.jda.api.events.interaction.ModalInteractionEvent;
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;
import net.dv8tion.jda.api.events.interaction.component.ButtonInteractionEvent;
import net.dv8tion.jda.api.events.message.MessageBulkDeleteEvent;
import net.dv8tion.jda.api.events.message.MessageDeleteEvent;
import net.dv8tion.jda.api.events.message.MessageUpdateEvent;
import net.dv8tion.jda.api.events.message.react.MessageReactionAddEvent;
import net.dv8tion.jda.api.events.message.react.MessageReactionRemoveEvent;
import net.dv8tion.jda.api.events.session.ReadyEvent;
import net.dv8tion.jda.api.events.stage.StageInstanceCreateEvent;
import net.dv8tion.jda.api.events.stage.StageInstanceDeleteEvent;
import net.dv8tion.jda.api.events.stage.update.StageInstanceUpdateTopicEvent;
import net.dv8tion.jda.api.events.user.update.UserUpdateGlobalNameEvent;
import net.dv8tion.jda.api.events.user.update.UserUpdateNameEvent;
import net.dv8tion.jda.api.exceptions.ErrorResponseException;
import net.dv8tion.jda.api.hooks.ListenerAdapter;
import net.dv8tion.jda.api.requests.ErrorResponse;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.concurrent.TimeUnit;

public class DiscordAPIListeners extends ListenerAdapter {
    final @NotNull Logger logger = LoggerFactory.getLogger(Main.LOGGER_ROOT_PATH + ".DiscordAPIListeners");
    final @NotNull Logger debugLogger = DebugLogging.getLogger();
    final @NotNull DiscordAPI api;
    final @NotNull EventManager eventManager;
    final @NotNull InternalCommandRegistry commandRegistry;
    final @NotNull InternalPluginManager pluginManager;
    final @NotNull InstanceLock instanceLock;
    boolean firstStartup = true;

    public DiscordAPIListeners(@NotNull DiscordAPI api, @NotNull EventManager eventManager, @NotNull InternalCommandRegistry commandRegistry, @NotNull InternalPluginManager pluginManager, @NotNull InstanceLock instanceLock) {
        this.eventManager = eventManager;
        this.commandRegistry = commandRegistry;
        this.pluginManager = pluginManager;
        this.instanceLock = instanceLock;
        this.api = api;
    }

    @Override
    public void onSlashCommandInteraction(@NotNull SlashCommandInteractionEvent event) {
        super.onSlashCommandInteraction(event);

        if (DebugLogging.isEventEnabled())
            debugLogger.debug("Command {} got ran, passingto registry.", event.getName());
        commandRegistry.handleCommand(event);
    }

    @Override
    public void onReady(@NotNull ReadyEvent event) {
        super.onReady(event);

        if (!instanceLock.acquire(event.getJDA(), Main.props().allowConcurrentInstances())) {
            new Thread(() -> System.exit(1), "ComitasInstanceLockExit").start();
            return;
        }
        if (DebugLogging.isEventEnabled()) debugLogger.debug("Setting Bot Presence.");

        BotPresence.apply(event.getJDA());

        // Plugins get enabled once connected, so the whole API is available to them
        pluginManager.enablePlugins();

        // Deprecated, but still fired for plugins which haven't migrated to onEnable yet
        if (DebugLogging.isEventEnabled()) debugLogger.debug("Firing a BotReadyEvent.");
        eventManager.callEvent(new InternalBotReadyEvent(
                new InternalBot(event.getJDA().getSelfUser(), eventManager)
        ));

        // Plugins registered their commands in onEnable, drop everything else
        if (DebugLogging.isEventEnabled()) debugLogger.debug("Pruning unused commands.");
        commandRegistry.pruneUnusedCommands();

        if (firstStartup) {
            if (Main.props().noCmd() || Main.props().strictSafeMode())
                logger.info("Done ({}s)! Press CTRL+C (^C) to quit", Main.getRuntimeMS() / 1000d);
            else
                logger.info("Done ({}s)! For help, type \"help\"", Main.getRuntimeMS() / 1000d);
        }

        firstStartup = false;
    }

    @Override
    public void onGuildMemberRoleAdd(@NotNull GuildMemberRoleAddEvent event) {
        for (Role role : event.getRoles()) {
            UserRoleAddedEvent userRoleAddedEvent = new InternalUserRoleAddedEvent(
                    new InternalMember(event.getMember()),
                    new InternalRole(role),
                    EventManager.resolveUndoLoopPrevention(UserRoleAddedEvent.class, event.getUser().getIdLong(), role.getIdLong())
            );

            if (DebugLogging.isEventEnabled()) debugLogger.debug("Firing a UserRoleAddedEvent.");
            eventManager.callEvent(userRoleAddedEvent);

            if (userRoleAddedEvent.willUndo()) {
                EventManager.addUndoLoopPrevention(UserRoleRemovedEvent.class, event.getUser().getIdLong(), role.getIdLong());
                event.getGuild().removeRoleFromMember(event.getUser(), role).queue(ignored -> {
                }, error -> {
                });
            }
        }
    }

    @Override
    public void onGuildMemberRoleRemove(@NotNull GuildMemberRoleRemoveEvent event) {
        for (Role role : event.getRoles()) {
            UserRoleRemovedEvent userRoleRemovedEvent = new InternalUserRoleRemovedEvent(
                    new InternalMember(event.getMember()),
                    new InternalRole(role),
                    EventManager.resolveUndoLoopPrevention(UserRoleRemovedEvent.class, event.getUser().getIdLong(), role.getIdLong())
            );

            if (DebugLogging.isEventEnabled()) debugLogger.debug("Firing a UserRoleRemovedEvent.");
            eventManager.callEvent(userRoleRemovedEvent);

            if (userRoleRemovedEvent.willUndo()) {
                EventManager.addUndoLoopPrevention(UserRoleAddedEvent.class, event.getUser().getIdLong(), role.getIdLong());
                event.getGuild().addRoleToMember(event.getUser(), role).queue();
            }
        }
    }

    @Override
    public void onMessageReactionAdd(@NotNull MessageReactionAddEvent event) {
        net.dv8tion.jda.api.entities.Member member = event.getMember();
        if (member == null) return;

        // Queued, blocking here would stall the JDA event thread for every reaction
        event.retrieveMessage().queue(retrieved -> {
            InternalMessage message = new InternalMessage(retrieved);

            ReactionUpdatedEvent reactionUpdatedEvent = new InternalReactionUpdatedEvent(
                    new InternalMember(member),
                    message,
                    new InternalReaction(event.getReaction(), message),
                    ReactionAction.INCREASED,
                    EventOrigin.EXTERNAL
            );

            if (DebugLogging.isEventEnabled())
                debugLogger.debug("Firing a ReactionUpdatedEvent.");
            eventManager.callEvent(reactionUpdatedEvent);

            if (reactionUpdatedEvent.willUndo()) {
                EventManager.addUndoLoopPrevention(ReactionUpdatedEvent.class, "remove", member.getIdLong(), event.getReaction().getMessageIdLong(), event.getEmoji().getName());
                retrieved.removeReaction(event.getReaction().getEmoji(), member.getUser()).queue();
            }
        }, error -> logger.warn("Failed to retrieve the message of a reaction", error));
    }

    @Override
    public void onMessageReactionRemove(@NotNull MessageReactionRemoveEvent event) {
        net.dv8tion.jda.api.entities.Member member = event.getMember();
        if (member == null) return;

        // Resolved now, so a queued callback can't consume the prevention of a later removal
        EventOrigin origin = EventManager.resolveUndoLoopPrevention(ReactionUpdatedEvent.class, "remove", member.getIdLong(), event.getReaction().getMessageIdLong(), event.getEmoji().getName());

        event.retrieveMessage().queue(retrieved -> {
            Message message = new InternalMessage(retrieved);
            // The fetched message only lists reactions that still have users
            ReactionAction action = retrieved.getReaction(event.getEmoji()) == null ? ReactionAction.REMOVED : ReactionAction.DECREASED;

            ReactionUpdatedEvent reactionUpdatedEvent = new InternalReactionUpdatedEvent(
                    new InternalMember(member),
                    message,
                    new InternalReaction(event.getReaction(), message),
                    action,
                    origin
            );

            if (DebugLogging.isEventEnabled())//noinspection LoggingSimilarMessage
                debugLogger.debug("Firing a ReactionUpdatedEvent.");
            eventManager.callEvent(reactionUpdatedEvent);

            if (reactionUpdatedEvent.willUndo()) {
                logger.warn("Cannot undo ReactionUpdatedEvent with a ReactionAction of DECREASED / REMOVED");
            }
        }, error -> logger.warn("Failed to retrieve the message of a reaction", error));
    }

    @Override
    public void onMessageReceived(@NotNull net.dv8tion.jda.api.events.message.MessageReceivedEvent event) {
        net.dv8tion.jda.api.entities.Message received = event.getMessage();
        InternalMessageCache.get().recordSent(received.getIdLong(), event.getChannel().getIdLong(),
                event.isFromGuild() ? event.getGuild().getIdLong() : 0, event.getAuthor().getIdLong(),
                received.getContentRaw(), received.getTimeCreated().toInstant());

        if (DebugLogging.isEventEnabled()) debugLogger.debug("Firing a MessageReceivedEvent.");
        MessageReceivedEvent messageReceivedEvent = new InternalMessageReceivedEvent(event);

        eventManager.callEvent(messageReceivedEvent);

        if (messageReceivedEvent.markedForDeletion()) event.getMessage().delete().queue(ignored -> {
        }, error -> {
        });
    }

    @Override
    public void onGuildMemberJoin(@NotNull GuildMemberJoinEvent event) {
        if (DebugLogging.isEventEnabled()) debugLogger.debug("Firing a UserJoinGuildEvent.");

        eventManager.callEvent(new InternalUserJoinGuildEvent(event));
    }

    @Override
    public void onGuildMemberRemove(@NotNull GuildMemberRemoveEvent event) {
        if (DebugLogging.isEventEnabled()) debugLogger.debug("Firing a UserLeaveGuildEvent.");

        eventManager.callEvent(new InternalUserLeaveGuildEvent(event));
    }

    @Override
    public void onGuildBan(@NotNull GuildBanEvent event) {
        if (DebugLogging.isEventEnabled()) debugLogger.debug("Firing a UserBannedEvent.");

        UserBannedEvent userBannedEvent = new InternalUserBannedEvent(event,
                EventManager.resolveUndoLoopPrevention(UserBannedEvent.class, event.getUser().getIdLong(), event.getGuild().getIdLong())
        );

        eventManager.callEvent(userBannedEvent);

        if (userBannedEvent.willUndo()) {
            EventManager.addUndoLoopPrevention(UserUnbannedEvent.class, event.getUser().getIdLong(), event.getGuild().getIdLong());
            event.getGuild().unban(event.getUser()).queue();
        }
    }

    @Override
    public void onGuildUnban(@NotNull GuildUnbanEvent event) {
        UserUnbannedEvent userUnbannedEvent = new InternalUserUnbannedEvent(event,
                EventManager.resolveUndoLoopPrevention(UserUnbannedEvent.class, event.getUser().getIdLong(), event.getGuild().getIdLong())
        );

        if (DebugLogging.isEventEnabled()) debugLogger.debug("Firing a UserUnbannedEvent.");
        eventManager.callEvent(userUnbannedEvent);

        if (userUnbannedEvent.willUndo()) {
            EventManager.addUndoLoopPrevention(UserBannedEvent.class, event.getUser().getIdLong(), event.getGuild().getIdLong());
            event.getGuild().ban(event.getUser(), 0, TimeUnit.SECONDS).queue();
        }
    }

    @Override
    public void onGuildAuditLogEntryCreate(@NotNull GuildAuditLogEntryCreateEvent event) {
        //noinspection SwitchStatementWithTooFewBranches // Will be expanded later
        switch (event.getEntry().getType()) {
            case ActionType.KICK:
                if (DebugLogging.isEventEnabled()) debugLogger.debug("Firing a UserKickedEvent.");

                InternalUser user = (InternalUser) User.fromId(event.getEntry().getTargetIdLong());

                if (user == null) try {
                    user = new InternalUser(
                            event.getJDA().retrieveUserById(event.getEntry().getTargetIdLong()).complete()
                    );
                } catch (ErrorResponseException e) {
                    if (e.getErrorResponse() == ErrorResponse.UNKNOWN_USER)
                        return;
                    throw e;
                }

                net.dv8tion.jda.api.entities.User mod_user = event.getEntry().getUser();
                net.dv8tion.jda.api.entities.Member mod_member = null;
                InternalMember moderator = null;

                if (mod_user != null)
                    mod_member = event.getGuild().getMember(mod_user);

                if (mod_member != null)
                    moderator = new InternalMember(mod_member);

                eventManager.callEvent(new InternalUserKickedEvent(
                        user,
                        moderator,
                        new InternalGuild(event.getGuild())
                ));
                break;
        }
    }

    @Override
    public void onUserUpdateName(@NotNull UserUpdateNameEvent event) {
        if (DebugLogging.isEventEnabled()) debugLogger.debug("Firing a UserChangeUserNameEvent.");
        eventManager.callEvent(new InternalUserChangeUserNameEvent(
                new InternalUser(event.getUser()),
                event.getOldName(),
                event.getNewName()
        ));
    }

    @Override
    public void onUserUpdateGlobalName(@NotNull UserUpdateGlobalNameEvent event) {
        if (DebugLogging.isEventEnabled()) debugLogger.debug("Firing a UserChangeGlobalDisplayNameEvent.");
        eventManager.callEvent(new InternalUserChangeGlobalDisplayNameEvent(
                new InternalUser(event.getUser()),
                event.getOldGlobalName(),
                event.getNewGlobalName()
        ));
    }

    @Override
    public void onGuildMemberUpdateNickname(@NotNull GuildMemberUpdateNicknameEvent event) {
        UserChangeGuildDisplayNameEvent userChangeGuildDisplayNameEvent = new InternalUserChangeGuildDisplayNameEvent(
                new InternalMember(event.getMember()),
                new InternalGuild(event.getGuild()),
                event.getOldNickname(),
                event.getNewNickname(),
                EventManager.resolveUndoLoopPrevention(UserChangeGuildDisplayNameEvent.class, event.getUser().getIdLong(), event.getGuild().getIdLong(), event.getNewNickname())
        );

        if (DebugLogging.isEventEnabled()) debugLogger.debug("Firing a UserChangeGuildDisplayNameEvent.");
        eventManager.callEvent(userChangeGuildDisplayNameEvent);

        if (userChangeGuildDisplayNameEvent.willUndo()) {
            EventManager.addUndoLoopPrevention(UserChangeGuildDisplayNameEvent.class, event.getUser().getIdLong(), event.getGuild().getIdLong(), event.getOldNickname());
            event.getGuild().modifyNickname(event.getMember(), event.getOldNickname()).queue();
        }
    }

    @Override
    public void onMessageDelete(@NotNull MessageDeleteEvent event) {
        if (DebugLogging.isEventEnabled()) debugLogger.debug("Firing a MessageDeletedEvent.");
        eventManager.callEvent(new InternalMessageDeletedEvent(event, InternalMessageCache.get().recordDeleted(event.getMessageIdLong())));
    }

    @Override
    public void onMessageBulkDelete(@NotNull MessageBulkDeleteEvent event) {
        // No MessageDeletedEvent is fired for bulk deletions (yet), but the cache should know about them
        for (String id : event.getMessageIds())
            InternalMessageCache.get().recordDeleted(Long.parseLong(id));
    }

    @Override
    public void onMessageUpdate(@NotNull MessageUpdateEvent event) {
        if (DebugLogging.isEventEnabled()) debugLogger.debug("Firing a MessageEditedEvent.");
        net.dv8tion.jda.api.entities.Message edited = event.getMessage();
        MessageEditedEvent messageEditedEvent = new InternalMessageEditedEvent(event, InternalMessageCache.get().recordEdited(
                edited.getIdLong(), event.getChannel().getIdLong(), event.isFromGuild() ? event.getGuild().getIdLong() : 0,
                event.getAuthor().getIdLong(), edited.getContentRaw(), edited.getTimeCreated().toInstant(),
                edited.getTimeEdited() == null ? null : edited.getTimeEdited().toInstant()));

        eventManager.callEvent(messageEditedEvent);

        if (messageEditedEvent.markedForDeletion()) event.getMessage().delete().queue(ignored -> {
        }, error -> {
        });
        super.onMessageUpdate(event);
    }

    @Override
    public void onModalInteraction(@NotNull ModalInteractionEvent event) {
        ModalCallbackManager.runCallback(event);
    }

    @Override
    public void onStageInstanceCreate(@NotNull StageInstanceCreateEvent event) {
        if (DebugLogging.isEventEnabled()) debugLogger.debug("Firing a StageStartedEvent.");
        eventManager.callEvent(new InternalStageEvents.Started(new InternalStageInstance(event.getInstance())));
    }

    @Override
    public void onStageInstanceDelete(@NotNull StageInstanceDeleteEvent event) {
        if (DebugLogging.isEventEnabled()) debugLogger.debug("Firing a StageEndedEvent.");
        eventManager.callEvent(new InternalStageEvents.Ended(new InternalStageChannel(event.getChannel()), event.getInstance().getTopic()));
    }

    @Override
    public void onStageInstanceUpdateTopic(@NotNull StageInstanceUpdateTopicEvent event) {
        if (DebugLogging.isEventEnabled()) debugLogger.debug("Firing a StageTopicChangedEvent.");
        eventManager.callEvent(new InternalStageEvents.TopicChanged(new InternalStageInstance(event.getInstance()),
                event.getOldValue(), event.getNewValue()));
    }

    @Override
    public void onButtonInteraction(@NotNull ButtonInteractionEvent event) {
        ButtonCallbackManager.runCallback(event);

        super.onButtonInteraction(event);
    }
}
