# Member 6 — Energy UML

```mermaid
classDiagram
    EnergyPolicy <|.. ComfortPolicy
    EnergyPolicy <|.. EcoPolicy
    EnergyPolicy <|.. AwayPolicy
    EnergyManager o--> EnergyPolicy
    EnergyManager o--> Device
    Device <|.. DeviceDecorator
    DeviceDecorator o--> Device
    DeviceDecorator <|-- EnergyMeteredDevice
    DeviceDecorator <|-- LoggedDevice
    EnergyReportView --> EnergyManager
```
