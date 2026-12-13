# Smart Home Automation & Energy Management System

University Design Patterns course project. Java 17 + Maven + JavaFX 21, using 12 GoF design patterns
distributed across six functional modules.

> The repository contains the shared project scaffold, a working Member 2 device module, and the
> Member 5 monitoring and alerting implementation. Other member modules and screens may still be placeholders.

## Technology Stack

- Java 17
- Maven 3.9+
- JavaFX 21
- JUnit 5 + Mockito

## Base Package

`com.smarthome`

## Package Ownership

| Member | Scope | Packages / Folders |
| --- | --- | --- |
| M1 | Accounts, Households, Roles, GUI shell | `com.smarthome.security`, `com.smarthome.ui` |
| M2 | Devices & Vendor integration | `com.smarthome.devices`, `com.smarthome.devices/vendor_apis` |
| M3 | Rooms, Groups & Scenes | `com.smarthome.groups` |
| M4 | Automation Rules & Schedules | `com.smarthome.rules` |
| M5 | Monitoring, Alerts & Escalation | `com.smarthome.alerts` |
| M6 | Energy Policies & Reports | `com.smarthome.energy` |
| All | JavaFX screens | `com.smarthome.ui` (M1 leads the shell) |

## Folder Layout

```
System Desgin Porject/
├── pom.xml
├── README.md
├── docs/
│   ├── pattern_matrix.md
│   ├── user_guide.md
│   └── uml/                     # per-member UML slices + merged diagram
└── src/
    ├── main/
    │   ├── java/com/smarthome/
    │   │   ├── core/            # shared contracts & simulated clock
    │   │   ├── security/        # M1 - Proxy & Singleton
    │   │   ├── devices/         # M2 - Abstract Factory & Adapter
    │   │   │   └── vendor_apis/ # simulated external vendor APIs
    │   │   ├── groups/          # M3 - Composite & Memento
    │   │   ├── rules/           # M4 - Builder & Command
    │   │   ├── alerts/          # M5 - Observer & Chain of Responsibility
    │   │   ├── energy/          # M6 - Strategy & Decorator
    │   │   └── ui/              # JavaFX screens
    │   └── resources/           # FXML/CSS, JSON/SQLite storage
    └── test/
        └── java/com/smarthome/  # M5 integration tests
```

## Placeholder Files by Package

### `core` (shared contracts & simulated clock)
- `Device.java`
- `DeviceState.java`
- `SensorEvent.java`
- `SimulatedClock.java`

### `security` (M1 - Proxy & Singleton)
- `User.java`
- `Household.java`
- `Role.java`
- `SessionManager.java`
- `DeviceControl.java`
- `RealDevice.java`
- `AccessControlProxy.java`

### `devices` (M2 - Abstract Factory & Adapter)
- `Light.java`
- `Thermostat.java`
- `Plug.java`
- `Sensor.java`
- `DeviceFactory.java`
- `VendorAFactory.java`
- `VendorBFactory.java`
- `VendorALightAdapter.java`
- `VendorBThermostatAdapter.java`
- `vendor_apis/` (empty subfolder for simulated external vendor APIs)

### `groups` (M3 - Composite & Memento)
- `DeviceComponent.java`
- `Room.java`
- `Floor.java`
- `DeviceGroup.java`
- `SceneSnapshot.java`
- `SnapshotHistory.java`

### `rules` (M4 - Builder & Command)
- `AutomationRule.java`
- `RuleBuilder.java`
- `Condition.java`
- `Schedule.java`
- `Action.java`
- `Command.java`
- `SetPowerCommand.java`
- `SetTempCommand.java`
- `CommandHistory.java`
- `RuleEngine.java`
- `ScenarioRunner.java`

### `alerts` (M5 - Observer & Chain of Responsibility)
- `Observer.java`
- `SensorFeed.java`
- `AlertManager.java`
- `Alert.java`
- `AlertSeverity.java`
- `AlertHandler.java`
- `InfoHandler.java`
- `WarningHandler.java`
- `CriticalHandler.java`

### `energy` (M6 - Strategy & Decorator)
- `EnergyPolicy.java`
- `ComfortPolicy.java`
- `EcoPolicy.java`
- `AwayPolicy.java`
- `EnergyManager.java`
- `DeviceDecorator.java`
- `EnergyMeteredDevice.java`
- `LoggedDevice.java`

### `ui` (JavaFX screens)
- `MainAppShell.java`
- `LoginView.java`
- `DevicesView.java`
- `RoomsAndScenesView.java`
- `RulesView.java`
- `DashboardView.java`
- `EnergyReportView.java`

## Notes

- `docs/pattern_matrix.md` and `docs/user_guide.md` are empty placeholders to be filled in.
- `docs/uml/`, `src/main/resources/`, `src/test/java/com/smarthome/`, and
  `src/main/java/com/smarthome/devices/vendor_apis/` contain a `.gitkeep` so the empty
  folders are tracked by Git.
