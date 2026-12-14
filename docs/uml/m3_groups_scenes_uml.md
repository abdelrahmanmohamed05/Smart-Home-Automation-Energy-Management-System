# Member 3 UML Slice — Groups & Scenes

## 1. Composite Pattern (`com.smarthome.groups`)

```mermaid
classDiagram
    class Device {
        <<interface>>
        +applyCommand(command, value) void
    }

    class DeviceComponent {
        <<interface>>
        +applyCommand(command, value) void
    }

    class DeviceLeaf {
        -device: Device
        +applyCommand(command, value) void
    }

    class DeviceGroup {
        -name: String
        -children: List~DeviceComponent~
        +add(component) void
        +remove(component) boolean
        +applyCommand(command, value) void
        +createSnapshot() SceneSnapshot
        +restore(snapshot) void
    }

    class Room
    class Floor

    class SampleHouseFactory {
        +create(devices) DeviceGroup
    }

    class RoomsAndScenesView {
        -house: DeviceGroup
        -applyCommand(command, value) void
    }

    DeviceComponent <|.. DeviceLeaf
    DeviceComponent <|.. DeviceGroup
    DeviceGroup <|-- Room
    DeviceGroup <|-- Floor
    DeviceLeaf --> Device : wraps
    DeviceGroup o--> "0..*" DeviceComponent : children
    SampleHouseFactory ..> DeviceLeaf : wraps existing devices
    SampleHouseFactory ..> Floor : creates
    SampleHouseFactory ..> Room : creates
    RoomsAndScenesView --> DeviceGroup : selects and commands
```

## 2. Memento Pattern (`com.smarthome.groups`)

```mermaid
classDiagram
    class Device {
        <<interface>>
        +applyCommand(command, value) void
    }

    class DeviceGroup {
        +createSnapshot() SceneSnapshot
        +restore(snapshot) void
    }

    class Room
    class Floor

    class SceneSnapshot {
        -deviceStates: List~SavedDeviceState~
    }

    class SavedDeviceState {
        <<record>>
        -device: Device
        -on: boolean
        -connectionStatus: String
        -faultMessage: String
        -settingSummary: String
    }

    class SnapshotHistory {
        -snapshots: Deque~SceneSnapshot~
        +push(snapshot) void
        +pop() SceneSnapshot
        +isEmpty() boolean
    }

    class Scene {
        +goodNight() Scene
        +away() Scene
        +apply(target, history) void
    }

    class RoomsAndScenesView {
        -history: SnapshotHistory
        -undo() void
    }

    DeviceGroup <|-- Room
    DeviceGroup <|-- Floor
    DeviceGroup ..> SceneSnapshot : creates and restores
    SceneSnapshot *-- "0..*" SavedDeviceState : stores
    SavedDeviceState --> Device : retains device reference
    DeviceGroup ..> Device : restores through applyCommand
    SnapshotHistory o--> SceneSnapshot : stores without inspecting
    Scene ..> DeviceGroup : captures target snapshot
    Scene ..> Device : sends scene commands
    Scene ..> SnapshotHistory : pushes before applying
    RoomsAndScenesView ..> Scene : applies selected scene
    RoomsAndScenesView ..> SnapshotHistory : pops on undo
    RoomsAndScenesView ..> DeviceGroup : restores popped snapshot
```
