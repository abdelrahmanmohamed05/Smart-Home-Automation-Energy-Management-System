# Member 1 UML Slice — Accounts, Households, Roles & Security

## 1. Singleton Pattern (`com.smarthome.security`)

```mermaid
classDiagram
    class SessionManager {
        -instance: SessionManager$
        -currentUser: User
        -currentHousehold: Household
        -SessionManager()
        +getInstance()$ SessionManager
        +setCurrentHousehold(household) void
        +getCurrentHousehold() Household
        +login(user) void
        +login(username, password) boolean
        +logout() void
        +getCurrentUser() User
        +isLoggedIn() boolean
    }

    class Household {
        -name: String
        -users: List~User~
        +Household(name)
        +getName() String
        +setName(name) void
        +getUsers() List~User~
        +addUser(user) void
        +removeUser(user) void
        +findUser(username) User
    }

    class User {
        -username: String
        -password: String
        -role: Role
        +User(username, password, role)
        +getUsername() String
        +getPassword() String
        +getRole() Role
        +setRole(role) void
    }

    class Role {
        <<enumeration>>
        ADMIN
        MEMBER
        GUEST
    }

    SessionManager --> SessionManager : instance
    SessionManager --> Household : currentHousehold
    SessionManager --> User : currentUser
    Household o--> User : users
    User --> Role : role
```

## 2. Proxy Pattern (`com.smarthome.security`)

```mermaid
classDiagram
    class DeviceControl {
        <<interface>>
        +turnOn() void
        +turnOff() void
        +changeSettings(setting) void
        +getStatus() String
    }

    class RealDevice {
        -deviceName: String
        -isOn: boolean
        -currentSetting: String
        +RealDevice(deviceName)
        +getDeviceName() String
        +turnOn() void
        +turnOff() void
        +changeSettings(setting) void
        +getStatus() String
    }

    class AccessControlProxy {
        -realDevice: DeviceControl
        +AccessControlProxy(realDevice)
        -getLoggedInUser() User
        +turnOn() void
        +turnOff() void
        +changeSettings(setting) void
        +getStatus() String
    }

    class SessionManager {
        +getInstance()$ SessionManager
        +getCurrentUser() User
    }

    class User {
        +getRole() Role
    }

    class Role {
        <<enumeration>>
        ADMIN
        MEMBER
        GUEST
    }

    class MainAppShell

    DeviceControl <|.. RealDevice
    DeviceControl <|.. AccessControlProxy
    AccessControlProxy o--> DeviceControl : delegates to
    AccessControlProxy ..> SessionManager : checks current user
    AccessControlProxy ..> User : reads role
    AccessControlProxy ..> Role : enforces access
    MainAppShell ..> DeviceControl : controls via proxy
```
