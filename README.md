# ComitasBotJ

> [!IMPORTANT]
> ComitasBotJ is still in early development, if you're missing any feature, please open an issue

[![Build ComitasBotJ](https://github.com/TheHSI-HQ/ComitasBotJ/actions/workflows/maven-build.yml/badge.svg)](https://github.com/TheHSI-HQ/ComitasBotJ/actions/workflows/maven-build.yml)

## What is ComitasBotJ?
ComitasBotJ is a modular Discord bot framework that allows multiple features to run inside a single bot instance. Functionality is provided through independently loadable plugins, making it easy to extend the bot without modifying the core runtime.

Also known as the continuation of [ComitasBot](https://git.thehsi.cloud/TheHSI/ComitasBot).

## Features

- Plugin-based architecture
- Single bot instance replacing multiple single-purpose bots
- Persistent configuration system
- Hot-loadable plugin support
- Java API for developing custom plugins
- Fast startup

## Installation

### Requirements

- Java 25 or newer (plugins are still compiled for Java 21)
- Discord Bot Token
- Internet access to communicate with Discord

### Option 1. Download the Precompiled JAR

Download the latest `comitas-core-*.jar` from the [Releases page](https://github.com/TheHSI-HQ/ComitasBotJ/releases)

Start it using

```bash
java -jar comitas-core-<version>.jar
```

### Option 2. Build from Source

1. Prerequisites:

   - Java 25 or newer (plugins are still compiled for Java 21)
   - Maven
   - Git

2. Clone the Repo

    ```bash
    git clone https://github.com/TheHSI-HQ/ComitasBotJ
    cd ComitasBotJ
    ```

3. Install the API to the local Maven repository

    ```bash
    mvn -pl comitas-api -am clean install
    ```

4. Build ComitasBotJ (comitas-core)

    ```bash
    mvn -pl comitas-core -am clean package
    cd comitas-core
    cd target
    ```

5. Start the Server
    
    ```bash
    java --enable-native-access=ALL-UNNAMED -jar comitas-core-<version>.jar
    ```

6. Configure the Bot

    Before ComitasBotJ can connect to Discord, you must provide a valid Discord bot token.

   **In modern installs, ComitasBotJ will prompt you at first startup once for your bot token, so you can skip ahead**

   If you decide not to use First Time Startup config,
   open the generated `data/token.secret` file and add your token after `bot=`:
    
    ```properties
    bot=YOUR_DISCORD_BOT_TOKEN
    ```
    
    Save the file and restart ComitasBotJ. Once the bot successfully connects to Discord, type `invite` into the bot's terminal and press **Enter**.

   ComitasBotJ will generate an invitation link. Open the link in your browser and follow the instructions to invite the
   bot to your Discord server.

> [!IMPORTANT]
> For production use, add a [permission integer](https://discordapi.com/permissions.html#248896) to the `invite` command (e.g. `invite 248896`)!
>
> Only give the bot permissions it actually needs, in case it gets compromised.

> [!IMPORTANT]
> Due to current limitations, the bot requires all of these intents: `GUILD_MEMBERS`, `MESSAGE_CONTENT`,
> `GUILD_PRESENCES`

## Security

> [!WARNING]
> The sandbox is not a cure all solution, **DO NOT INSTALL UNTRUSTED PLUGINS**,
> they may still be able to damage your system.
>
> The sandbox only prevents common entry points to our best knowledge, it is not
> uncircumventable.


Plugins run in a sandbox. Every plugin class is verified before it is loaded, and plugins can only use the
Comitas API and a safe subset of the JDK:

- Plugins can never reach the Discord token: core classes, JDA, the token file, environment variables, system
  properties, reflection on foreign classes, method handles, native code, processes, deserialization and JMX are
  unavailable. Plugin jars bundling JDA are refused.
- Everything else needs a permission, which the server owner grants per plugin:

| Permission        | Allows                                                                                    |
|-------------------|-------------------------------------------------------------------------------------------|
| `network`         | Outgoing network access (`HttpClient`, sockets, `http(s)://` URLs)                        |
| `file_storage`    | Writing files in the plugin's own folder, `data/volumes/<Plugin UUID>/` (always readable) |
| `voice_recording` | Recording members in voice channels                                                       |

Each plugin sees its own, fake file system: `/` is `data/volumes/<Plugin UUID>/` and `/mnt/<name>` are its mount points.
Without `file_storage`, the plugin can only read its folder.

When a plugin requesting permissions is installed, ComitasBotJ asks on the console:

```text
──── Permission Request ────────────────────────────────
Plugin Weather 1.0 (weather.jar) requested:
  1. Network Access (required): Fetches forecasts from api.weather.example
  2. File Storage: Caches downloaded radar images
What do you grant?
  [A] All / [O] Only Required / [N] None / [1,2] Selected
  [E] All for Every Plugin / [R] Only Required for Every Plugin / [X] None for Every Plugin
> 
```

`A` grants everything, `O` only the permissions the plugin marked as required, `N` nothing and `1,2` single permissions.
`E`, `R` and `X` do the same for every plugin from now on, without asking again (sets `plugin-permission-default` to
`all`, `required` or `none`). A plugin isn't loaded, if one of its required permissions isn't granted. Without an
interactive console (e.g. `--no-cmd` or Docker without a TTY), requested permissions are denied until they are decided.

The answers are stored in `data/security/<Plugin UUID>.security.properties`, which can also be edited by hand
(changes apply on the next reload). It can additionally make host directories available to the plugin:

```properties
uuid=d152236f-96df-4be1-8f2b-6738c4194ed7
permission.network=true
permission.file_storage=false
# Visible to the plugin as /mnt/music (use / or \\ as path separator)
mount.music=D:/Music
mount.music.read-only=true
# The plugin may not request /mnt/photos anymore
denied-mount.photos=true
```

Plugins can also request a mount point while running, you're then asked on the console:

```text
──── Mount Request ─────────────────────────────────────
Plugin Weather requested a directory as /mnt/music (read-only):
  Plays your music collection
Do you grant it?
  [Y] Yes / [N] No / [I] Never
> 
```

After `Y`, you enter the directory, which is saved to the security file. `I` saves `denied-mount.<name>=true`.

To see what a plugin is allowed to do, run `permissions <uuid>` (or `perms`, the name of a loaded plugin works too) on
the console. Without an argument, it lists every plugin with security settings:

```text
> permissions 44444444-4444-4444-4444-444444444444
Weather 1.0 (44444444-4444-4444-4444-444444444444) - loaded
  Settings: data/security/44444444-4444-4444-4444-444444444444.security.properties
  Files:    data/volumes/44444444-4444-4444-4444-444444444444 (seen as /)
Permissions:
  Network Access (network): granted
  File Storage (file_storage): denied
Mount points:
  /mnt/music -> D:/Music (read-only)
Never granted: /mnt/photos
```

Mount points the plugin can't use (missing directory, protected location, ...) are marked as unavailable with the reason.

Directories overlapping `data/`, `server.properties`, `plugins/`, `logs/` or the Comitas jar can't be mounted.

Plugins declare the Discord permissions they use, and you're asked which of them a plugin may use:

```text
──── Discord Permission Request ────────────────────────
Plugin Moderation 1.0 (moderation.jar) requested these Discord permissions, it can only use the granted ones (and only if the bot has them too):
  1. Send Messages (required): (no reason given)
  2. Manage Messages: Deletes spam
  3. Ban Members: Bans spammers
What do you grant?
  [A] All / [O] Only Required / [N] None / [1,2,3] Selected
  [E] All for Every Plugin / [R] Only Required for Every Plugin / [X] None for Every Plugin
> 
```

A plugin can then only use the granted permissions, even if the bot runs as an administrator. They are stored as
`discord-permission.<name>=true` in the security file, adding such lines limits a plugin, which doesn't declare its
Discord permissions, as well. You're asked again, when an updated plugin declares new permissions.
When the bot connects (and on every reload), the declared permissions are checked against the bot's roles: a plugin
isn't loaded, if the bot lacks a required permission in every guild, otherwise missing ones are warned about.

> [!WARNING]
> Plugins, which don't declare their Discord permissions, can use everything the bot is allowed to (e.g. kick members),
> unless you limit them in the security file. Only install plugins you trust with that.

## Configuration

### server.properties

The `server.properties` file is automatically created on the first startup. It is used to persistently configure ComitasBotJ.

| Property                       | Type     | Default       | Description                                                                                                                                                                 |
|--------------------------------|----------|---------------|-----------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| `enabled`                      | boolean  | `true`        | Enables or disables the bot                                                                                                                                                 |
| `load-plugins`                 | boolean  | `true`        | Enables or disables the loading of plugins                                                                                                                                  |
| `allowed-plugins`              | string[] | `*`           | A comma-separated list of plugin names or UUIDs. Plugins that do not match any entry will not be loaded. Optionally, suffix the plugin name / uuid with `!sha256=FILE_HASH` |
| `bot-activity-name`            | string   | `ComitasBotJ` | The activity name displayed by the bot, empty for none                                                                                                                      |
| `bot-activity-type`            | string   | `watching`    | How the activity is shown: `watching`, `playing`, `listening`, `competing` or `custom`                                                                                      |
| `bot-status`                   | string   | `online`      | The bot's online status: `online`, `idle` or `dnd`                                                                                                                          |
| `plugin-permission-default`    | string   | `ask`         | What new plugins are granted without asking: `ask` (ask on the console), `all` (not recommended), `required` or `none`                                                      |
| `compatibility-layer`          | boolean  | `true`        | Runs plugins built against an older API version in [compatibility mode](docs/COMPATIBILITY.md) instead of rejecting them                                                    |
| `prune-guild-commands`         | boolean  | `false`       | Removes guild commands no plugin registered (they may belong to another application of the same bot)                                                                        |
| `plugin-data-quota-mb`         | number   | `0`           | The maximum size of each plugin's data folder in MB, `0` for no limit                                                                                                       |
| `message-cache`                | boolean  | `false`       | Stores the messages the bot sees in `data/messages.db`, so plugins know the content of edited and deleted messages                                                          |
| `message-cache-retention-days` | number   | `7`           | After how many days cached messages are removed                                                                                                                             |

Most settings can be changed while the bot is running with the `settings` console command:

```text
> settings                          # lists every setting and its value
> settings bot-activity-name        # shows a setting, its allowed values and when a change applies
> settings bot-activity-type playing
> settings bot-activity-name with plugins
> settings message-cache true
```

Values are validated before they are saved to `server.properties`. The presence and the message cache change
immediately,
plugin related settings on the next `reload`, `enabled` after a restart. Plugins can read the settings, but not change
them.

> [!NOTE]
> The message cache stores message content on disk. Only enable it if the people on your servers are fine with that, and
> keep `message-cache-retention-days` as short as your plugins need.

### File Structure

The following files and directories are created and used by ComitasBotJ:

```text
.
├── comitas-core-<version>.jar # The ComitasBotJ executable JAR file
├── server.properties          # The main configuration file
├── logs/                      # Logs from the last 365 days
│   ├── latest.log             # The current log file
│   └── ...
├── plugins/                   # Directory from which plugins are loaded
│   └── <plugin>.jar
└── data/                      # Everything ComitasBotJ manages, never accessible to plugins
    ├── token.secret           # The file containing the Discord bot token
    ├── .cache/                # Instance lock, prevents two instances controlling the same bot
    ├── messages.db            # The message cache, if enabled (SQLite)
    ├── persistent/
    │   └── <uuid>.dat         # Persistent data storage of a plugin
    ├── security/
    │   └── <uuid>.security.properties # Granted permissions & mount points of a plugin
    └── volumes/
        └── <uuid>/            # Files of a plugin, its root directory (writable with file_storage)
```

Plugins are identified by the `uuid` in their `plugin.properties`, it is also shown when the plugin is loaded.
Files of older versions (`tokens.secret`, `.cache/`, `plugin_data/`, `plugins/<Plugin Name>.security.properties`)
are moved into `data/` automatically on startup.

> [!WARNING]
> Never share the `data/` directory, it contains your bot token. Do not modify or delete files in `data/persistent/`
> unless you know exactly what you are doing, plugins rely on the data stored in this directory.


## Plugin Development

ComitasBotJ provides an API for creating custom plugins.

Plugins can:
- Register commands
- Listen to Discord events
- Store persistent data
- Extend bot functionality

See the [API documentation](docs/API.md) for more information.

Breaking API changes are recorded in a machine readable changelog, which lets the server run plugins built for older
versions and upgrades plugin source code automatically, see [API Compatibility](docs/COMPATIBILITY.md).

## Contributing

Pull requests and plugin contributions[^1] are welcome.

## License

See [LICENSE](LICENSE) for details.


[^1]: [Plugin repository](https://github.com/TheHSI-HQ/ComitasBotJPlugins)
