package cloud.thehsi.ComitasBotJ.Discord.Channel;

import cloud.thehsi.ComitasBotJ.API.Discord.Channel.Attributes.ICategorizableChannel;
import cloud.thehsi.ComitasBotJ.API.Discord.Channel.Category;
import cloud.thehsi.ComitasBotJ.App.DebugLogging;
import org.jetbrains.annotations.Nullable;

/**
 * Implements {@link ICategorizableChannel} for every channel class, which has a JDA channel, that can be in a category
 */
public interface CategorizableChannelSupport extends ManageableChannelSupport, ICategorizableChannel {
    private net.dv8tion.jda.api.entities.channel.attribute.ICategorizableChannel categorizable() {
        return (net.dv8tion.jda.api.entities.channel.attribute.ICategorizableChannel) manageableChannel();
    }

    @Override
    default @Nullable Category getCategory() {
        DebugLogging.action();
        net.dv8tion.jda.api.entities.channel.concrete.Category category = categorizable().getParentCategory();
        return category == null ? null : new InternalCategory(category);
    }

    @Override
    default void setCategory(@Nullable Category category) {
        DebugLogging.action(category);
        net.dv8tion.jda.api.entities.channel.concrete.Category parent = null;
        if (category != null) {
            if (!(category instanceof InternalCategory internal))
                throw new IllegalArgumentException("Category was not created by Comitas");
            if (internal.category.getGuild().getIdLong() != manageableChannel().getGuild().getIdLong())
                throw new IllegalArgumentException("The category belongs to another guild");
            parent = internal.category;
        }
        categorizable().getManager().setParent(parent).complete();
    }

    @Override
    default void syncPermissionsWithCategory() {
        DebugLogging.action();
        if (categorizable().getParentCategory() == null)
            throw new IllegalStateException("The channel isn't in a category");
        categorizable().getManager().sync().complete();
    }

    @Override
    default boolean isSyncedWithCategory() {
        DebugLogging.action();
        return categorizable().getParentCategory() != null && categorizable().isSynced();
    }
}
