package com.smarthome.groups;

import com.smarthome.core.Device;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** Composite that forwards commands to its child components. */
public class DeviceGroup implements DeviceComponent {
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