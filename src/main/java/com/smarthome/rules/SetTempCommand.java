package com.smarthome.rules;

import com.smarthome.core.Device;
import com.smarthome.devices.Thermostat;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Concrete Command: set a thermostat target (Celsius), remembering the previous target for undo.
 */
public class SetTempCommand implements Command {
    private static final Pattern LEADING_NUMBER = Pattern.compile("^\\s*(-?\\d+(?:\\.\\d+)?)");

    private final Device device;
    private final double celsius;
    private Double previousCelsius;
    private boolean executed;

    public SetTempCommand(Device device, double celsius) {
        this.device = device;
        this.celsius = celsius;
    }

    @Override
    public void execute() {
        previousCelsius = readCurrentTarget();
        executed = true;
        device.applyCommand("SET_TEMP", String.valueOf(celsius));
    }

    @Override
    public void undo() {
        if (!executed) {
            throw new IllegalStateException("Command was never executed");
        }
        if (previousCelsius == null) {
            throw new IllegalStateException("Previous temperature of " + device.getName() + " is unknown");
        }
        device.applyCommand("SET_TEMP", String.valueOf(previousCelsius));
    }

    @Override
    public String describe() {
        return "Set " + device.getName() + " to " + celsius + " C";
    }

    /** Reads the current target from a Thermostat, or from the "22.0 C (AUTO)" summary of a wrapped device. */
    private Double readCurrentTarget() {
        if (device instanceof Thermostat) {
            return ((Thermostat) device).getTargetTemperature();
        }
        String summary = device.getState().getSettingSummary();
        if (summary != null) {
            Matcher m = LEADING_NUMBER.matcher(summary);
            if (m.find()) {
                return Double.parseDouble(m.group(1));
            }
        }
        return null;
    }
}
