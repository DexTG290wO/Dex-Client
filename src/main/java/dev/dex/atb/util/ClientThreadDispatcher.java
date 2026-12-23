package dev.dex.atb.util;

import dev.dex.atb.logging.DexLogger;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;

import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.Callable;
import java.util.concurrent.CancellationException;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

/**
 * Executes Minecraft client API calls on the thread that initialized the mod.
 *
 * <p>Background scanner/controller threads may submit work here. The work is drained by
 * {@link ClientTickEvents#END_CLIENT_TICK}; callers that need a result wait briefly, while
 * fire-and-forget work is queued. The queue is bounded and calls time out instead of allowing
 * an unbounded backlog or a permanently blocked scheduler thread.</p>
 *
 * <p>This class must be registered during client initialization. It is not a general purpose
 * executor and must not be used for pure logic that does not touch Minecraft.</p>
 */
public final class ClientThreadDispatcher {
    private static final int QUEUE_CAPACITY = 128;
    private static final int MAX_TASKS_PER_TICK = 128;
    private static final long CALL_TIMEOUT_MS = 3000;

    private static final BlockingQueue<PendingTask<?>> QUEUE =
            new ArrayBlockingQueue<>(QUEUE_CAPACITY);

    private static volatile Thread clientThread;
    private static volatile boolean accepting;
    private static boolean eventRegistered;

    private ClientThreadDispatcher() {
    }

    /** Call once from {@code onInitializeClient}, on the Minecraft client thread. */
    public static synchronized void register() {
        clientThread = Thread.currentThread();
        accepting = true;
        if (!eventRegistered) {
            ClientTickEvents.END_CLIENT_TICK.register(client -> drain());
            eventRegistered = true;
        }
    }

    public static boolean isClientThread() {
        return clientThread != null && Thread.currentThread() == clientThread;
    }

    /** Queue a fire-and-forget task, or run it directly when already on the client thread. */
    public static void execute(Runnable task) {
        if (task == null) return;
        if (isClientThread()) {
            runDirect(task);
            return;
        }
        PendingTask<Void> pending = new PendingTask<Void>(() -> {
            task.run();
            return null;
        }, null);
        enqueue(pending);
    }

    /**
     * Run a task on the client thread and return its result.
     *
     * @throws DispatchException if dispatch is unavailable, the queue is full, the call times
     *                           out, is interrupted, or the task fails
     */
    public static <T> T call(Callable<T> task) {
        if (task == null) throw new DispatchException("Client task is null");
        if (isClientThread()) {
            try {
                return task.call();
            } catch (Exception e) {
                throw new DispatchException("Client task failed", e);
            }
        }
        if (!accepting || clientThread == null) {
            throw new DispatchException("ClientThreadDispatcher is not registered");
        }

        CompletableFuture<T> future = new CompletableFuture<>();
        PendingTask<T> pending = new PendingTask<>(task, future);
        if (!enqueue(pending)) {
            throw new DispatchException("Client task queue is full or closed");
        }
        try {
            return future.get(CALL_TIMEOUT_MS, TimeUnit.MILLISECONDS);
        } catch (TimeoutException e) {
            future.cancel(false);
            throw new DispatchException("Client task timed out after " + CALL_TIMEOUT_MS + "ms", e);
        } catch (InterruptedException e) {
            future.cancel(false);
            Thread.currentThread().interrupt();
            throw new DispatchException("Client task was interrupted", e);
        } catch (ExecutionException e) {
            throw new DispatchException("Client task failed", e.getCause());
        } catch (CancellationException e) {
            throw new DispatchException("Client task was cancelled", e);
        }
    }

    private static boolean enqueue(PendingTask<?> task) {
        if (!accepting) {
            DexLogger.warn("Client task rejected - dispatcher is not accepting work.");
            return false;
        }
        if (!QUEUE.offer(task)) {
            DexLogger.warn("Client task rejected - bounded queue is full (%d).", QUEUE_CAPACITY);
            return false;
        }
        return true;
    }

    /** Runs on the client tick thread; bounded work prevents a backlog from freezing the tick. */
    private static void drain() {
        if (!accepting) {
            QUEUE.clear();
            return;
        }
        int count = 0;
        while (count < MAX_TASKS_PER_TICK) {
            PendingTask<?> task = QUEUE.poll();
            if (task == null) return;
            task.run();
            count++;
        }
    }

    private static void runDirect(Runnable task) {
        try {
            task.run();
        } catch (Throwable t) {
            DexLogger.error("Client thread task failed", t);
        }
    }

    /** Reject new work and cancel queued callers during client shutdown. */
    public static synchronized void shutdown() {
        accepting = false;
        for (PendingTask<?> task : QUEUE) task.cancel();
        QUEUE.clear();
        clientThread = null;
    }

    public static final class DispatchException extends RuntimeException {
        public DispatchException(String message) {
            super(message);
        }

        public DispatchException(String message, Throwable cause) {
            super(message, cause);
        }
    }

    private static final class PendingTask<T> {
        private final Callable<T> action;
        private final CompletableFuture<T> future;

        private PendingTask(Callable<T> action, CompletableFuture<T> future) {
            this.action = action;
            this.future = future;
        }

        private void run() {
            if (future != null && future.isDone()) return;
            try {
                T result = action.call();
                if (future != null) future.complete(result);
            } catch (Throwable t) {
                if (future != null) {
                    future.completeExceptionally(t);
                } else {
                    DexLogger.error("Client thread task failed", t);
                }
            }
        }

        private void cancel() {
            if (future != null) future.cancel(false);
        }
    }
}
