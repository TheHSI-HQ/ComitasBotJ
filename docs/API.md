<!-- @formatter:off -->
# ComitasBotJ Plugin Development (API Docs)

ComitasBotJ plugins are Java projects that extend the functionality of a running ComitasBotJ instance. A plugin can respond to events, register commands, interact with the bot API, and provide additional functionality.

> [!IMPORTANT]
> Plugins are compiled for Java 21 or newer, the ComitasBotJ server itself needs Java 25.

> [!NOTE]
> This documentation is a work in progress.

This guide walks you through creating your first ComitasBotJ plugin using IntelliJ IDEA, then covers the rest of the API in reference form: events, messages, components, embeds, attachments, reactions & emoji, buttons, modals, commands (static, dynamic, subcommands and console), guild management (channels, categories & roles), voice (playing & recording audio), stages, server settings, the message cache, the scheduler, persistent data and the plugin manager.

## Table of Contents

* [Prerequisites](#prerequisites)
* [Setting Up Your Development Environment](#setting-up-your-development-environment)
* [Events and Listeners](#events-and-listeners)
* [The Comitas Entry Point](#the-comitas-entry-point)
* [Messages](#messages)
* [Components & Text Styling](#components--text-styling)
* [Embeds](#embeds)
* [Attachments & Uploads](#attachments--uploads)
* [Reactions & Emoji](#reactions--emoji)
* [Buttons & Action Rows](#buttons--action-rows)
* [Modals](#modals)
* [Commands](#commands)
  * [Static (Annotated) Commands](#static-annotated-commands)
  * [Dynamic Commands](#dynamic-commands)
  * [Subcommands & Parent Commands](#subcommands--parent-commands)
* [Guild Management: Channels, Categories & Roles](#guild-management-channels-categories--roles)
* [Voice Channels & Announcements](#voice-channels--announcements)
* [Playing & Recording Audio](#playing--recording-audio)
* [Stages](#stages)
* [Server Settings](#server-settings)
* [Message Cache](#message-cache)
* [Console Commands](#console-commands)
* [Scheduler](#scheduler)
* [Persistent Data Storage](#persistent-data-storage)
* [Sandbox & Permissions](#sandbox--permissions)
* [Plugin Manager & Cross-Plugin Communication](#plugin-manager--cross-plugin-communication)
* [Upgrading to a New API Version](#upgrading-to-a-new-api-version)

## Prerequisites

Before you begin, make sure you have:

* IntelliJ IDEA installed.
* A ComitasBotJ instance available for testing.
* The ComitasBotJ Dev Plugin for IntelliJ IDEA installed.
* A compatible Java development environment.

## Setting Up Your Development Environment

This guide uses [IntelliJ IDEA](https://www.jetbrains.com/idea/download/)[^1] as the development environment.

You will also need the [ComitasBotJ Dev Plugin for IntelliJ IDEA](https://github.com/TheHSI-HQ/ComitasBotJ-IdeaPlugin/releases/latest/).

### Installing the Development Plugin

1. Download the [latest release of the ComitasBotJ Dev Plugin](https://github.com/TheHSI-HQ/ComitasBotJ-IdeaPlugin/releases/latest/) for IntelliJ IDEA.

2. Open IntelliJ IDEA and navigate to **Plugins**.

3. Open the **hamburger menu** in the top-right corner and select **Install Plugin from Disk...**.

4. Select the downloaded `ComitasBotJ-IdeaPlugin.jar` file.

### Creating a ComitasBotJ Plugin Project

1. Create a new project in IntelliJ IDEA.

2. Select **ComitasBotJ Plugin** as the project type.

3. Enter the following project details:

    * **Name**
    * **Group ID**
    * **Version**
    * **API Version**

   For the **API Version**, use the [latest available ComitasBotJ release](https://github.com/TheHSI-HQ/ComitasBotJ/releases/latest).

4. Once the project has been created, open the main plugin class.

The project should contain the plugin lifecycle methods:

* `onLoad()` — *optional*, called as soon as the plugin is loaded, before the bot is connected to Discord.
* `onEnable()` — called once the bot is connected to Discord. The whole API is available from here on, so this is where commands and listeners are registered.
* `onDisable()` — called when the plugin is disabled (only if it was enabled before).

Override `onLoad()` only for setup that has to happen before the bot connects, e.g. registering console commands or reading config files:

```java
@Override
public void onLoad() {
    // Discord isn't connected yet, Comitas.getBot() and command registration aren't available
}
```

### Hello World

To add a log message when your plugin is enabled:

1. Open the `onEnable()` function.

2. Add the following line:

   ```java
   getLogger().info("Hello World!");
   ```

3. Your `onEnable()` function should look similar to this:

   ```java
   @Override
   public void onEnable() {
       getLogger().info("Hello World!");
   }
   ```

4. Click the green **Run** button in the top-right corner of IntelliJ IDEA to compile the plugin.

5. Once the build has completed, locate the generated plugin file in:

   ```text
   <project-root-directory>/target
   ```

6. Copy the generated plugin file into the `plugins` directory of your ComitasBotJ instance.

7. Restart the Bot.

8. Once the Bot has started, you should see the following message in the log:

   ```text
   Hello World!
   ```

## Events and Listeners

Now that you know how the plugins work and how to install them, let's get the Bot to respond to all messages containing the word `Banana`

1. Create a new class named `Listeners`.

2. Implement the `Listener` interface:

   Add `implements Listener` after the class name.

   If `Listener` is marked as an error, press **Alt+Enter** and click on **Import Class**

   ```java
   class Listeners implements Listener {
   ```

3. Create a new function, let's name it `onMessageReceived`, annotate it with `@EventHandler` and give an argument of type `MessageReceivedEvent`

   ```java
   @EventHandler
   private void onMessageReceived(MessageReceivedEvent event) {
   }
   ```

4. Add a check, to prevent the Bot from responding to its own messages

   This prevents the bot from responding to its own messages. Without this check, the bot could potentially trigger its own listener repeatedly.
   ```java
   if (Comitas.getBot().isMeOrNull(event.getAuthor())) return;
   ```

5. Check if the message contains the word `Banana` and respond with `Who said banana?`

   `toLowerCase()` makes the check case-insensitive, so `banana`, `Banana`, and `BANANA` all match.
   ```java
   if (event.getRawContent().toLowerCase().contains("banana")) {
        event.reply(
                Component.text("Who said banana?")
        );
    }
   ```

6. Register the Listener, open the Main.java file and add this to the onEnable function
   ```java
   Comitas.getPluginManager().registerEvents(this, new Listeners());
   ```

   The final `Listeners` class should look something like this:
   ```java
   import cloud.thehsi.ComitasBotJ.API.Event.Listener;
   import cloud.thehsi.ComitasBotJ.API.Event.EventHandler;
   import cloud.thehsi.ComitasBotJ.API.Event.Events.MessageReceivedEvent;
   import cloud.thehsi.ComitasBotJ.API.Discord.Message.Components.Component;


   public class Listeners implements Listener {
       @EventHandler
       private void onMessageReceived(MessageReceivedEvent event) {
           if (Comitas.getBot().isMeOrNull(event.getAuthor())) {
                return;
           }

           if (event.getRawContent().toLowerCase().contains("banana")) {
               event.reply(
                       Component.text("Who said banana?")
               );
           }
       }
   }
   ```

   And a `Main.java` the looks something like:
   ```java
   import cloud.thehsi.ComitasBotJ.API.Bot.Comitas;
   import cloud.thehsi.ComitasBotJ.API.Plugin.Plugin;

   public class Main extends Plugin {
       @Override
       public void onEnable() {
           Comitas.getPluginManager().registerEvents(this, new Listeners());
       }

       @Override
       public void onDisable() {
           // Your code here
       }
   }
   ```

7. Recompile the plugin, move it into the `plugins` directory and restart the Bot.

8. Once the Bot has started, send a new message in any channel in the discord server with `banana` in it, you should see a response like this:

   ```text
   Who said banana?
   ```

### Available Events

A `Listener` class can hold as many `@EventHandler` methods as you want, each one listening for a single event type. Every event lives in `cloud.thehsi.ComitasBotJ.API.Event.Events`:

| Event | Fired when... |
|---|---|
| `BotUpdatePresenceEvent` | The bot's own presence (status/activity) is updated. |
| `MessageReceivedEvent` | Any message is sent in a channel the bot can see. |
| `MessageEditedEvent` | A message is edited. `getPreviousVersion()` has the content before the edit, if the [message cache](#message-cache) is enabled. |
| `MessageDeletedEvent` | A message is deleted. `getCachedMessage()` has its content, if the [message cache](#message-cache) is enabled. |
| `ReactionUpdatedEvent` | A reaction on a message is added, removed, or cleared. |
| `UserJoinGuildEvent` | A member joins a guild. |
| `UserLeaveGuildEvent` | A member leaves a guild. |
| `UserKickedEvent` | A member is kicked. |
| `UserBannedEvent` | A member is banned. |
| `UserUnbannedEvent` | A user is unbanned. |
| `UserRoleAddedEvent` | A role is added to a member. |
| `UserRoleRemovedEvent` | A role is removed from a member. |
| `UserChangeUserNameEvent` | A user changes their username. |
| `UserChangeGlobalDisplayNameEvent` | A user changes their global display name. |
| `UserChangeGuildDisplayNameEvent` | A member changes their guild-specific display name (nickname). |
| `StageStartedEvent` | A stage goes live (see [Stages](#stages)). |
| `StageEndedEvent` | A stage ends. |
| `StageTopicChangedEvent` | The topic of a live stage changes. |
| `SettingChangedEvent` | The server owner changes a setting with the `settings` console command (see [Server Settings](#server-settings)). |
| `PackageSentEvent<T>` | A plugin broadcasts a `Package` (see [Plugin Manager & Cross-Plugin Communication](#plugin-manager--cross-plugin-communication)). |

Every event implements the marker interface `Event`, which exposes `getOrigin()` — either `EventOrigin.EXTERNAL` (caused by Discord/Comitas) or `EventOrigin.UNDO` (caused by undoing another event, see below).

### Event Priority

`@EventHandler` accepts an optional `priority`, controlling the order in which listeners across all plugins are called for the same event:

```java
@EventHandler(priority = EventPriority.HIGH)
public void onMessage(MessageReceivedEvent event) {
    // ...
}
```

Priorities run in this order: `LOWEST` → `LOW` → `NORMAL` (default) → `HIGH` → `HIGHEST` → `MONITOR`. Use `LOWEST` if you want other plugins to be able to override your changes, and `MONITOR` for pure observation — handlers at `MONITOR` priority should not modify the event.

### Undoable Events

Some events (member bans, role changes, reaction updates, etc.) implement `UndoableEvent`, letting you veto the action that already happened by instructing Comitas to immediately reverse it:

```java
@EventHandler
public void onRoleAdded(UserRoleAddedEvent event) {
    if (event.getRole().getName().equals("Muted")) {
        event.setUndo(true); // or event.undo();
    }
}
```

* `willUndo()` — whether the event is currently marked to be undone.
* `setUndo(boolean)` — mark/unmark the event for undoing.
* `undo()` — mark the event for undoing (shorthand for `setUndo(true)`).

When an undo is executed, Comitas typically fires a corresponding follow-up event with `getOrigin() == EventOrigin.UNDO`, so make sure your handlers don't get stuck in a loop reacting to their own undos.

`MessageReceivedEvent` and `MessageEditedEvent` offer the same pattern for deletion instead of undoing: `markedForDeletion()`, `setDelete(boolean)` and `deleteMessage()`.

```java
@EventHandler
public void onMessage(MessageReceivedEvent event) {
    if (event.getRawContent().contains("secret-link.invalid")) {
        event.deleteMessage();
    }
}
```

## The Comitas Entry Point

`cloud.thehsi.ComitasBotJ.API.Bot.Comitas` is the static entry point into everything the API offers. All of its accessors are static and usable from anywhere in your plugin once the bot has started (i.e. from `onEnable()` on, not in `onLoad()`):

```java
Comitas.getBot();                     // The running Bot
Comitas.getPluginManager();           // PluginManager — events, metadata, packages, persistent storage
Comitas.getCommandRegistry();         // CommandRegistry — register slash commands
Comitas.getConsoleCommandRegistry();  // ConsoleCommandRegistry — register console commands
Comitas.getScheduler();               // Scheduler — async & repeating tasks
Comitas.getSettings();                // ServerSettings — the server owner's settings, read only
Comitas.getMessageCache();            // MessageCache — old versions of edited and deleted messages (opt-in)
Comitas.getServerVersion();           // The running Comitas server version
Comitas.shutdown();                   // Shuts down the bot
```

`Bot` (via `Comitas.getBot()`) extends `User` and adds bot-specific helpers such as `isMe(User)` / `isMeOrNull(User)` — always use these instead of comparing IDs manually when guarding against your own messages in a listener.

## Messages

### Sending

Any `MessageChannel` (e.g. a `TextChannel`, `ThreadChannel`, or a DM channel) can send messages:

```java
MyMessage sent = channel.sendMessage(Component.text("Hello there!"));
```

For anything beyond plain text/embeds use `MessageData`, the shared builder behind every message-sending and message-editing method in the API:

```java
MessageData data = new MessageData(Component.text("Here's your file:"))
        .addAttachment(AttachmentUpload.from(Path.of("report.pdf")))
        .addEmbed(myEmbed)
        .addActionRowComponent(myButton);

channel.sendMessage(data);
```

`MessageData` has convenience constructors for the common cases: `new MessageData(Component)`, `new MessageData(Embed...)`, `new MessageData(AttachmentUpload...)`, or combinations thereof.

### Replying

Inside events like `MessageReceivedEvent`/`MessageEditedEvent`, or on any `Message`, you can reply directly in the same channel without looking the channel up yourself:

```java
@EventHandler
public void onMessage(MessageReceivedEvent event) {
    event.reply(Component.text("Got it!"));
    // or with full MessageData:
    event.reply(new MessageData(Component.text("Got it, with an embed!"), myEmbed));
}
```

Command executions and button presses use `RepliableInteraction` instead, which additionally supports ephemeral replies (visible only to the invoking user) and throws `InteractionAlreadyUsedException` if you try to reply to the same interaction twice:

```java
commandRanContext.reply(Component.text("Visible to everyone"));
commandRanContext.replyEphemeral(Component.text("Only you can see this"));
```

### Editing & Deleting

Messages the bot itself sent are returned as `MyMessage`, a `Message` subtype that can be mutated after the fact:

```java
MyMessage sent = channel.sendMessage(Component.text("Loading..."));

// later...
sent.setContent(Component.text("Done!"));
// or replace embeds/attachments/components entirely:
sent.setMessageData(new MessageData(Component.text("Done!"), resultEmbed));
```

Any `Message` — yours or someone else's — can be deleted and queried:

```java
message.delete();
message.isDeleted();
```

To intercept edits made by users before you act on them, listen for `MessageEditedEvent`, which exposes both the new `getRawContent()`/`getContent()` and the full `getMessage()`, plus the same `markedForDeletion()`/`deleteMessage()` moderation hooks as `MessageReceivedEvent`.

### Forwarding, Replies & History

```java
message.isReply();            // Is this message a reply?
message.getRepliedMessage();  // The message it replies to, if any
message.isForwarded();        // Is this message a forward?
message.forward(otherChannel); // Forward this message into another channel

MessageHistory history = channel.getMessageHistory();
List<Message> lastTen = history.retrieve(10);

Message byId = channel.getMessageById(123456789L);
```

## Components & Text Styling

Discord messages are built as a `Component` tree instead of raw markdown strings. `Component.text(...)` auto-escapes markdown special characters (`*_~|` etc.) so user-provided content can't break your formatting; use `Component.raw(...)` when you want markdown to pass through untouched (e.g. content you've built yourself).

```java
Component message = Component.text("Welcome, ")
        .append(member.mention())
        .append(Component.text("!", Style.BOLD))
        .append(Component.newLine())
        .append(Component.text("Rules:", Style.SMALL_HEADER))
        .append(Component.text("Be nice.", Style.BULLET_POINTS))
        .append(Component.link("https://example.com", "Read more"))
        .append(Component.timestamp(Instant.now(), TimeStampFormat.RELATIVE));
```

Useful factory methods on `Component`:

* `Component.text(String, Style...)` — escaped text, optionally styled.
* `Component.raw(String)` — unescaped text.
* `Component.link(String url)` / `Component.link(String url, String label)` — a hyperlink.
* `Component.timestamp(Instant, TimeStampFormat)` — a Discord-rendered, localized timestamp.
* `Component.newLine()` — a line break.
* `Component.of(Object)` — calls `toString()` and wraps it as a raw component.
* `Component.empty()` — an empty component (default content of `MessageData`).

`Style` flags can be combined with `.add(Style)`/`.remove(Style)` or passed as varargs to `Component.text(...)`: `BOLD`, `ITALIC`, `UNDERLINE`, `STRIKETHROUGH`, `BIG_HEADER`, `SMALL_HEADER`, `SMALLER_HEADER`, `SUBTEXT`, `QUOTE`, `BULLET_POINTS`, `CODE`, `CODE_BLOCK`, `SPOILER`.

## Embeds

Embeds are built with `EmbedBuilder` and attached via `MessageData`:

```java
Embed embed = new EmbedBuilder()
        .setTitle(new EmbedTitle("Server Stats", "https://example.com"))
        .setDescription(Component.text("A quick overview of this server."))
        .setAuthor(new EmbedAuthor(bot.getDisplayName(), "https://example.com", "https://example.com/logo.png"))
        .setColor(new Color(151, 45, 231))
        .addField(new EmbedField(Component.text("Members"), Component.of(guild.getMemberCount())))
        .addField(new EmbedField(Component.text("Created by"), Component.link("https://github.com/TheHSI-HQ/"), false))
        .setFooter(new EmbedFooter("Powered by ComitasBotJ"))
        .setThumbnail("https://example.com/thumb.png")
        .setImage("https://example.com/banner.png")
        .setTimestamp(Instant.now())
        .build();

channel.sendMessage(new MessageData(Component.empty(), embed));
// or, shorter:
channel.sendMessage(embed.asMessageData());
```

Setter overloads accept either a plain `String` (`setTitle("...")`, `setAuthor("...")`, `setFooter("...")`) or the richer `EmbedTitle`/`EmbedAuthor`/`EmbedFooter` objects when you also need a URL/image. `EmbedField`'s third constructor argument controls whether the field renders inline (defaults to `true`).

## Attachments & Uploads

To send a new file, build an `AttachmentUpload` from a local file path or raw bytes, then add it to `MessageData`:

```java
AttachmentUpload fromDisk = AttachmentUpload.from(Path.of("logs/latest.log"));
AttachmentUpload fromMemory = AttachmentUpload.from("hello.txt", "Hello, world!".getBytes());

fromDisk.setSpoiler(true).setDescription("Latest server log");

channel.sendMessage(new MessageData(Component.text("Here's the log:"))
        .addAttachment(fromDisk)
        .addAttachment(fromMemory));
```

### Voice Messages

The easiest way to send a voice message is `AttachmentUpload.makeVoiceMessage(...)`, which takes an Ogg Opus file (as a `Path` or its bytes), reads its duration and generates a waveform for it:

```java
channel.sendMessage(AttachmentUpload.makeVoiceMessage(Path.of("greeting.ogg")).asMessageData());
channel.sendMessage(AttachmentUpload.makeVoiceMessage(oggBytes).asMessageData()); // named voice-message.ogg
```

The generated waveform is approximated from the bitrate of the audio rather than decoded, which is close enough for Discord to draw speech and silence. A file that isn't Ogg Opus throws an `IllegalArgumentException`; convert other formats first, e.g. `ffmpeg -i input.mp3 -c:a libopus output.ogg`.

For full control, any `AttachmentUpload` can be turned into a voice message with `asVoiceMessage(...)`. Discord expects the audio to be Ogg Opus (`audio/ogg`). The waveform is a low-resolution amplitude sampling (1-256 bytes, each 0-255) that Discord draws as the bars of the voice message; use the `Duration`-only overload if you don't have one and a flat waveform is used instead:

```java
AttachmentUpload voice = AttachmentUpload.from(Path.of("greeting.ogg"))
        .asVoiceMessage("audio/ogg", waveform, Duration.ofMillis(4200));

// or, without a waveform:
AttachmentUpload.from(Path.of("greeting.ogg")).asVoiceMessage(Duration.ofMillis(4200));

channel.sendMessage(voice.asMessageData());
```

A voice message has to be sent on its own: the `MessageData` may not contain any content, embeds, action row components or other attachments, and voice messages cannot be added to an existing message by editing it. Violating either throws an `IllegalArgumentException`.

Received voice messages can be detected with `Message#isVoiceMessage()`. The audio is the message's only attachment, which exposes the voice message data:

```java
if (message.isVoiceMessage()) {
    MessageAttachment voice = message.getAttachments().getFirst();
    Duration duration = voice.getDuration(); // null on non voice message attachments
    byte[] waveform = voice.getWaveform();   // null on non voice message attachments
    String contentType = voice.getContentType(); // e.g. "audio/ogg"
    voice.getContent().thenAccept(bytes -> { /* the Ogg Opus audio */ });
}
```

Attachments already on a message (yours or someone else's) are exposed as `MessageAttachment`s via `message.getAttachments()`. Both `Attachment` and `MessageAttachment` let you read the file back:

```java
for (MessageAttachment attachment : message.getAttachments()) {
    String fileName = attachment.getFileName();
    attachment.getContent().thenAccept(bytes -> {
        // process the downloaded file, off the calling thread's critical path
    });
}
```

`getHash()` and `getContent()` return `CompletableFuture`s since fetching attachment bytes requires a network round-trip. Any `Attachment`/`AttachmentUpload` can also be converted straight into a sendable `MessageData` via `asMessageData()` — handy for quickly re-sending/forwarding a file.

## Reactions & Emoji

### Emoji

```java
Emoji thumbsUp = Emojis.THUMBSUP();           // One of hundreds of built-in Unicode presets
Emoji custom = Emoji.fromId(123456789L);      // A custom guild emoji by id

Component.text("Nice! ").append(thumbsUp);    // Emoji can be appended into any Component
```

`Emojis` (in `cloud.thehsi.ComitasBotJ.API.Discord.Emoji.Emojis`) ships a static method per standard Unicode emoji (`WAVE()`, `THUMBSUP()`, `HUNDRED()`, `TRIANGULAR_FLAG_ON_POST()`, ...) so you rarely need to fall back to `Emoji.fromUnicode(String)`/hardcoded Unicode escapes yourself — reach for `Emoji.fromUnicode(...)`/`Emoji.fromId(...)` only when there's no matching `Emojis` preset (e.g. a custom guild emoji).

### Reacting

```java
message.react(Emojis.THUMBSUP());
message.unreact(Emojis.THUMBSUP());

for (Reaction reaction : message.getReactions()) {
    reaction.getEmoji();
    reaction.getCount();
    reaction.haveIReacted();
    reaction.getReactors();         // Everyone who reacted, as Users
    reaction.getReactorMemberss();  // Same, as Members (null in DMs)
}
```

A `Reaction` can also act on itself: `react()`/`unreact()` toggle the bot's own reaction, `clear()` removes the reaction entirely, and `removeReaction(Member)` strips a specific member's reaction (useful for moderation).

### Listening for Reaction Changes

```java
@EventHandler
public void onReaction(ReactionUpdatedEvent event) {
    Reaction reaction = event.reaction();
    ReactionAction action = event.reactionAction();

    Emoji flag = Emojis.TRIANGULAR_FLAG_ON_POST();
    if (action.isIncrease() && reaction.getEmoji().getName().equals(flag.getName())) {
        event.message().getChannel().sendMessage(
                Component.text("Message flagged by ").append(event.member().mention())
        );
    }

    if (action.isRemoved()) {
        // the reaction group disappeared entirely (count hit zero)
    }
}
```

`ReactionUpdatedEvent` is also an `UndoableEvent` — call `event.setUndo(true)` to automatically remove the reaction that just caused the event (e.g. to enforce a single-reaction-per-poll rule).

## Buttons & Action Rows

Buttons are created via static factories on `Button` and attached to a message through `MessageData#addActionRowComponent`:

```java
Button confirm = Button.success("confirm", "Confirm", ctx -> {
    ctx.reply(Component.text("Confirmed by ").append(ctx.getUser().mention()), true);
    ctx.getMessage().setContent(Component.text("✅ Confirmed"));
});

Button cancel = Button.danger("cancel", "Cancel", ctx -> ctx.replyEphemeral(Component.text("Cancelled.")));
Button docs = Button.link("https://example.com/docs", "Docs");

channel.sendMessage(new MessageData(Component.text("Proceed?"))
        .addActionRowComponent(confirm)
        .addActionRowComponent(cancel)
        .addActionRowComponent(docs));
```

Available styles: `primary`, `secondary`, `success`, `danger` (each take either a `String` label or an `Emoji`, plus a callback), and `link` (no callback — it just opens a URL). Button ids must be ≤ `Button.ID_MAX_LENGTH` (100) characters and labels ≤ `Button.LABEL_MAX_LENGTH` (80).

The callback receives a `ButtonPressedContext`, a `RepliableInteraction` that additionally exposes `getButtonId()` and `getMessage()` (the `MyMessage` the button is attached to, so you can edit it in place as shown above).

## Modals

A modal is a popup form with up to five text fields. Commands and button presses can answer with one, both contexts are a
`ModalCapableInteraction`:

```java
@Command(name = "feedback", description = "Send feedback")
public void feedback(@NotNull CommandRanContext ctx) {
    ctx.replyModal(Modal.create("feedback", "Send feedback", submitted -> {
                String name = submitted.getValue("name");
                String text = submitted.getValue("text"); // null, the field is optional and was left empty
                submitted.replyEphemeral(Component.text("Thanks for your feedback, " + name + "!"));
            })
            .addTextInput(TextInput.shortText("name", "Your name").setMaxLength(32))
            .addTextInput(TextInput.paragraph("text", "Feedback")
                    .setDescription("What should we improve?")
                    .setPlaceholder("Be as detailed as you like")
                    .setRequired(false)));
}
```

* `replyModal` has to be the **first** reply, it isn't possible after `acknowledge()` or another reply
  (an `InteractionAlreadyUsedException` is thrown), and Discord only accepts it within 3 seconds of the interaction.
* The callback runs once the user submits the modal, as your plugin. Users can close a modal without submitting it,
  nothing runs then. Each shown modal gets its own callback, so showing the same `Modal` twice is fine.
* `ModalSubmittedContext` is a `RepliableInteraction`: reply, reply ephemerally or `acknowledge()` it.
  `getValues()` maps every filled field's id to its text, `getMember()` is the submitting member (null outside of guilds) and
  `getMessage()` the message whose button opened the modal (null for commands).
* `TextInput`s are required by default. `setMinLength` / `setMaxLength` (up to 4000), `setValue` (pre-filled text),
  `setPlaceholder` and `setDescription` (shown below the label) are optional. Titles and labels are limited to 45 characters,
  ids to 64.

Buttons open modals the same way:

```java
Button.primary("report", "Report", pressed -> pressed.replyModal(
        Modal.create("report", "Report a problem", submitted -> submitted.acknowledge())
                .addTextInput(TextInput.paragraph("problem", "What happened?"))));
```

## Commands

ComitasBotJ supports three ways to register commands: **static** slash commands (compile-time, type-safe, preferred), **dynamic** slash commands (built at runtime), and **console** commands (typed into the bot's console, not Discord).

### Static (Annotated) Commands

Implement `CommandSupplier` and annotate a method with `@Command`; each `@CommandOption`-annotated parameter becomes a command argument, type-mapped automatically from the Java parameter type:

```java
public class ExampleCommand implements CommandSupplier {
    @Command(
            name = "example",
            description = "An example command",
            commandContextType = { CommandContextType.GUILD, CommandContextType.BOT_DM },
            requiredPermissions = { Permission.ADMINISTRATOR }
    )
    public void exampleCommand(
            @NotNull CommandRanContext ctx,
            @CommandOption(name = "target", description = "The target user") @NotNull User target,
            @CommandOption(name = "message", description = "An optional message", required = false) @Nullable String message
    ) {
        ctx.replyEphemeral(Component.text("Ok, telling ").append(Component.text(target.getDisplayName())));

        ctx.getChannel().sendMessage(
                message != null
                        ? target.mention().append(Component.text(", you've got a message: ")).append(Component.text(message, Style.CODE))
                        : Component.text("Hi ").append(target.mention())
        );
    }
}
```

Register it once in `onEnable()` (commands need the bot connection to be registered with Discord, which is guaranteed there):

```java
@Override
public void onEnable() {
    Comitas.getCommandRegistry().register(new ExampleCommand());
}
```

Commands that are no longer registered by any plugin are removed from Discord automatically once all plugins are enabled.

Notes on `@Command`:

* `commandType` controls installability — `GUILD_INSTALL` (default), `USER_INSTALL`, or both.
* `commandContextType` controls where it can be run — `GUILD` (default), `BOT_DM`, `PRIVATE_CHANNEL`.
* `requiredPermissions` restricts who can see/run the command; leave it empty to allow everyone.
* Optional arguments (`required = false` on `@CommandOption`) must use a `@Nullable`/boxed parameter type and will be `null` if omitted.

### Dynamic Commands

Use `DynamicCommandBuilder` when the set of commands (or their arguments) isn't known until runtime — e.g. generated from a config file:

```java
DynamicCommandBuilder sayCommand = new DynamicCommandBuilder(
        "say", "Make the bot say something",
        (ctx, args) -> {
            CommandArgument<String> text = args.get("text", CommandArgumentType.STRING);
            ctx.getChannel().sendMessage(Component.raw(String.valueOf(text.getValue())));
            ctx.acknowledge();
        }
).addArgument("text", "What to say", CommandArgumentType.STRING)
 .setRequiredPermissions(Permission.MANAGE_MESSAGES);

Comitas.getCommandRegistry().register(sayCommand);
```

`CommandArgumentType` ships typed constants: `STRING`, `NUMBER` (`Long`), `DOUBLE`, `BOOLEAN`, `USER`, `CHANNEL`, `ROLE`, `ATTACHMENT`. Use `CommandArgumentProvider#has(identifier)` to check presence before reading an optional argument.

### Subcommands & Parent Commands

Discord groups related commands as subcommands: `/mod ban`, or one level deeper in a group, `/mod roles add`. Declare the
top level (parent) command with `@CommandParent` on a `CommandSupplier`, then turn any `@Command` method into a subcommand
by setting `parent` (and optionally `group`). Everything else works like a normal command, including `@CommandOption` arguments:

```java
@CommandParent(
        name = "mod",
        description = "Moderation commands",
        requiredPermissions = { Permission.BAN_MEMBERS },
        groups = @CommandGroup(name = "roles", description = "Manage roles")
)
public class ModCommands implements CommandSupplier {
    @Command(parent = "mod", name = "ban", description = "Ban a user")                        // /mod ban
    public void ban(
            @NotNull CommandRanContext ctx,
            @CommandOption(name = "target", description = "Who") @NotNull User target
    ) { /* ... */ }

    @Command(parent = "mod", group = "roles", name = "add", description = "Add a role")       // /mod roles add
    public void addRole(@NotNull CommandRanContext ctx) { /* ... */ }
}

Comitas.getCommandRegistry().register(new ModCommands());
```

Things to know:

* A parent can't be run itself, only its subcommands. `commandType`, `commandContextType`, `requiredPermissions` and `nsfw` only exist
  on the parent in Discord, so they're set on `@CommandParent`; setting them on a subcommand has no effect (a warning is logged).
* The parent has to be declared before its subcommands are registered. It may live in a different supplier, as long as that one is
  registered first, otherwise an `IllegalStateException` explains what's missing. Declaring a parent more than once is fine,
  the first declaration wins and additional groups are merged in. Repeat `@CommandParent` to declare several parents on one class.
* All subcommands of a supplier are sent to Discord together, so the parent shows up with all of them at once.
* Parent and subcommand names share the namespace of regular commands, a parent can't have the name of a regular command.
* Discord allows 25 subcommands per command, 25 groups, and 25 subcommands per group. Names are lowercase.
* `CommandRanContext#getCommandName()` returns the parent (`mod`), use `getSubcommandName()` (`add`) and `getSubcommandGroup()`
  (`roles`, or `null`) to find out what was run, e.g. when several subcommands share one method.
* If a plugin is unloaded, its subcommands are removed from Discord, and the parent as well once nothing is left in it.

Dynamic commands do the same with `CommandParentBuilder` and `DynamicCommandBuilder#setParent` / `#setGroup`:

```java
CommandRegistry registry = Comitas.getCommandRegistry();

registry.register(
        new CommandParentBuilder("tools", "Utility commands")
                .addGroup("text", "Text tools")
                .setRequiredPermissions(Permission.MANAGE_MESSAGES)
);

registry.register(
        new DynamicCommandBuilder("shout", "Repeat in capitals", (ctx, args) -> {
            CommandArgument<String> text = args.get("text", CommandArgumentType.STRING);
            ctx.reply(Component.raw(String.valueOf(text.getValue()).toUpperCase()));   // /tools text shout
        })
        .addArgument("text", "What to shout", CommandArgumentType.STRING)
        .setParent("tools")
        .setGroup("text")
);
```

Every dynamic subcommand is sent to Discord when it is registered, register the parent first.

#### Reference: Parent Commands

`@CommandParent` (on a `CommandSupplier` class, repeatable) declares a parent command:

| Attribute             | Default                         | Description                                                                                          |
|-----------------------|---------------------------------|------------------------------------------------------------------------------------------------------|
| `name`                | (required)                      | The top level command, `/name`. Lowercase, not used by any other command                             |
| `description`         | (required)                      | Shown in Discord's command list                                                                      |
| `groups`              | `{}`                            | `@CommandGroup(name, description)`s, the groups of `/name group subcommand`                          |
| `commandType`         | `{ CommandType.GUILD_INSTALL }` | Where the command can be installed, applies to all subcommands                                       |
| `commandContextType`  | `{ CommandContextType.GUILD }`  | Where the command can be run (`GUILD`, `BOT_DM`, `PRIVATE_CHANNEL`), applies to all subcommands      |
| `requiredPermissions` | `{}`                            | Who can see and run the command, empty for everyone, applies to all subcommands                      |
| `nsfw`                | `false`                         | Only usable in age restricted channels, applies to all subcommands                                   |

`@CommandGroup` has a `name` (lowercase, unique among the parent's groups and direct subcommands) and a `description`.

A `@Command` becomes a subcommand through two attributes:

| Attribute | Default | Description                                                                                       |
|-----------|---------|---------------------------------------------------------------------------------------------------|
| `parent`  | `""`    | The `name` of a declared parent, empty for a regular top level command                            |
| `group`   | `""`    | The `name` of a group of that parent, empty for a direct subcommand (`/parent subcommand`)         |

`CommandParentBuilder` is the dynamic counterpart, register it with `CommandRegistry#register(CommandParentBuilder)`:

| Method                                      | Description                                                    |
|---------------------------------------------|----------------------------------------------------------------|
| `new CommandParentBuilder(name, description)` | Declares the parent `/name`                                  |
| `addGroup(name, description)`               | Adds a subcommand group                                        |
| `setRequiredPermissions(Permission...)`     | Who can see and run the command, applies to all subcommands    |
| `setCommandTypes(CommandType...)`           | Where the command can be installed                             |
| `setCommandContextTypes(CommandContextType...)` | Where the command can be run                               |
| `setNsfw(boolean)`                          | Only usable in age restricted channels                         |

`DynamicCommandBuilder#setParent(name)` and `#setGroup(name)` turn a dynamic command into a subcommand of it.

### Permissions

Both command flavors (and `@CommandParent`) take `Permission[]` to gate access — e.g. `Permission.ADMINISTRATOR`, `Permission.MANAGE_MESSAGES`, `Permission.BAN_MEMBERS`, `Permission.KICK_MEMBERS`. Leave the array empty to allow anyone to use the command.

## Voice Channels & Announcements

Voice and stage channels resolve to `VoiceChannel`, which is also a `MessageChannel` for its text chat.
`getMembers()` lists everyone currently connected, `isStage()` tells both kinds apart.

```java
VoiceChannel channel = member.getVoiceChannel(); // null if the member isn't connected
if (channel != null) {
    for (Member connected : channel.getMembers())
        connected.setGuildMuted(true);
}

member.moveTo(otherChannel);   // within the same guild
member.disconnectFromVoice();
member.setGuildDeafened(false);
```

These actions throw `MemberNotInVoiceException` if the member isn't connected, and `MissingBotPermissionException`
if the bot lacks `MOVE_MEMBERS` (and `CONNECT` to the target), `MUTE_MEMBERS` or `DEAFEN_MEMBERS`.
`isGuildMuted()` / `isGuildDeafened()` only report server mutes, not the ones members set themselves.

Announcement channels can be followed, their crossposted messages then also appear in the target channel:

```java
newsChannel.follow(textChannel); // needs MANAGE_WEBHOOKS in the target channel
```

Stage channels are `StageChannel`s (a `VoiceChannel` with speakers and an audience), see [Stages](#stages).

## Guild Management: Channels, Categories & Roles

### Creating Channels & Categories

`Guild` creates every kind of channel, optionally inside a category (the channel then inherits the category's permission
overrides). All of them need `MANAGE_CHANNEL`:

```java
Guild guild = ctx.getGuild();
Category category = guild.createCategory("Events");

TextChannel announcements = guild.createTextChannel("announcements", category);
VoiceChannel lounge = guild.createVoiceChannel("Lounge", category);
ForumChannel ideas = guild.createForumChannel("ideas", null);       // null: not in a category
StageChannel stage = guild.createStageChannel("Town Hall", category); // community guilds only
NewsChannel news = guild.createNewsChannel("news", null);             // community guilds only

category.createTextChannel("schedule");  // shortcut for guild.createTextChannel("schedule", category)
category.getChannels();                  // the channels in the category, by position
guild.getCategories();                   // every category
```

Categories are `Category` channels, `ChannelType.CATEGORY` and `Guild#getChannelById` resolve to them as well.

### Editing Channels

Every guild channel except threads is an `IManageableChannel`: it can be renamed (`setName`), moved in the channel list
(`getPosition` / `setPosition`), deleted (`delete`, deleting a category keeps its channels) and has permission overrides.
Text, announcement, voice, stage and forum channels are also `ICategorizableChannel`s:

```java
channel.setName("old-announcements");
channel.setCategory(archive);            // null moves it out of its category
channel.syncPermissionsWithCategory();   // copies the category's overrides
channel.isSyncedWithCategory();
```

Text, announcement and forum channels have a topic (`ITopicChannel`, for forums it's the post guidelines) and can be marked
NSFW:

```java
textChannel.setTopic("Read the rules first");
textChannel.setNSFW(false);
textChannel.setSlowmode(10);  // seconds between two messages, 0 disables it
voiceChannel.setBitrate(64_000);
voiceChannel.setUserLimit(5);
```

### Permission Overrides

Overrides allow or deny permissions for a role or a member in one channel. Permissions in neither list are inherited
from the guild. Setting an override replaces the previous one, changing overrides needs `MANAGE_ROLES` in the channel,
and the bot can only allow or deny permissions it has itself:

```java
// A private channel: hidden from @everyone, visible to the moderators
Role everyone = guild.getPublicRole();
channel.setPermissionOverride(everyone, List.of(), List.of(Permission.VIEW_CHANNEL));
channel.setPermissionOverride(moderators, List.of(Permission.VIEW_CHANNEL, Permission.SEND_MESSAGES), List.of());

PermissionOverride override = channel.getPermissionOverride(member); // null if there is none
channel.removePermissionOverride(member);
```

### Roles

```java
Role role = guild.createRole("Event Team");                         // no permissions, no color
Role helper = guild.createRole("Helper", Color.ORANGE, List.of(Permission.MANAGE_MESSAGES));

role.setName("Event Staff");
role.setColor(new Color(0x5865F2));  // null removes the color
role.setPermissions(List.of(Permission.MOVE_MEMBERS, Permission.MUTE_MEMBERS));
role.setHoisted(true);               // shown separately in the member list
role.setMentionable(true);
role.setPosition(3);                 // 0 is directly above @everyone
role.delete();

member.addRole(role);                // see Member
```

All of them need `MANAGE_ROLES`. Discord only lets the bot edit, move and assign roles **below its own highest role**,
otherwise a `RoleHierarchyException` is thrown. Managed roles (`isManaged()`, e.g. bot or booster roles) and `@everyone`
(`isPublicRole()`) can't be edited like other roles.

## Playing & Recording Audio

> [!NOTE]
> Discord end-to-end encrypts all voice connections (DAVE). ComitasBotJ ships the native encryption library for Linux
> (x86-64, aarch64), Windows (x86-64) and macOS. On other platforms `join()` throws a `VoiceConnectionException`.

### Joining

```java
VoiceChannel channel = member.getVoiceChannel();
VoiceConnection connection = channel.join();  // needs CONNECT (and MOVE_MEMBERS if the channel is full)
```

`join()` returns immediately, the connection is established in the background. You can play audio right away, it starts
once the bot is connected. A guild has **one** voice connection, shared by all plugins: joining another channel of the same
guild moves the bot. `guild.getVoiceConnection()` returns the current one (or null), `connection.disconnect()` leaves.

To wait for the connection, use `awaitConnection(timeout)`, but not in event handlers, commands, buttons or modals:
they run on the thread which receives the connection from Discord, so it throws an `IllegalStateException` there. Use a
scheduler task instead:

```java
Comitas.getScheduler().runTaskAsynchronously(plugin, () -> {
    try {
        if (connection.awaitConnection(Duration.ofSeconds(10)))
            plugin.getLogger().info("Connected to {}", connection.getChannel().getName());
    } catch (InterruptedException e) {
        Thread.currentThread().interrupt();
    }
});
```

### Playing Audio

```java
AudioSource source = AudioSource.fromFile(getDataFolder().resolve("jingle.wav"));
Playback playback = connection.play(source);  // needs SPEAK, replaces what is playing

playback.setPaused(true);
playback.getPosition();                        // how much was played
playback.onFinish(() -> connection.disconnect());
playback.stop();
```

Supported formats, detected from the content:

| Format              | Notes                                                                                                             |
|---------------------|-------------------------------------------------------------------------------------------------------------------|
| WAV, AIFF, AU (PCM) | Any sample rate, mono or stereo, converted to 48 kHz stereo                                                       |
| Ogg Opus            | Sent without re-encoding, needs 20 ms frames (the default of `opusenc` and `ffmpeg -c:a libopus`)                  |

Convert other formats (MP3, AAC, FLAC, ...) first, e.g. `ffmpeg -i song.mp3 -c:a libopus song.ogg`. Unsupported data throws an
`UnsupportedAudioFormatException`. `AudioSource.fromBytes(name, data)` loads audio from memory (e.g. a downloaded file),
`getDuration()` tells how long it plays. The whole file is kept in memory while it plays.

In a stage channel the bot has to become a speaker first, see [Stages](#stages).

### Recording

Recording requires the `voice_recording` permission (see [Sandbox & Permissions](#sandbox--permissions)). **Only record people
who agreed to it**, and tell them before you do.

```java
// Everyone in the channel, mixed into one track
Recording all = connection.recordChannel(Duration.ofMinutes(5));
// A single user
Recording one = connection.recordUser(member, Duration.ofMinutes(5));

one.onFinish(() -> channel.sendMessage(new MessageData(
        Component.text("Here's the recording:"),
        AttachmentUpload.from("recording.wav", one.toWav()))));
// ... later
one.stop();
```

* A recording stops at its maximum duration (at most `VoiceConnection.MAX_RECORDING_DURATION`, 15 minutes), on `stop()`,
  or when the connection closes. Several recordings can run at the same time.
* Recordings are kept in memory as 48 kHz, 16 bit stereo PCM (about 11 MB per minute). `toWav()` returns a WAV file,
  `toPcm()` the raw big endian samples. Both work while recording.
* Discord only sends a user's audio while they speak. The pauses are recorded as silence, so user recordings keep the
  timing of the conversation.
* `AudioSource.fromBytes("recording.wav", recording.toWav())` plays a recording back.
* The bot can't record (or play) video, Discord doesn't allow bots to send or receive video or screen shares.

When your plugin is unloaded, its playback and recordings are stopped, and connections it opened are closed.

## Stages

Stage channels resolve to `StageChannel`. A stage is live while it has a `StageInstance`:

```java
StageChannel stage = (StageChannel) guild.getChannelById(id);

StageInstance live = stage.startStage("Weekly Q&A");   // needs MANAGE_CHANNEL, MUTE_MEMBERS and MOVE_MEMBERS
live.setTopic("Weekly Q&A: Plugin development");
live.end();

stage.getStageInstance();      // null while the stage isn't live
stage.getSpeakers();
stage.getAudience();
stage.getRequestsToSpeak();    // raised hands, earliest first
stage.approveSpeaker(member);  // approves a raised hand, or invites the member to speak (MUTE_MEMBERS)
stage.moveToAudience(member);  // or declines a raised hand
```

To play audio on a stage, the bot joins it and becomes a speaker:

```java
VoiceConnection connection = stage.join();
stage.requestToSpeak();        // with MUTE_MEMBERS the bot speaks right away, otherwise it raises its hand
connection.play(source);
stage.cancelRequestToSpeak();  // back to the audience
```

`StageStartedEvent`, `StageEndedEvent` and `StageTopicChangedEvent` tell you about stages started, ended or changed by anyone.

## Server Settings

The server owner changes `server.properties` while the bot is running with the `settings` console command. Plugins can read
every setting, but not change them:

```java
ServerSettings settings = Comitas.getSettings();
String activity = settings.getString(ServerSettings.BOT_ACTIVITY_NAME);
boolean cacheEnabled = settings.getBoolean(ServerSettings.MESSAGE_CACHE, false);
double retention = settings.getNumber(ServerSettings.MESSAGE_CACHE_RETENTION_DAYS, 7);
Map<String, String> all = settings.getAll();
```

`ServerSettings` has constants for the keys plugins most likely need. React to changes with `SettingChangedEvent`:

```java
@EventHandler
public void onSettingChanged(@NotNull SettingChangedEvent event) {
    if (event.getKey().equals(ServerSettings.BOT_ACTIVITY_NAME))
        getLogger().info("Activity changed from {} to {}", event.getOldValue(), event.getNewValue());
}
```

Setting the bot's activity or status with `Bot#setActivity` / `Bot#setOnlineStatus` overrides the configured presence until
the owner changes the setting again.

## Message Cache

Discord doesn't tell bots what an edited or deleted message said before. If the server owner enables the message cache
(`message-cache=true`, it's off by default), ComitasBotJ stores every message it sees, and every version of it, in a local
database for `message-cache-retention-days` (default 7):

```java
@EventHandler
public void onEdit(@NotNull MessageEditedEvent event) {
    CachedMessage before = event.getPreviousVersion();  // null if the cache is off or didn't see the message
    if (before != null)
        getLogger().info("{} changed '{}' to '{}'", event.getAuthor(), before.getRawContent(), event.getRawContent());
}

@EventHandler
public void onDelete(@NotNull MessageDeletedEvent event) {
    CachedMessage deleted = event.getCachedMessage();
    if (deleted != null)
        getLogger().info("Deleted: {}", deleted.getRawContent());
}
```

`Comitas.getMessageCache()` looks messages up directly: `getMessage(id)` returns the latest version, `getVersions(id)` all of
them (the original first), `isEnabled()` tells if the cache is on. A `CachedMessage` has the content (`getRawContent()`,
`getContent()`), the ids of the channel, guild (0 for direct messages) and author (`getAuthor()` resolves them),
`getCreatedAt()`, `getEditedAt()` (null for the original) and `getDeletedAt()`. Messages sent before the cache was enabled
aren't known, their first edit starts the history. Plugins can't rely on the cache being enabled, treat a `null` as "unknown".

## Console Commands

Console commands run only from the server operator's console/terminal, not from Discord — useful for admin tooling that shouldn't be exposed to guild members:

```java
public class GreetConsoleCommand extends ConsoleCommandExecutor implements ConsoleCommandTabCompleter {
    @Override
    public void execute(@NotNull String[] args, @NotNull String alias,
                        @NotNull ConsoleCommandRegistry.ConsoleCommand consoleCommand) {
        // alias is what was typed, e.g. "greet" or "hi"
        if (args.length != 1) {
            getConsoleLogger().error("Usage: {} <morning|evening>", alias);
            return;
        }
        getConsoleLogger().info("Good {}!", args[0]);
    }

    // Optional: suggestions when TAB is pressed after the command name
    @Override
    public @NotNull String[] complete(@NotNull String[] args, @NotNull String alias,
                                      @NotNull ConsoleCommandRegistry.ConsoleCommand consoleCommand) {
        return args.length == 1 ? new String[]{"morning", "evening"} : new String[0];
    }
}
```

```java
Comitas.getConsoleCommandRegistry().register(
        new GreetConsoleCommand(),
        "Greets the console",
        "greet", "hi" // aliases
);
```

Command names are completed automatically. For the arguments, an executor implementing `ConsoleCommandTabCompleter`
is used as the command's tab completer, or pass one (e.g. a lambda) with
`register(executor, tabCompleter, description, aliases...)`. The last element of `args` is the argument being typed, up
to the cursor (empty if a new one was just started). Return all suggestions for it, the console only shows the ones
matching what was typed. Arguments are separated by whitespace, quotes have no special meaning.

`ConsoleCommandRegistry#registeredCommands()` lists every console command currently registered, across all plugins, as `ConsoleCommand` records. For colored console output outside of a command (e.g. in `getLogger()` calls that bypass SLF4J formatting), `ConsoleColor` provides ANSI constants (`ConsoleColor.RED`, `ConsoleColor.BOLD`, `ConsoleColor.BG_BLUE`, ...) plus `ConsoleColor.of(Color)` for arbitrary RGB colors.

## Scheduler

Use `Comitas.getScheduler()` instead of spawning raw threads, so tasks are tracked and can be cancelled when your plugin is disabled/reloaded:

```java
Scheduler scheduler = Comitas.getScheduler();

// Fire-and-forget, off the calling thread
scheduler.runTaskAsynchronously(this, () -> getLogger().info("Running in the background"));

// Once, after a delay
Task reminder = scheduler.runTaskLaterAsynchronously(this, () -> {
    channel.sendMessage(Component.text("5 minutes are up!"));
}, 5, TimeUnit.MINUTES);

// Repeating, with an initial delay then a fixed interval
Task heartbeat = scheduler.runTaskTimerAsynchronously(this, () -> {
    getLogger().info("Still alive");
}, 0, 1, TimeUnit.MINUTES);

// Later...
heartbeat.cancel();
heartbeat.isCancelled();
```

`this` in these calls refers to your `Plugin` instance (e.g. your `Main` class extending `Plugin`) — the scheduler uses it to track which plugin owns each `Task`, via `Task#getOwner()`.

## Persistent Data Storage

`PersistentDataStorage` persists simple key/value data across bot restarts, scoped per-plugin. Access it either statically from within a `Plugin` subclass, or via the `PluginManager`:

```java
PersistentDataStorage storage = getPersistentDataStorage(); // from within your Plugin class
// or: Comitas.getPluginManager().getPersistentDataStorage();

storage.set("welcome-message", PersistentDataTypes.STRING, "Hello!");

String message = storage.get("welcome-message", PersistentDataTypes.STRING, "Hi there!"); // with fallback

if (storage.has("welcome-message", PersistentDataTypes.STRING)) {
    storage.remove("welcome-message");
}
```

`PersistentDataTypes` provides: `STRING`, `INTEGER`, `LONG`, `DOUBLE`, `BYTE`, `SHORT`, `BOOLEAN`, and array variants of each (`STRING_ARRAY`, `INTEGER_ARRAY`, ...). `PersistentDataTypes.get(String name)` resolves a type by its registered name if you need to persist the type alongside the key dynamically.

Custom `PersistentDataType`s must serialize to plain data: strings, numbers, booleans, arrays, lists and maps.
Anything else is rejected with an `IllegalArgumentException`.

## Sandbox & Permissions

Plugins run in a sandbox. Each class is verified before it is loaded, so only the Comitas API, your own classes and a
safe subset of the JDK can be used. Forbidden calls (like `System.exit`, `Runtime.exec`, `java.io.File`, reflection on
classes that aren't yours, `MethodHandles`, ...) throw a `SecurityException` when they are reached, so unused code paths
of bundled libraries don't stop your plugin from loading. Bundling JDA is not allowed.

Some capabilities have to be requested in `plugin.properties` and granted by the server owner, who is asked on install:

```properties
permissions=network,file_storage
permission.network.reason=Fetches forecasts from api.weather.example
# Without it, the plugin isn't loaded
permission.network.required=true
permission.file_storage.reason=Caches downloaded radar images
```

| Permission            | `PluginPermission`    | Allows                                                                                                |
|-----------------------|-----------------------|-------------------------------------------------------------------------------------------------------|
| `network`             | `NETWORK`             | `java.net.http.HttpClient`, sockets, `java.net.URL` (only `http` and `https`), JDBC, the JDK's HTTP server |
| `file_storage`        | `FILE_STORAGE`        | Writing to your own folder, see below                                                                 |
| `server_control`      | `SERVER_CONTROL`      | `Comitas.shutdown()`, `reloadSoft()` and `reloadHard()` of the plugin manager                         |
| `libraries`           | `LIBRARIES`           | Bundled library jars, sandboxed like your code, see [Libraries](#libraries)                           |
| `risky_libraries`     | `RISKY_LIBRARIES`     | Unsandboxed libraries like database drivers, and JDBC, see [Risky Libraries](#risky-libraries)        |
| `java_applications`   | `JAVA_APPLICATIONS`   | Running jars of your file system, see [Java Applications](#java-applications)                         |
| `voice_recording`     | `VOICE_RECORDING`     | Recording members in voice channels, see [Recording](#recording)                                      |

Mark a permission as `required`, if your plugin can't work without it, it is then only loaded if the permission was
granted. Check optional ones with `hasPermission(PluginPermission.FILE_STORAGE)` and degrade gracefully, the owner may
deny them.

### Discord Permissions

Declare the Discord permissions your plugin uses (the [`Permission`](../comitas-api/src/main/java/cloud/thehsi/ComitasBotJ/API/Discord/Permission.java)
names, case insensitive):

```properties
discord-permissions=send_messages,embed_links,manage_messages
# Hard dependency: without it, the plugin isn't loaded
discord-permission.send_messages.required=true
discord-permission.manage_messages.reason=Deletes spam
```

* **Required** (hard) permissions must be granted by the server owner, and the bot must have them in at least one guild,
  otherwise your plugin isn't loaded. Guilds lacking one are warned about.
* **Optional** (soft) permissions only cause a warning, if the bot has them in no guild.
* The server owner is asked which of them your plugin may use, like for the permissions above. Your plugin can then
  only use the granted ones, even if the bot has more: calling a method, whose `@RequiresBotPermission` isn't satisfied,
  throws a `SecurityException`, and so does sending embeds without `embed_links` or files without `attach_files`.
  Every API method lists the permissions it needs with `@RequiresBotPermission`.
* If the bot itself lacks a permission, API calls throw a `MissingBotPermissionException`, which names the missing
  permission (`getPermission()`) and where it is missing:

```java
try {
    channel.sendMessage(Component.text("Hello"));
} catch (MissingBotPermissionException e) {
    getConsoleLogger().warn("Can't greet: {}", e.getMessage()); // The bot is missing the SEND_MESSAGES permission in #general (...) of ...
}
```

> [!WARNING]
> Plugins, which don't declare `discord-permissions`, can currently use every permission the bot has, with a warning.
> This will be removed in the next release, undeclared plugins will then get no Discord permissions.
> Declare an empty `discord-permissions=`, if your plugin doesn't need any.

### Files

Plugins can't access the host's file system, each plugin has its own, isolated one. Its root `/` is the folder
`data/volumes/<Plugin UUID>/` on the host, which is always readable, but only writable with `file_storage`.
`Path.of`, `Paths.get` and `FileSystems.getDefault()` resolve in it, as does `getDataFolder()`:

```java
Path cache = Path.of("/cache/radar.png"); // same as getDataFolder().resolve("cache/radar.png")
Files.createDirectories(cache.getParent());
Files.write(cache, bytes);
```

`java.io.File`, `FileInputStream` & co., `Path.of(URI)` and `Path#toFile()` are not available, use `java.nio.file.Files`.
Paths can't leave the file system, `..` stops at its root.
If the server owner set `plugin-data-quota-mb`, creating or writing files fails with a `FileSystemException` once your
folder reached that size, deleting files always works.

Server owners can make additional directories available as mount points (`/mnt/<name>`). List them with `getMounts()`,
get one with `getMount("name")` (`null` if it doesn't exist) or ask for one while running:

```java
requestMount("music", "Plays your music collection", true).thenAccept(music -> {
    if (music == null) return; // denied, or no console to ask
    try (var files = Files.list(music)) { /* ... */ }
});
```

The owner is asked `[Y] Yes / [N] No / [I] Never` and enters the directory. A granted mount point is saved and is
available right away and after restarts. After `Never`, requests for that name complete with `null` without asking.
Mount points may be read-only, writing to them throws an `AccessDeniedException`.

A **mapped** mount point is a shared directory Comitas creates and manages itself (`data/mapped/<name>/` on the host),
the owner only answers `Y / N / I`, without entering a directory. Every plugin granted a mapped mount point with the
same name (case-insensitive) sees the same directory, so plugins can exchange files through it:

```java
requestMount("shared-cache", "Shares rendered images with the gallery plugin", false, true).thenAccept(shared -> {
    if (shared == null) return; // denied, or no console to ask
    Files.write(shared.resolve("latest.png"), image);
});
```

Owners can also grant one in the plugin's security file with `mapped-mount.<name>=true` (and
`mapped-mount.<name>.read-only=true`). Mapped directories don't count towards `plugin-data-quota-mb`.

Resources from your own jar can be read with `getClass().getResourceAsStream("/config.yml")`.

### Libraries

Pure Java libraries can simply be shaded into your jar, they are sandboxed like your own code. If you don't want to
shade them (e.g. an HTTP server like NanoHTTPD, or a signed / multi-release jar), bundle them as jars inside your jar
and list them as `libraries`:

```properties
permissions=libraries,network
permission.libraries.reason=Serves the dashboard
permission.network.reason=Listens on port 8080
# Paths inside your jar, separated by commas
libraries=META-INF/libs/nanohttpd-2.3.1.jar
```

Their classes are verified and rewritten like your own classes: they only have the permissions your plugin was granted,
use your file system and log through your logger. A server socket still needs `network`, writing files still needs
`file_storage`. Code paths that need more than the sandbox allows (e.g. `ServiceLoader`, `java.io.File`, native code)
throw a `SecurityException` when they are reached, such libraries need [Risky Libraries](#risky-libraries).
Without the permission, the libraries aren't loaded.

The JDK's own HTTP server (`com.sun.net.httpserver`) is available with just the `network` permission, except
`SimpleFileServer`, which serves host directories:

```java
HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);
server.createContext("/", exchange -> {
    byte[] body = "Hello".getBytes(StandardCharsets.UTF_8);
    exchange.sendResponseHeaders(200, body.length);
    try (OutputStream out = exchange.getResponseBody()) {
        out.write(body);
    }
});
server.start(); // stop it in onDisable()
```

### Risky Libraries

Libraries that need more than the sandbox allows, like JDBC drivers with native code (`sqlite-jdbc`, H2, ...), can be
bundled as risky libraries instead. List them in `plugin.properties` and request the `risky_libraries` permission:

```properties
permissions=risky_libraries,file_storage
permission.risky_libraries.reason=Stores levels in an SQLite database
permission.risky_libraries.required=true
permission.file_storage.reason=The database file
# Paths inside your jar, separated by commas
risky-libraries=META-INF/libs/sqlite-jdbc-3.50.3.0.jar
```

With Maven, `maven-dependency-plugin` can copy the driver into your jar (don't also shade it):

```xml
<plugin>
    <artifactId>maven-dependency-plugin</artifactId>
    <executions>
        <execution>
            <phase>prepare-package</phase>
            <goals><goal>copy</goal></goals>
            <configuration>
                <artifactItems>
                    <artifactItem>
                        <groupId>org.xerial</groupId>
                        <artifactId>sqlite-jdbc</artifactId>
                        <version>3.50.3.0</version>
                    </artifactItem>
                </artifactItems>
                <outputDirectory>${project.build.outputDirectory}/META-INF/libs</outputDirectory>
                <stripVersion>false</stripVersion>
            </configuration>
        </execution>
    </executions>
</plugin>
```

Risky library classes are **not sandboxed**, they can do anything the server can, so the owner should only grant this to
plugins they trust. It is never granted automatically through `plugin-permission-default`, the owner has to accept it in
the prompt or set `permission.risky_libraries=true` in the plugin's security file. Your own classes stay sandboxed, but may use
the library classes and `java.sql`:

```java
Class.forName("org.sqlite.JDBC"); // registers the driver
String database = getHostPath(getDataFolder().resolve("levels.db"));
try (Connection connection = DriverManager.getConnection("jdbc:sqlite:" + database)) {
    // ...
}
```

Risky libraries see the host's real file system, not your plugin's. `getHostPath(path)` translates a path of your file
system into the host path (as a `String`, it only works with the `risky_libraries` permission). What a library does with it
isn't restricted by `file_storage`, read-only mount points or the data quota. Libraries only see the JDK and the Comitas API, not the core's own
dependencies or other plugins. Library methods taking or returning classes the sandbox denies (like `java.io.File`)
can't be called from your code. Without the permission, the libraries aren't loaded and using them throws a
`SecurityException`.

### Java Applications

With `java_applications`, your plugin can run jars of its file system (e.g. a tool it downloaded or bundles as a
resource) as Java applications:

```java
Path jar = getDataFolder().resolve("tools/converter.jar");
try (JavaApplication converter = loadJavaApplication(jar)) { // Main-Class from the manifest
    int status = converter.run("--input", "/in.txt", "--output", "/out.txt"); // blocks
}

JavaApplication worker = loadJavaApplication(jar, "com.example.Worker"); // explicit main class
worker.start("--daemon").thenAccept(status -> getLogger().info("Worker exited with {}", status));
```

Applications run inside your plugin's sandbox, with your permissions, file system (`Path.of` resolves in it) and
logger. Each application has its own class loader: it can't see your classes and you can't see its classes.
Jars listed in the `Class-Path` of its manifest are loaded too, if they exist next to it in your file system.
`System.exit(status)` ends the application's `main` method with that status (returned by `run`), not the server.
Threads it starts keep running after `main` returned; `close()` (or unloading your plugin) only stops new classes from
being loaded.

## Plugin Manager & Cross-Plugin Communication

`PluginManager` (via `Comitas.getPluginManager()`) is the hub for plugin introspection, event registration and inter-plugin messaging:

```java
PluginManager pm = Comitas.getPluginManager();

pm.countPlugins();
pm.getAllPluginMetadata();          // name, version, jarName, targetAPI, uuid, consoleCommandPrefix per plugin
pm.lookupPlugin(somePluginInstance);
pm.reloadSoft();                    // reload plugins, onLoad() and onEnable() run right after each other
pm.reloadHard();                    // reload plugins, config and the bot connection itself, onEnable() runs once reconnected
pm.registerEvents(this, listener);  // same call used for your Main class's own listeners
```

### Sending Packages

Plugins can talk to each other without a hard compile-time dependency by broadcasting a `Package` — any class implementing the single-method `Package` interface — and having other plugins listen for it with `PackageSentEvent<T>`:

```java
public record EconomyBalanceRequest(long userId) implements Package {
    @Override
    public @NotNull String getIdentifier() {
        return "economy:balance-request";
    }
}
```

```java
// Plugin A: broadcasts the package
Comitas.getPluginManager().sendPackage(new EconomyBalanceRequest(user.getId()));
```

```java
// Plugin B: listens for it
@EventHandler
public void onBalanceRequest(PackageSentEvent<EconomyBalanceRequest> event) {
    EconomyBalanceRequest request = event.getPackage();
    getLogger().info("Balance requested for user {}", request.userId());
}
```

Packages are mutable objects shared by reference across every listening plugin, so a plugin further down the call chain can read (and, if the package type exposes setters, modify) the same instance other plugins received — keep that in mind when designing a package's fields for multi-plugin integrations.

### Plugin Dependencies

If your plugin needs another plugin to work, e.g. because it listens for its packages, declare it in `plugin.properties`:

```properties
# Uuids (preferred, names aren't unique) or names of plugins, separated by commas
dependencies=3f1c0b6e-8f0a-4c1e-9a57-2b8c3c0d9e11, EconomyPlugin
```

* Dependencies are always loaded and enabled before your plugin, so their `onLoad()` and `onEnable()` already ran when yours run,
  and they are disabled after yours.
* Without all its dependencies, your plugin isn't loaded. `plugins -a` shows why (not installed, failed to load, circular dependency).
* `plugins load <jar>` loads the dependencies of a jar first, if they aren't loaded yet.
* Unloading a plugin also unloads the plugins depending on it, reloading it with `plugins reload` reloads them as well.

Dependencies only control the load order, your plugin still can't use the classes of another plugin, talk to it with packages.

## Upgrading to a New API Version

Plugins built against an older API version keep working in most cases: the server runs them in compatibility mode
and warns about changes it can't emulate. To move your plugin to the newest API, run the OpenRewrite upgrade
recipe published with every release (replace `1.0.18` with the version you upgrade to):

```bash
mvn org.openrewrite.maven:rewrite-maven-plugin:run -Drewrite.recipeArtifactCoordinates=cloud.thehsi.ComitasBotJ:comitas-compatibility:1.0.18 -Drewrite.activeRecipes=cloud.thehsi.ComitasBotJ.UpgradeToLatest
```

It renames changed API usages, updates the `comitas-api` dependency and leaves `TODO Comitas` comments where your
attention is needed. Afterwards update `api-target` in `plugin.properties`.
See [API Compatibility](COMPATIBILITY.md) for Gradle and details.

[^1]: We are not affiliated with JetBrains. We use IntelliJ IDEA because, in our opinion, it provides the easiest development experience for this project.
<!-- @formatter:on -->
