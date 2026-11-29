package nangor_blast.game.system;

import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

public class game_timer {

    private static final int INITIAL_TIME = 300;

    private final AtomicInteger remaining_time = new AtomicInteger(INITIAL_TIME);
    private ScheduledExecutorService timer;

    public void start() {

        if (timer != null && !timer.isShutdown()) {
            return;
        }

        timer = Executors.newSingleThreadScheduledExecutor();

        timer.scheduleAtFixedRate(() -> {
            if (remaining_time.decrementAndGet() <= 0) {
                remaining_time.set(0);
                stop();
            }
        }, 1, 1, TimeUnit.SECONDS);
    }

    public void stop() {
        if (timer != null) {
            timer.shutdownNow();
            timer = null;
        }
    }

    public void reset() {
        stop();
        remaining_time.set(INITIAL_TIME);
    }

    public int get_remaining_time() {
        return remaining_time.get();
    }

    public boolean is_time_up() {
        return remaining_time.get() <= 0;
    }
}