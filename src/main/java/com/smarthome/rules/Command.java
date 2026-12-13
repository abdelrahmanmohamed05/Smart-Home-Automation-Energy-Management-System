package com.smarthome.rules;

/**
 * Command pattern: a device action wrapped as an object so it can be logged and undone.
 */
public interface Command {
    void execute();

    /** Restores the state the device had before execute(). */
    void undo();

    String describe();
}
