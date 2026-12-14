package com.smarthome.groups;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Objects;

/** Caretaker that stores snapshots in undo order. */
public class SnapshotHistory {
    private final Deque<SceneSnapshot> snapshots = new ArrayDeque<>();

    public void push(SceneSnapshot snapshot) {
        snapshots.addLast(Objects.requireNonNull(snapshot, "snapshot"));
    }

    public SceneSnapshot pop() {
        return snapshots.removeLast();
    }

    public boolean isEmpty() {
        return snapshots.isEmpty();
    }
}