package cloud.thehsi.ComitasBasePlugin.ConsoleCommands;

import cloud.thehsi.ComitasBotJ.API.Bot.Comitas;
import cloud.thehsi.ComitasBotJ.API.Console.ConsoleColor;
import cloud.thehsi.ComitasBotJ.API.Console.ConsoleCommandExecutor;
import cloud.thehsi.ComitasBotJ.API.Console.ConsoleCommandRegistry;
import cloud.thehsi.ComitasBotJ.API.Console.ConsoleCommandTabCompleter;
import cloud.thehsi.ComitasBotJ.Configuration.RuntimeSettings;
import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.util.Arrays;
import java.util.Objects;

public class SettingsConsoleCommand extends ConsoleCommandExecutor implements ConsoleCommandTabCompleter {
    public SettingsConsoleCommand() {
        Comitas.getConsoleCommandRegistry().register(
                this,
                "Shows and changes the server settings while running",
                "settings", "config"
        );
    }

    @NotNull
    private static String format(@NotNull RuntimeSettings.Setting setting) {
        String value = Comitas.getSettings().getString(setting.key());
        if (value == null) return ConsoleColor.BRIGHT_BLACK + "(unset)";
        String color = Objects.equals(value, setting.defaultValue()) ? ConsoleColor.BRIGHT_BLACK.toString() : ConsoleColor.BRIGHT_GREEN.toString();
        return color + (value.isEmpty() ? "''" : value);
    }

    @Override
    public void execute(@NotNull String @NotNull [] args, @NotNull String alias,
                        @NotNull ConsoleCommandRegistry.ConsoleCommand consoleCommand) {
        if (args.length == 0) {
            list();
            return;
        }

        RuntimeSettings.Setting setting = RuntimeSettings.get(args[0]);
        if (setting == null) {
            getConsoleLogger().error("Unknown setting '{}'. Usage: settings [setting] [value]", args[0]);
            return;
        }

        if (args.length == 1) {
            show(setting);
            return;
        }

        // Values may contain spaces, e.g. activity names
        String value = String.join(" ", Arrays.copyOfRange(args, 1, args.length));
        try {
            String saved = RuntimeSettings.set(setting.key(), value);
            getConsoleLogger().info("Set {} to '{}', {}", setting.key(), saved, setting.apply().description());
        } catch (IllegalArgumentException e) {
            getConsoleLogger().error(e.getMessage());
        } catch (IOException e) {
            getConsoleLogger().error("Couldn't save server.properties: {}", e.getLocalizedMessage());
        }
    }

    private void list() {
        getConsoleLogger().info("Settings (change with: settings <setting> <value>):");
        for (RuntimeSettings.Setting setting : RuntimeSettings.all())
            getConsoleLogger().info("  {}{}{} = {}{}", ConsoleColor.WHITE, setting.key(), ConsoleColor.RESET,
                    format(setting), ConsoleColor.RESET);
    }

    private void show(@NotNull RuntimeSettings.Setting setting) {
        getConsoleLogger().info("{}{}{} = {}{}", ConsoleColor.BOLD, setting.key(), ConsoleColor.RESET, format(setting), ConsoleColor.RESET);
        getConsoleLogger().info("  {}", setting.description());
        if (setting.type() == RuntimeSettings.Type.CHOICE)
            getConsoleLogger().info("  Values:  {}", String.join(", ", setting.choices()));
        else
            getConsoleLogger().info("  Type:    {}", setting.type().name().toLowerCase());
        getConsoleLogger().info("  Default: {}", setting.defaultValue());
        getConsoleLogger().info("  Changes {}", setting.apply().description());
    }

    @Override
    public @NotNull String[] complete(@NotNull String @NotNull [] args, @NotNull String alias,
                                      @NotNull ConsoleCommandRegistry.ConsoleCommand consoleCommand) {
        if (args.length == 1)
            return RuntimeSettings.all().stream().map(RuntimeSettings.Setting::key).toArray(String[]::new);
        if (args.length == 2) {
            RuntimeSettings.Setting setting = RuntimeSettings.get(args[0]);
            if (setting != null) return setting.suggestions().toArray(String[]::new);
        }
        return new String[0];
    }
}
