package com.smarthome.rules;

import com.smarthome.core.SimulatedClock;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.List;

/**
 * Invoker of the Command pattern: runs commands, keeps the execution log and the undo stack.
 */
public class CommandHistory {

    public enum Status { EXECUTED, FAILED, UNDONE, UNDO_FAILED }

    public record Entry(LocalDateTime time, String source, String description, Status status, String detail) {
        @Override
        public String toString() {
            return String.format("[%s] %-11s %s | %s%s",
                    time.format(DateTimeFormatter.ofPattern("dd/MM HH:mm")), status, source, description,
                    detail == null || detail.isEmpty() ? "" : " (" + detail + ")");
        }
    }

    private record Executed(Command command, String source) { }

    private final SimulatedClock clock;
    private final Deque<Executed> undoStack = new ArrayDeque<>();
    private final List<Entry> log = new ArrayList<>();
    private final List<Runnable> changeListeners = new ArrayList<>();

    public CommandHistory(SimulatedClock clock) {
        this.clock = clock;
    }

    public boolean execute(Command command, String source) {
        try {
            command.execute();
        } catch (RuntimeException e) {
            record(source, command.describe(), Status.FAILED, e.getMessage());
            return false;
        }
        undoStack.push(new Executed(command, source));
        record(source, command.describe(), Status.EXECUTED, "");
        return true;
    }

    /** For actions that could not even be turned into a command (e.g. unknown device). */
    public void logFailure(String source, String description, String reason) {
        record(source, description, Status.FAILED, reason);
    }

    public boolean canUndo() {
        return !undoStack.isEmpty();
    }

    public boolean undoLast() {
        if (undoStack.isEmpty()) {
            return false;
        }
        Executed last = undoStack.pop();
        try {
            last.command().undo();
        } catch (RuntimeException e) {
            record(last.source(), last.command().describe(), Status.UNDO_FAILED, e.getMessage());
            return false;
        }
        record(last.source(), last.command().describe(), Status.UNDONE, "");
        return true;
    }

    public List<Entry> getLog() {
        return Collections.unmodifiableList(log);
    }

    public void addChangeListener(Runnable listener) {
        changeListeners.add(listener);
    }

    private void record(String source, String description, Status status, String detail) {
        log.add(new Entry(clock.now(), source, description, status, detail));
        for (Runnable listener : new ArrayList<>(changeListeners)) {
            listener.run();
        }
    }
}
