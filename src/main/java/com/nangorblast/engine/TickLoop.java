package com.nangorblast.engine;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Objects;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.DoubleConsumer;

/**
 * Body of one named engine thread: call {@code step} about every {@code periodMillis}, passing the real
 * time that passed since the previous call (dt in seconds). The step itself decides whether to use dt;
 * a paused game ignores it, so pausing freezes every timer (F09.5).
 *
 * <p>A {@link RuntimeException} in a step is logged with the thread name and stops the whole game via
 * {@code onCrash}, so one broken system cannot leave the other threads running alone.
 */
final class TickLoop implements Runnable {

    private static final Logger log = LoggerFactory.getLogger(TickLoop.class);

    private final long periodMillis;
    private final AtomicBoolean running;
    private final DoubleConsumer step;
    private final Runnable onCrash;

    TickLoop(long periodMillis, AtomicBoolean running, DoubleConsumer step, Runnable onCrash) {
        this.periodMillis = periodMillis;
        this.running = Objects.requireNonNull(running, "running");
        this.step = Objects.requireNonNull(step, "step");
        this.onCrash = Objects.requireNonNull(onCrash, "onCrash");
    }

    @Override
    public void run() {
        log.info("Thread started");
        long previous = System.nanoTime();
        try {
            while (running.get()) {
                long now = System.nanoTime();
                double deltaSeconds = (now - previous) / 1_000_000_000.0;
                previous = now;
                step.accept(deltaSeconds);
                long spentMillis = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - now);
                Thread.sleep(Math.max(1, periodMillis - spentMillis));
            }
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
        } catch (RuntimeException crash) {
            log.error("Thread crashed, stopping the game", crash);
            onCrash.run();
        }
        log.info("Thread stopped");
    }
}
