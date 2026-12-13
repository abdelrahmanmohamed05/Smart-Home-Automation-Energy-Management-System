# Member 5 UML Slice — Monitoring, Alerts & Escalation

## Observer Pattern (`com.smarthome.alerts`)

```mermaid
classDiagram
    class SensorFeed {
        -observers: List~Observer~
        +subscribe(observer) void
        +unsubscribe(observer) void
        +publish(sensor) SensorEvent
    }

    class Observer {
        <<interface>>
        +update(event) void
    }

    class SensorEvent {
        -sensorId: String
        -sensorName: String
        -sensorKind: String
        -value: double
        -capturedAt: Instant
    }

    class DashboardView
    class AlertManager
    SensorFeed o--> Observer : notifies
    Observer <|.. DashboardView
    Observer <|.. AlertManager
    SensorFeed ..> SensorEvent : publishes
    Observer ..> SensorEvent : receives
```

## Chain of Responsibility Pattern (`com.smarthome.alerts`)

```mermaid
classDiagram
    class Alert {
        -event: SensorEvent
        -severity: AlertSeverity
        -message: String
        -recipient: String
    }

    class AlertHandler {
        <<abstract>>
        -next: AlertHandler
        +setNext(next) AlertHandler
        +handle(alert) void
        #canHandle(alert) boolean
    }

    class InfoHandler
    class WarningHandler
    class CriticalHandler
    class AlertManager {
        +update(event) void
    }

    AlertManager ..> Alert : creates and submits
    AlertHandler <|-- InfoHandler
    AlertHandler <|-- WarningHandler
    AlertHandler <|-- CriticalHandler
    AlertHandler --> AlertHandler : next
    AlertHandler ..> Alert : routes
```
