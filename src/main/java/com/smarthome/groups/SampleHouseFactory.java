package com.smarthome.groups;

import com.smarthome.core.Device;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

/** Builds a sample floor and room hierarchy around existing devices. */
public final class SampleHouseFactory {
    private SampleHouseFactory() {
    }

    public static DeviceGroup create(List<Device> devices) {
        Objects.requireNonNull(devices, "devices");

        DeviceGroup home = new DeviceGroup("Home");
        Floor groundFloor = new Floor("Ground Floor");
        Floor upperFloor = new Floor("Upper Floor");
        Room livingRoom = new Room("Living Room");
        Room kitchen = new Room("Kitchen");
        Room bedroom = new Room("Bedroom");
        DeviceGroup livingRoomControls = new DeviceGroup("Living Room Controls");

        livingRoom.add(livingRoomControls);
        groundFloor.add(livingRoom);
        groundFloor.add(kitchen);
        upperFloor.add(bedroom);
        home.add(groundFloor);
        home.add(upperFloor);

        int otherDeviceIndex = 0;
        List<Room> otherRooms = List.of(kitchen, bedroom);
        for (Device device : devices) {
            Objects.requireNonNull(device, "device");
            String type = Objects.requireNonNull(device.getType(), "device type")
                    .trim()
                    .toUpperCase(Locale.ROOT);
            DeviceLeaf leaf = new DeviceLeaf(device);
            switch (type) {
                case "LIGHT":
                case "THERMOSTAT":
                    livingRoomControls.add(leaf);
                    break;
                case "SENSOR":
                    kitchen.add(leaf);
                    break;
                case "PLUG":
                    bedroom.add(leaf);
                    break;
                default:
                    otherRooms.get(otherDeviceIndex++ % otherRooms.size()).add(leaf);
                    break;
            }
        }
        return home;
    }
}
