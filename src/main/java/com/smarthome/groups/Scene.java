package com.smarthome.groups;

import com.smarthome.core.Device;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/** Reusable command set that saves the previous composite state before applying. */
public final class Scene {
    private static final Command TURN_OFF = new Command("TURN_OFF", "");

    private final String name;
    private final Map<String, Command> commandsByType;
    private final Command defaultCommand;
    private final Set<String> excludedTypes;

    private Scene(
            String name,
            Map<String, Command> commandsByType,
            Command defaultCommand,
            Set<String> excludedTypes) {
        this.name = Objects.requireNonNull(name, "name");
        this.commandsByType = Map.copyOf(commandsByType);
        this.defaultCommand = defaultCommand;
        this.excludedTypes = Set.copyOf(excludedTypes);
    }

    public static Scene goodNight() {
        return new Scene(
                "Good Night",
                Map.of(
                        "LIGHT", TURN_OFF,
                        "THERMOSTAT", new Command("SET_TEMP", "18.0")),
                null,
                Set.of());
    }

    public static Scene away() {
        return new Scene("Away", Map.of(), TURN_OFF, Set.of("SENSOR"));
    }

    public String getName() {
        return name;
    }

    public void apply(DeviceGroup target, SnapshotHistory history) {
        Objects.requireNonNull(target, "target");
        Objects.requireNonNull(history, "history");
        history.push(target.createSnapshot());

        for (Device device : target.getDevices()) {
            String type = Objects.requireNonNull(device.getType(), "device type")
                    .trim()
                    .toUpperCase(java.util.Locale.ROOT);
            if (excludedTypes.contains(type)) {
                continue;
            }
            Command command = commandsByType.getOrDefault(type, defaultCommand);
            if (command != null) {
                device.applyCommand(command.name(), command.value());
            }
        }
    }

    private record Command(String name, String value) {
    }
}
