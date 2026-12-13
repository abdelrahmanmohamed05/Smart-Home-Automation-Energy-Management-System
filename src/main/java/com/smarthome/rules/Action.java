package com.smarthome.rules;

import com.smarthome.core.Device;

/**
 * Plain description of "what a rule does": a device id, a command and an optional value.
 * It is validated when created and turned into a Command object when the rule fires.
 */
public class Action {
    public static final String TURN_ON = "TURN_ON";
    public static final String TURN_OFF = "TURN_OFF";
    public static final String SET_TEMP = "SET_TEMP";

    private final String deviceId;
    private final String command;
    private final String value;

    public Action(String deviceId, String command, String value) {
        if (deviceId == null || deviceId.isBlank()) {
            throw new IllegalArgumentException("Action needs a device id");
        }
        if (command == null) {
            throw new IllegalArgumentException("Action needs a command");
        }
        this.deviceId = deviceId.trim();
        switch (command.trim().toUpperCase()) {
            case "TURN_ON":
            case "ON":
                this.command = TURN_ON;
                this.value = "";
                break;
            case "TURN_OFF":
            case "OFF":
                this.command = TURN_OFF;
                this.value = "";
                break;
            case "SET_TEMP":
            case "TEMP":
                this.command = SET_TEMP;
                try {
                    this.value = String.valueOf(Double.parseDouble(value.trim()));
                } catch (Exception e) {
                    throw new IllegalArgumentException("SET_TEMP needs a numeric value in Celsius");
                }
                break;
            default:
                throw new IllegalArgumentException("Unsupported rule command: " + command);
        }
    }

    public static Action turnOn(String deviceId) {
        return new Action(deviceId, TURN_ON, "");
    }

    public static Action turnOff(String deviceId) {
        return new Action(deviceId, TURN_OFF, "");
    }

    public static Action setTemp(String deviceId, double celsius) {
        return new Action(deviceId, SET_TEMP, String.valueOf(celsius));
    }

    public String getDeviceId() {
        return deviceId;
    }

    public String getCommand() {
        return command;
    }

    public String getValue() {
        return value;
    }

    /** Creates the Command object that performs this action on the given device. */
    public Command toCommand(Device device) {
        switch (command) {
            case TURN_ON:  return new SetPowerCommand(device, true);
            case TURN_OFF: return new SetPowerCommand(device, false);
            default:       return new SetTempCommand(device, Double.parseDouble(value));
        }
    }

    public String describe() {
        return command + (value.isEmpty() ? "" : " " + value) + " on " + deviceId;
    }

    @Override
    public String toString() {
        return describe();
    }
}
