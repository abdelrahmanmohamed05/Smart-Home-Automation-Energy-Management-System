package com.smarthome.rules;

import com.smarthome.core.Device;

/**
 * Concrete Command: turn a device on or off, remembering the previous power state for undo.
 */
public class SetPowerCommand implements Command {
    private final Device device;
    private final boolean turnOn;
    private Boolean previousOn;

    public SetPowerCommand(Device device, boolean turnOn) {
        this.device = device;
        this.turnOn = turnOn;
    }

    @Override
    public void execute() {
        previousOn = device.getState().isOn();
        device.applyCommand(turnOn ? "TURN_ON" : "TURN_OFF", "");
    }

    @Override
    public void undo() {
        if (previousOn == null) {
            throw new IllegalStateException("Command was never executed");
        }
        device.applyCommand(previousOn ? "TURN_ON" : "TURN_OFF", "");
    }

    @Override
    public String describe() {
        return (turnOn ? "Turn ON " : "Turn OFF ") + device.getName();
    }
}
