package dev.atomvyn.atomplus.client.perf;

//? if >= 1.21.1 {
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public final class BackgroundCleanup {
    private static final ExecutorService EXECUTOR = Executors.newSingleThreadExecutor(task -> {
        Thread thread = new Thread(task, "AtomPlus background cleanup");
        thread.setDaemon(true);
        return thread;
    });

    private BackgroundCleanup() {
    }

    public static void run(Runnable task) {
        EXECUTOR.execute(task);
    }
}
//?}
