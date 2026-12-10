package cloud.thehsi.ComitasBotJ.Discord.Message.Cache;

import cloud.thehsi.ComitasBotJ.API.Discord.Message.Cache.CachedMessage;
import cloud.thehsi.ComitasBotJ.API.Discord.Message.Components.Component;
import cloud.thehsi.ComitasBotJ.API.Discord.User.User;
import cloud.thehsi.ComitasBotJ.App.DebugLogging;
import cloud.thehsi.ComitasBotJ.Discord.DiscordAPI;
import cloud.thehsi.ComitasBotJ.Discord.Message.Components.ComponentUnparser;
import cloud.thehsi.ComitasBotJ.Discord.User.InternalUser;
import net.dv8tion.jda.api.JDA;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.time.Instant;

public record InternalCachedMessage(long id, long channelId, long guildId, long authorId, @NotNull String rawContent,
                                    @NotNull Instant createdAt, @Nullable Instant editedAt,
                                    @Nullable Instant deletedAt) implements CachedMessage {
    @Override
    public long getId() {
        DebugLogging.action();
        return id;
    }

    @Override
    public long getChannelId() {
        DebugLogging.action();
        return channelId;
    }

    @Override
    public long getGuildId() {
        DebugLogging.action();
        return guildId;
    }

    @Override
    public long getAuthorId() {
        DebugLogging.action();
        return authorId;
    }

    @Override
    public @Nullable User getAuthor() {
        DebugLogging.action();
        JDA jda = DiscordAPI.nullableApi();
        if (jda == null) return null;
        net.dv8tion.jda.api.entities.User user = jda.getUserById(authorId);
        return user == null ? null : new InternalUser(user);
    }

    @Override
    public @NotNull String getRawContent() {
        DebugLogging.action();
        return rawContent;
    }

    @Override
    public @NotNull Component getContent() {
        DebugLogging.action();
        return ComponentUnparser.unparseComponent(rawContent);
    }

    @Override
    public @NotNull Instant getCreatedAt() {
        DebugLogging.action();
        return createdAt;
    }

    @Override
    public @Nullable Instant getEditedAt() {
        DebugLogging.action();
        return editedAt;
    }

    @Override
    public @Nullable Instant getDeletedAt() {
        DebugLogging.action();
        return deletedAt;
    }
}
