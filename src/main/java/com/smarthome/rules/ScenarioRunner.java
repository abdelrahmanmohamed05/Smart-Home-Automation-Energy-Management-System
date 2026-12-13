package com.smarthome.rules;

import com.smarthome.core.Device;
import com.smarthome.core.SensorEvent;
import com.smarthome.core.SimulatedClock;
import com.smarthome.devices.DeviceCatalog;
import com.smarthome.devices.Sensor;
import com.smarthome.devices.VendorAFactory;
import com.smarthome.devices.VendorBFactory;
import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Consumer;

/**
 * Runnable demo scenarios, one per pattern. Each scenario builds its own catalog, clock and engine,
 * so it never disturbs the state of the running app.
 *
 * Other members add theirs with: ScenarioRunner.register("Observer", out -> { ... out.accept("line"); });
 */
public class ScenarioRunner {
    private static final Map<String, Consumer<Consumer<String>>> SCENARIOS = new LinkedHashMap<>();

    static {
        register("Builder (M4)", ScenarioRunner::builderScenario);
        register("Command (M4)", ScenarioRunner::commandScenario);
        register("Rules end-to-end (M4)", ScenarioRunner::rulesEndToEndScenario);
    }

    public static void register(String name, Consumer<Consumer<String>> scenario) {
        SCENARIOS.put(name, scenario);
    }

    public static Iterable<String> getScenarioNames() {
        return SCENARIOS.keySet();
    }

    public static void run(String name, Consumer<String> out) {
        out.accept("=== Scenario: " + name + " ===");
        SCENARIOS.get(name).accept(out);
        out.accept("");
    }

    public static void runAll(Consumer<String> out) {
        for (String name : SCENARIOS.keySet()) {
            run(name, out);
        }
    }

    // ---------------------------------------------------------------- Builder

    private static void builderScenario(Consumer<String> out) {
        AutomationRule nightOff = new RuleBuilder("Night light off")
                .atTime(LocalTime.of(23, 0))
                .thenTurnOff("DEV-1")
                .build();
        out.accept("Schedule-only rule : " + nightOff.describe());

        AutomationRule coolDown = new RuleBuilder("Cool the house")
                .whenSensor("DEV-3", Condition.Operator.GREATER_THAN, 28.0)
                .thenTurnOn("DEV-2")
                .thenSetTemperature("DEV-2", 24.0)
                .cooldownMinutes(15)
                .build();
        out.accept("Sensor rule        : " + coolDown.describe());

        AutomationRule weekdayMorning = new RuleBuilder("Weekday warm-up")
                .atTime(LocalTime.of(6, 30), DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY,
                        DayOfWeek.THURSDAY, DayOfWeek.FRIDAY)
                .whenSensor("DEV-3", Condition.Operator.LESS_THAN, 18.0)
                .thenSetTemperature("DEV-2", 22.0)
                .enabled(false)
                .build();
        out.accept("All parts + disabled: " + weekdayMorning);

        try {
            new RuleBuilder("Broken rule").thenTurnOn("DEV-1").build();
        } catch (IllegalStateException e) {
            out.accept("Invalid rule rejected by build(): " + e.getMessage());
        }
    }

    // ---------------------------------------------------------------- Command

    private static void commandScenario(Consumer<String> out) {
        SimulatedClock clock = new SimulatedClock();
        DeviceCatalog catalog = new DeviceCatalog();
        Device light = catalog.registerUsingFactory(new VendorAFactory(), "Light", "Hall Light");
        Device thermo = catalog.registerUsingFactory(new VendorBFactory(), "Thermostat", "Main Thermostat");
        CommandHistory history = new CommandHistory(clock);

        out.accept("Before : " + light.getState());
        out.accept("Before : " + thermo.getState());

        history.execute(new SetPowerCommand(light, true), "Manual");
        history.execute(new SetTempCommand(thermo, 27.0), "Manual");
        out.accept("After execute : " + light.getState());
        out.accept("After execute : " + thermo.getState());

        history.undoLast();
        history.undoLast();
        out.accept("After 2x undo : " + light.getState());
        out.accept("After 2x undo : " + thermo.getState());

        out.accept("--- execution history ---");
        for (CommandHistory.Entry e : history.getLog()) {
            out.accept(e.toString());
        }
    }

    // ------------------------------------------------- Rules + clock + sensors

    private static void rulesEndToEndScenario(Consumer<String> out) {
        SimulatedClock clock = new SimulatedClock(LocalDateTime.of(2026, 12, 14, 22, 57));
        DeviceCatalog catalog = new DeviceCatalog();
        Device light = catalog.registerUsingFactory(new VendorAFactory(), "Light", "Living Room Light");
        Device thermo = catalog.registerUsingFactory(new VendorBFactory(), "Thermostat", "Main Thermostat");
        Device sensorDevice = catalog.registerUsingFactory(new VendorAFactory(), "Sensor", "Hall Temp Sensor");
        Sensor sensor = (Sensor) sensorDevice;

        CommandHistory history = new CommandHistory(clock);
        RuleEngine engine = new RuleEngine(clock, catalog::findById, history);

        light.applyCommand("TURN_ON", "");
        engine.addRule(new RuleBuilder("Night light off")
                .atTime(LocalTime.of(23, 0)).thenTurnOff(light.getId()).build());
        AutomationRule cool = new RuleBuilder("Cool the house")
                .whenSensor(sensor.getId(), Condition.Operator.GREATER_THAN, 28.0)
                .thenSetTemperature(thermo.getId(), 24.0)
                .cooldownMinutes(30).build();
        engine.addRule(cool);

        out.accept("22:57 light is " + (light.getState().isOn() ? "ON" : "OFF"));
        clock.advanceMinutes(3);
        out.accept(clock.now().toLocalTime() + " light is " + (light.getState().isOn() ? "ON" : "OFF")
                + "  <- schedule rule fired");

        sendReading(engine, clock, sensor, 31.0);
        out.accept("Sensor 31.0 -> thermostat: " + thermo.getState().getSettingSummary() + "  <- sensor rule fired");

        thermo.applyCommand("SET_TEMP", "26.0");
        clock.advanceMinutes(5);
        sendReading(engine, clock, sensor, 32.0);
        out.accept("Sensor 32.0 within cooldown -> thermostat: " + thermo.getState().getSettingSummary()
                + "  <- ignored");

        cool.setEnabled(false);
        clock.advanceMinutes(60);
        sendReading(engine, clock, sensor, 33.0);
        out.accept("Rule disabled, sensor 33.0 -> thermostat: " + thermo.getState().getSettingSummary()
                + "  <- not fired");

        history.undoLast();
        out.accept("Undo last command -> thermostat: " + thermo.getState().getSettingSummary());

        out.accept("--- execution history ---");
        for (CommandHistory.Entry e : history.getLog()) {
            out.accept(e.toString());
        }
    }

    private static void sendReading(RuleEngine engine, SimulatedClock clock, Sensor sensor, double value) {
        sensor.setSimulatedValue(value);
        engine.update(new SensorEvent(sensor.getId(), sensor.getName(), sensor.getSensorKind(), value));
    }

    public static void main(String[] args) {
        runAll(System.out::println);
    }
}
