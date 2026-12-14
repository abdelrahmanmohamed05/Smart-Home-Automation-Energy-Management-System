# Member 6 — rows for `pattern_matrix.md`

| Member | Pattern (Category) | Problem Solved | Participating Classes | Runnable Scenario | Benefit / Trade-off |
| --- | --- | --- | --- | --- | --- |
| M6 | Strategy (Behavioral) | Switch energy policies at runtime and compare savings. | `EnergyPolicy`, `ComfortPolicy`, `EcoPolicy`, `AwayPolicy`, `EnergyManager` | Open **Energy Report**, choose `Eco` or `Away`; the daily total and savings change. | **Benefit:** a new policy is a new class. **Trade-off:** more classes. |
| M6 | Decorator (Structural) | Add metering and logging to any device without changing its class. | `Device`, `DeviceDecorator`, `EnergyMeteredDevice`, `LoggedDevice` | Open **Energy Report**; see kWh per device and the command log. | **Benefit:** features can be stacked. **Trade-off:** extra wrapper objects. |
