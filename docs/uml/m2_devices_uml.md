# Member 2 UML Slice — Devices & Vendor Integration

## 1. Abstract Factory Pattern (`com.smarthome.devices`)

```mermaid
classDiagram
    class Device {
        <<interface>>
        +getId() String
        +getName() String
        +getType() String
        +getStatus() String
        +getState() DeviceState
        +applyCommand(command, value) void
    }

    class Light {
        <<interface>>
        +turnOn() void
        +turnOff() void
        +setBrightness(brightness) void
        +getBrightness() int
    }

    class Thermostat {
        <<interface>>
        +setTargetTemperature(celsius) void
        +getTargetTemperature() double
        +setMode(mode) void
        +getMode() String
    }

    class Plug {
        <<interface>>
        +turnOn() void
        +turnOff() void
        +getPowerWatts() double
        +setPowerWatts(watts) void
    }

    class Sensor {
        <<interface>>
        +getSensorKind() String
        +readValue() double
        +setSimulatedValue(value) void
    }

    Device <|-- Light
    Device <|-- Thermostat
    Device <|-- Plug
    Device <|-- Sensor

    class DeviceFactory {
        <<interface>>
        +getVendorName() String
        +createLight(id, name) Light
        +createThermostat(id, name) Thermostat
        +createPlug(id, name) Plug
        +createSensor(id, name) Sensor
    }

    class VendorAFactory
    class VendorBFactory

    DeviceFactory <|.. VendorAFactory
    DeviceFactory <|.. VendorBFactory

    VendorAFactory ..> VendorALightAdapter : creates
    VendorAFactory ..> VendorAThermostat : creates
    VendorAFactory ..> VendorAPlug : creates
    VendorAFactory ..> VendorASensor : creates

    VendorBFactory ..> VendorBLight : creates
    VendorBFactory ..> VendorBThermostatAdapter : creates
    VendorBFactory ..> VendorBPlug : creates
    VendorBFactory ..> VendorBSensor : creates

    Light <|.. VendorALightAdapter
    Light <|.. VendorBLight
    Thermostat <|.. VendorAThermostat
    Thermostat <|.. VendorBThermostatAdapter
    Plug <|.. VendorAPlug
    Plug <|.. VendorBPlug
    Sensor <|.. VendorASensor
    Sensor <|.. VendorBSensor
```

## 2. Adapter Pattern (`com.smarthome.devices` & `vendor_apis`)

```mermaid
classDiagram
    class DeviceCatalog {
        +registerUsingFactory(factory, deviceType, name) Device
        +getAllDevices() List~Device~
    }

    class Device {
        <<interface>>
        +getStatus() String
        +getState() DeviceState
        +applyCommand(command, value) void
    }

    class Light {
        <<interface>>
        +turnOn() void
        +turnOff() void
        +setBrightness(brightness) void
    }

    class Thermostat {
        <<interface>>
        +setTargetTemperature(celsius) void
        +setMode(mode) void
    }

    class VendorALightAdapter {
        -api: VendorALightAPI
        +turnOn() void
        +setBrightness(brightness) void
    }

    class VendorALightAPI {
        +switchPower(bit) void
        +setLumens(lumens) void
        +getLumens() int
    }

    class VendorBThermostatAdapter {
        -api: VendorBThermostatAPI
        +setTargetTemperature(celsius) void
        +setMode(mode) void
    }

    class VendorBThermostatAPI {
        +updateTargetFahrenheit(fahrenheit) void
        +setHvacModeCode(code) void
        +readTargetFahrenheit() double
    }

    DeviceCatalog --> Device
    Device <|-- Light
    Device <|-- Thermostat
    Light <|.. VendorALightAdapter
    Thermostat <|.. VendorBThermostatAdapter
    VendorALightAdapter --> VendorALightAPI : adapts
    VendorBThermostatAdapter --> VendorBThermostatAPI : adapts
```
