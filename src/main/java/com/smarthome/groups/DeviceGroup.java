package com.smarthome.groups;

import com.smarthome.core.Device;
import com.smarthome.core.DeviceState;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Composite that forwards commands to its child components. */
public class DeviceGroup implements DeviceComponent {
    private static final Pattern LIGHT_SETTING =
            Pattern.compile("^\\s*Brightness:\\s*(\\d+)\\s*%\\s*$", Pattern.CASE_INSENSITIVE);
    private static final Pattern PLUG_SETTING =
            Pattern.compile("^\\s*Load:\\s*([-+]?(?:\\d+(?:\\.\\d*)?|\\.\\d+))\\s*W\\s*$",
                    Pattern.CASE_INSENSITIVE);
    private static final Pattern SENSOR_SETTING =
            Pattern.compile("^\\s*[^:]+:\\s*([-+]?(?:\\d+(?:\\.\\d*)?|\\.\\d+))\\s*$");
    private static final Pattern THERMOSTAT_SETTING =
            Pattern.compile("^\\s*([-+]?(?:\\d+(?:\\.\\d*)?|\\.\\d+))\\s*C\\s*\\(([^()]*)\\)\\s*$",
                    Pattern.CASE_INSENSITIVE);

    private final String name;
    private final List<DeviceComponent> children = new ArrayList<>();

    public DeviceGroup(String name) {
        this.name = Objects.requireNonNull(name, "name");
    }

    @Override
    public String getName() {
        return name;
    }

    public void add(DeviceComponent component) {
        Objects.requireNonNull(component, "component");
        if (component == this
                || (component instanceof DeviceGroup group && group.contains(this))) {
            throw new IllegalArgumentException("A device group cannot contain itself");
        }
        children.add(component);
    }

    public boolean remove(DeviceComponent component) {
        return children.remove(component);
    }

    public List<DeviceComponent> getChildren() {
        return List.copyOf(children);
    }

    @Override
    public void applyCommand(String command, String value) {
        for (DeviceComponent child : children) {
            child.applyCommand(command, value);
        }
    }

    @Override
    public List<Device> getDevices() {
        List<Device> devices = new ArrayList<>();
        for (DeviceComponent child : children) {
            devices.addAll(child.getDevices());
        }
        return List.copyOf(devices);
    }

    public SceneSnapshot createSnapshot() {
        List<SceneSnapshot.SavedDeviceState> savedStates = new ArrayList<>();
        for (Device device : getDevices()) {
            DeviceState state = Objects.requireNonNull(device.getState(), "device state");
            savedStates.add(new SceneSnapshot.SavedDeviceState(
                    device,
                    state.isOn(),
                    state.getConnectionStatus(),
                    state.getFaultMessage(),
                    state.getSettingSummary()));
        }
        return new SceneSnapshot(savedStates);
    }

    public void restore(SceneSnapshot snapshot) {
        Objects.requireNonNull(snapshot, "snapshot");
        for (SceneSnapshot.SavedDeviceState savedState : snapshot.deviceStates()) {
            restoreDevice(savedState);
        }
    }

    private static void restoreDevice(SceneSnapshot.SavedDeviceState savedState) {
        Device device = savedState.device();
        String type = Objects.requireNonNull(device.getType(), "device type")
                .trim()
                .toUpperCase(Locale.ROOT);

        if ("THERMOSTAT".equals(type)) {
            restoreSetting(device, type, savedState.settingSummary());
            restorePower(device, savedState.on());
        } else if ("PLUG".equals(type)) {
            restorePower(device, savedState.on());
            restoreSetting(device, type, savedState.settingSummary());
        } else {
            restoreSetting(device, type, savedState.settingSummary());
            restorePower(device, savedState.on());
        }

        String connectionStatus = savedState.connectionStatus();
        if ("ONLINE".equalsIgnoreCase(connectionStatus)) {
            device.applyCommand("SET_ONLINE", "");
        } else if ("OFFLINE".equalsIgnoreCase(connectionStatus)) {
            device.applyCommand("SET_OFFLINE", "");
        } else {
            throw new IllegalStateException("Unsupported connection status: " + connectionStatus);
        }

        String faultMessage = savedState.faultMessage();
        if (faultMessage == null || faultMessage.isBlank() || "None".equalsIgnoreCase(faultMessage)) {
            device.applyCommand("CLEAR_FAULT", "");
        } else {
            device.applyCommand("SIMULATE_FAULT", faultMessage);
        }
    }

    private static void restorePower(Device device, boolean on) {
        device.applyCommand(on ? "TURN_ON" : "TURN_OFF", "");
    }

    private static void restoreSetting(Device device, String type, String summary) {
        if (summary == null) {
            throw new IllegalStateException("Missing setting summary for " + device.getName());
        }
        switch (type) {
            case "LIGHT":
                device.applyCommand("SET_BRIGHTNESS", capture(LIGHT_SETTING, summary, device));
                break;
            case "PLUG":
                device.applyCommand("SET_LOAD", capture(PLUG_SETTING, summary, device));
                break;
            case "SENSOR":
                device.applyCommand("SET_VALUE", capture(SENSOR_SETTING, summary, device));
                break;
            case "THERMOSTAT":
                Matcher thermostat = THERMOSTAT_SETTING.matcher(summary);
                if (!thermostat.matches() || thermostat.group(2).isBlank()) {
                    throw unsupportedSetting(device, summary);
                }
                device.applyCommand("SET_TEMP", thermostat.group(1));
                device.applyCommand("SET_MODE", thermostat.group(2));
                break;
            default:
                throw new IllegalStateException("Unsupported device type: " + device.getType());
        }
    }

    private static String capture(Pattern pattern, String summary, Device device) {
        Matcher matcher = pattern.matcher(summary);
        if (!matcher.matches()) {
            throw unsupportedSetting(device, summary);
        }
        return matcher.group(1);
    }

    private static IllegalStateException unsupportedSetting(Device device, String summary) {
        return new IllegalStateException(
                "Cannot restore setting for " + device.getName() + ": " + summary);
    }

    private boolean contains(DeviceComponent component) {
        if (this == component) {
            return true;
        }
        for (DeviceComponent child : children) {
            if (child == component
                    || (child instanceof DeviceGroup group && group.contains(component))) {
                return true;
            }
        }
        return false;
    }
}