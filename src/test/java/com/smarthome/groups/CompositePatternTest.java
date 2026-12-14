package com.smarthome.groups;

import com.smarthome.core.Device;
import com.smarthome.core.DeviceState;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CompositePatternTest {

    @Test
    void floorForwardsCommandToDevicesInRoomsAndNestedGroups() {
        FakeDevice light = new FakeDevice("Hall Light");
        FakeDevice plug = new FakeDevice("Desk Plug");
        FakeDevice thermostat = new FakeDevice("Office Thermostat");

        Room hall = new Room("Hall");
        hall.add(new DeviceLeaf(light));
        DeviceGroup sockets = new DeviceGroup("Sockets");
        sockets.add(new DeviceLeaf(plug));
        hall.add(sockets);

        Room office = new Room("Office");
        office.add(new DeviceLeaf(thermostat));

        Floor floor = new Floor("First Floor");
        floor.add(hall);
        floor.add(office);
        floor.applyCommand("TURN_ON", "");

        assertEquals(List.of("TURN_ON", "TURN_ON", "TURN_ON"),
                List.of(light.lastCommand, plug.lastCommand, thermostat.lastCommand));
        assertEquals(List.of(light, plug, thermostat), floor.getDevices());
    }

    @Test
    void nestedGroupsForwardCommandsAndAllowLeafUseDirectly() {
        FakeDevice sensor = new FakeDevice("Temperature Sensor");
        DeviceGroup inner = new DeviceGroup("Inner");
        inner.add(new DeviceLeaf(sensor));
        DeviceGroup outer = new DeviceGroup("Outer");
        outer.add(inner);

        outer.applyCommand("SET_VALUE", "21.5");

        assertEquals("SET_VALUE", sensor.lastCommand);
        assertEquals("21.5", sensor.lastValue);

        DeviceLeaf leaf = new DeviceLeaf(sensor);
        leaf.applyCommand("CLEAR_FAULT", "");
        assertEquals("CLEAR_FAULT", sensor.lastCommand);
    }

    private static final class FakeDevice implements Device {
        private final String name;
        private String lastCommand;
        private String lastValue;

        private FakeDevice(String name) {
            this.name = name;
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
            return "Fake";
        }

        @Override
        public String getStatus() {
            return name;
        }

        @Override
        public DeviceState getState() {
            return new DeviceState(false, "ONLINE", "None", "");
        }

        @Override
        public void applyCommand(String command, String value) {
            lastCommand = command;
            lastValue = value;
        }
    }
}
