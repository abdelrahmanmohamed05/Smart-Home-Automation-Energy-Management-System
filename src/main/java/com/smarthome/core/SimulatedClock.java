package com.smarthome.core;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * Shared simulated clock. Time only moves when someone calls advance*, one minute at a time,
 * so schedules fire exactly once and demos can be sped up.
 */
public class SimulatedClock {
    private LocalDateTime now;
    private final List<Consumer<LocalDateTime>> tickListeners = new ArrayList<>();

    public SimulatedClock() {
        this(LocalDateTime.of(2026, 12, 14, 8, 0));
    }

    public SimulatedClock(LocalDateTime start) {
        this.now = start;
    }

    public LocalDateTime now() {
        return now;
    }

    /** Jump to a time without firing listeners (use to set up a scenario). */
    public void setTime(LocalDateTime time) {
        this.now = time;
    }

    public void addTickListener(Consumer<LocalDateTime> listener) {
        tickListeners.add(listener);
    }

    /** Moves forward minute by minute and notifies listeners after each minute. */
    public void advanceMinutes(long minutes) {
        for (long i = 0; i < minutes; i++) {
            now = now.plusMinutes(1);
            for (Consumer<LocalDateTime> listener : new ArrayList<>(tickListeners)) {
                listener.accept(now);
            }
        }
    }
}
