# Member 4 UML Slice — Automation Rules & Schedules

## 1. Builder Pattern (`com.smarthome.rules`)

```mermaid
classDiagram
    class RuleBuilder {
        -name String
        -condition Condition
        -schedule Schedule
        -actions List~Action~
        -cooldownMinutes int
        -enabled boolean
        +whenSensor(sensorId, operator, threshold) RuleBuilder
        +atTime(time, days...) RuleBuilder
        +thenTurnOn(deviceId) RuleBuilder
        +thenTurnOff(deviceId) RuleBuilder
        +thenSetTemperature(deviceId, celsius) RuleBuilder
        +then(action) RuleBuilder
        +cooldownMinutes(minutes) RuleBuilder
        +enabled(flag) RuleBuilder
        +build() AutomationRule
    }

    class AutomationRule {
        -id String
        -name String
        -enabled boolean
        -cooldownMinutes int
        -lastFired LocalDateTime
        -fireCount int
        +describe() String
    }

    class Condition {
        -sensorId String
        -operator Operator
        -threshold double
        +matches(event) boolean
        +isMetBy(value) boolean
    }

    class Schedule {
        -time LocalTime
        -days Set~DayOfWeek~
        +isDueAt(moment) boolean
    }

    class Action {
        -deviceId String
        -command String
        -value String
        +toCommand(device) Command
    }

    RuleBuilder ..> AutomationRule : builds
    AutomationRule o-- "0..1" Condition
    AutomationRule o-- "0..1" Schedule
    AutomationRule o-- "1..*" Action
```

## 2. Command Pattern (`com.smarthome.rules`)

```mermaid
classDiagram
    class Command {
        <<interface>>
        +execute() void
        +undo() void
        +describe() String
    }

    class SetPowerCommand {
        -device Device
        -turnOn boolean
        -previousOn Boolean
    }

    class SetTempCommand {
        -device Device
        -celsius double
        -previousCelsius Double
    }

    class CommandHistory {
        <<Invoker>>
        +execute(command, source) boolean
        +undoLast() boolean
        +getLog() List~Entry~
    }

    class RuleEngine {
        <<Client>>
        +addRule(rule) void
        +onSensorEvent(event) void
        +runNow(ruleId) void
    }

    class Device {
        <<interface, Receiver>>
        +applyCommand(command, value) void
    }

    class Observer {
        <<interface, M5>>
        +update(event) void
    }

    class SimulatedClock {
        +advanceMinutes(n) void
        +addTickListener(listener) void
    }

    Command <|.. SetPowerCommand
    Command <|.. SetTempCommand
    SetPowerCommand --> Device : receiver
    SetTempCommand --> Device : receiver
    CommandHistory o-- Command : undo stack
    RuleEngine --> CommandHistory : executes through
    RuleEngine ..> Action : Action.toCommand()
    RuleEngine ..> AutomationRule
    RuleEngine ..> SimulatedClock : tick listener
    Observer <|.. RuleEngine : subscribes to M5 SensorFeed
```
