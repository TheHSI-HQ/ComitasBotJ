package cloud.thehsi.ComitasBotJ.Discord.Voice;

import cloud.thehsi.ComitasBotJ.API.Bot.Comitas;
import cloud.thehsi.ComitasBotJ.API.Plugin.Plugin;
import cloud.thehsi.ComitasBotJ.Main;
import cloud.thehsi.ComitasBotJ.Plugin.InternalPluginManager;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * The finish callbacks of a playback or recording, run once on a background thread, as the plugin that registered them.
 */
final class VoiceCallbacks {
    private static final @NotNull Logger logger = LoggerFactory.getLogger(Main.LOGGER_ROOT_PATH + ".Voice");
    private static final @NotNull ExecutorService executor = Executors.newCachedThreadPool(r -> {
        Thread thread = new Thread(r, "ComitasVoiceCallback");
        thread.setDaemon(true);
        return thread;
    });

    private final @NotNull List<Registered> callbacks = new CopyOnWriteArrayList<>();
    private final @NotNull CountDownLatch finished = new CountDownLatch(1);

    private static void run(@NotNull Registered registered) {
        executor.execute(() -> {
            Plugin previous = registered.owner() == null ? null : InternalPluginManager.setContextPlugin(registered.owner());
            try {
                registered.callback().run();
            } catch (Exception | LinkageError e) {
                logger.error("Error in a voice callback", e);
            } finally {
                if (registered.owner() != null) InternalPluginManager.restoreContextPlugin(previous);
            }
        });
    }

    /**
     * Registers a callback, runs it right away if {@link #finish()} was called already
     */
    void add(@NotNull Runnable callback) {
        Registered registered = new Registered(callback, Comitas.getPluginManager().getPlugin());
        synchronized (this) {
            if (finished.getCount() > 0) {
                callbacks.add(registered);
                return;
            }
        }
        run(registered);
    }

    /**
     * @return True the first time, false if it was finished already
     */
    boolean finish() {
        synchronized (this) {
            if (finished.getCount() == 0) return false;
            finished.countDown();
        }
        callbacks.forEach(VoiceCallbacks::run);
        callbacks.clear();
        return true;
    }

    boolean isFinished() {
        return finished.getCount() == 0;
    }

    @NotNull
    CountDownLatch latch() {
        return finished;
    }

    private record Registered(@NotNull Runnable callback, @Nullable Plugin owner) {
    }
}
