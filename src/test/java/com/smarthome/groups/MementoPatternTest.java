package com.smarthome.groups;

import com.smarthome.core.Device;
import com.smarthome.core.DeviceState;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Locale;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MementoPatternTest {

    @Test
    void sceneCanBeUndoneToRestoreEachDevicesExposedState() {
        FakeDevice light = new FakeDevice(
                "Light", "Hall Light", true, "OFFLINE", "Bulb fault", "Brightness: 37%");
        FakeDevice plug = new FakeDevice(
                "Plug", "Desk Plug", false, "ONLINE", "None", "Load: 12.3 W");
        FakeDevice sensor = new FakeDevice(
                "Sensor", "Temperature", true, "OFFLINE", "None", "Temperature: 19.8");
        FakeDevice thermostat = new FakeDevice(
                "Thermostat", "Hall Thermostat", true, "ONLINE", "None", "22.0 C (AUTO)");
        Room room = roomWith(light, plug, sensor, thermostat);
        List<DeviceState> previousStates = room.getDevices().stream()
                .map(Device::getState)
                .map(MementoPatternTest::copy)
                .toList();
        SnapshotHistory history = new SnapshotHistory();

        Scene.away().apply(room, history);
        room.restore(history.pop());

        assertStatesEqual(previousStates, room.getDevices());
    }

    @Test
    void historyRestoresSnapshotsInLastInFirstOutOrder() {
        FakeDevice light = new FakeDevice(
                "Light", "Bedside Light", true, "ONLINE", "None", "Brightness: 40%");
        Room room = roomWith(light);
        SnapshotHistory history = new SnapshotHistory();

        history.push(room.createSnapshot());
        light.applyCommand("TURN_OFF", "");
        history.push(room.createSnapshot());
        light.applyCommand("SET_BRIGHTNESS", "8");

        room.restore(history.pop());
        assertEquals(false, light.getState().isOn());
        assertEquals("Brightness: 40%", light.getState().getSettingSummary());

        room.restore(history.pop());
        assertEquals(true, light.getState().isOn());
        assertEquals("Brightness: 40%", light.getState().getSettingSummary());
    }

    @Test
    void goodNightAndAwayApplyTheirExpectedCommands() {
        FakeDevice light = new FakeDevice(
                "Light", "Living Room Light", true, "ONLINE", "None", "Brightness: 80%");
        FakeDevice plug = new FakeDevice(
                "Plug", "TV Plug", true, "ONLINE", "None", "Load: 45.0 W");
        FakeDevice sensor = new FakeDevice(
                "Sensor", "Motion Sensor", true, "ONLINE", "None", "Motion: 1.0");
        FakeDevice thermostat = new FakeDevice(
                "Thermostat", "Living Room Thermostat", true, "ONLINE", "None", "22.0 C (AUTO)");
        Room room = roomWith(light, plug, sensor, thermostat);
        SnapshotHistory history = new SnapshotHistory();

        Scene.goodNight().apply(room, history);

        assertEquals(false, light.getState().isOn());
        assertEquals("18.0 C (AUTO)", thermostat.getState().getSettingSummary());
        assertEquals(true, plug.getState().isOn());
        assertEquals(true, sensor.getState().isOn());

        Scene.away().apply(room, history);

        assertEquals(false, light.getState().isOn());
        assertEquals(false, plug.getState().isOn());
        assertEquals(false, thermostat.getState().isOn());
        assertEquals(true, sensor.getState().isOn());
    }

    private static Room roomWith(FakeDevice... devices) {
        Room room = new Room("Test Room");
        for (FakeDevice device : devices) {
            room.add(new DeviceLeaf(device));
        }
        return room;
    }

    private static DeviceState copy(DeviceState state) {
        return new DeviceState(
                state.isOn(),
                state.getConnectionStatus(),
                state.getFaultMessage(),
                state.getSettingSummary());
    }

    private static void assertStatesEqual(List<DeviceState> expected, List<Device> devices) {
        assertEquals(expected.size(), devices.size());
        for (int i = 0; i < expected.size(); i++) {
            DeviceState expectedState = expected.get(i);
            DeviceState actualState = devices.get(i).getState();
            assertEquals(expectedState.isOn(), actualState.isOn());
            assertEquals(expectedState.getConnectionStatus(), actualState.getConnectionStatus());
            assertEquals(expectedState.getFaultMessage(), actualState.getFaultMessage());
            assertEquals(expectedState.getSettingSummary(), actualState.getSettingSummary());
        }
    }

    private static final class FakeDevice implements Device {
        private final String type;
        private final String name;
        private boolean on;
        private String connectionStatus;
        private String faultMessage;
        private String settingSummary;

        private FakeDevice(
                String type,
                String name,
                boolean on,
                String connectionStatus,
                String faultMessage,
                String settingSummary) {
            this.type = type;
            this.name = name;
            this.on = on;
            this.connectionStatus = connectionStatus;
            this.faultMessage = faultMessage;
            this.settingSummary = settingSummary;
        }

        @Override
        public String getId() {
            return name;
        }

        @Override
        public String getName() {
            return name;
        }

        @Override
        public String getType() {
            return type;
        }

        @Override
        public String getStatus() {
            return name;
        }

        @Override
        public DeviceState getState() {
            return new DeviceState(on, connectionStatus, faultMessage, settingSummary);
        }

        @Override
        public void applyCommand(String command, String value) {
            switch (command) {
                case "TURN_ON":
                    on = true;
                    if ("Plug".equals(type) && settingSummary.equals("Load: 0.0 W")) {
                        settingSummary = "Load: 45.0 W";
                    }
                    break;
                case "TURN_OFF":
                    on = false;
                    if ("Plug".equals(type)) {
                        settingSummary = "Load: 0.0 W";
                    }
                    break;
                case "SET_ONLINE":
                    connectionStatus = "ONLINE";
                    break;
                case "SET_OFFLINE":
                    connectionStatus = "OFFLINE";
                    break;
                case "SIMULATE_FAULT":
                    faultMessage = value;
                    break;
                case "CLEAR_FAULT":
                    faultMessage = "None";
                    break;
                case "SET_BRIGHTNESS":
                    settingSummary = "Brightness: " + value + "%";
                    break;
                case "SET_LOAD":
                    settingSummary = String.format(Locale.ROOT, "Load: %.1f W", Double.parseDouble(value));
                    break;
                case "SET_VALUE":
                    settingSummary = settingSummary.substring(0, settingSummary.indexOf(':') + 1)
                            + " " + Double.parseDouble(value);
                    break;
                case "SET_TEMP":
                    settingSummary = String.format(
                            Locale.ROOT,
                            "%.1f C (%s)",
                            Double.parseDouble(value),
                            settingSummary.substring(settingSummary.indexOf('(') + 1,
                                    settingSummary.indexOf(')')));
                    break;
                case "SET_MODE":
                    String temperature = settingSummary.substring(0, settingSummary.indexOf('(')).trim();
                    settingSummary = temperature + " (" + value + ")";
                    break;
                default:
                    throw new IllegalArgumentException("Unexpected command: " + command);
            }
        }
    }
}
