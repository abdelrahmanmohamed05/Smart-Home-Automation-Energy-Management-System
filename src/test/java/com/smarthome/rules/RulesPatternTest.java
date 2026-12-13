package com.smarthome.rules;

import com.smarthome.core.Device;
import com.smarthome.core.SensorEvent;
import com.smarthome.core.SimulatedClock;
import com.smarthome.devices.DeviceCatalog;
import com.smarthome.devices.Sensor;
import com.smarthome.devices.VendorAFactory;
import com.smarthome.devices.VendorBFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RulesPatternTest {
    private SimulatedClock clock;
    private DeviceCatalog catalog;
    private CommandHistory history;
    private RuleEngine engine;
    private Device light;
    private Device thermostatB;
    private Sensor sensor;

    @BeforeEach
    void setUp() {
        clock = new SimulatedClock(LocalDateTime.of(2026, 12, 14, 22, 58));
        catalog = new DeviceCatalog();
        light = catalog.registerUsingFactory(new VendorAFactory(), "Light", "Test Light");
        thermostatB = catalog.registerUsingFactory(new VendorBFactory(), "Thermostat", "Test Thermostat");
        sensor = (Sensor) catalog.registerUsingFactory(new VendorAFactory(), "Sensor", "Test Sensor");
        history = new CommandHistory(clock);
        engine = new RuleEngine(clock, catalog::findById, history);
    }

    private void reading(double value) {
        engine.update(new SensorEvent(sensor.getId(), sensor.getName(), "Temperature", value));
    }

    @Test
    void builderAssemblesOptionalPartsAndRejectsIncompleteRules() {
        AutomationRule rule = new RuleBuilder("Full rule")
                .atTime(LocalTime.of(7, 0))
                .whenSensor("S1", Condition.Operator.LESS_THAN, 18)
                .thenTurnOn("D1")
                .thenSetTemperature("D2", 22)
                .cooldownMinutes(10)
                .build();
        assertEquals(2, rule.getActions().size());
        assertEquals(10, rule.getCooldownMinutes());
        assertTrue(rule.isEnabled());

        assertThrows(IllegalStateException.class, () -> new RuleBuilder("No trigger").thenTurnOn("D1").build());
        assertThrows(IllegalStateException.class,
                () -> new RuleBuilder("No action").atTime(LocalTime.NOON).build());
        assertThrows(IllegalArgumentException.class, () -> new Action("D1", "EXPLODE", ""));
    }

    @Test
    void scheduledRuleFiresOnSimulatedClock() {
        light.applyCommand("TURN_ON", "");
        engine.addRule(new RuleBuilder("Off at 23").atTime(LocalTime.of(23, 0)).thenTurnOff(light.getId()).build());

        clock.advanceMinutes(1);
        assertTrue(light.getState().isOn());
        clock.advanceMinutes(1);
        assertFalse(light.getState().isOn());
        assertEquals(1, engine.getRules().get(0).getFireCount());
    }

    @Test
    void sensorRuleFiresOnThresholdAndHonoursCooldown() {
        AutomationRule rule = new RuleBuilder("Cool")
                .whenSensor(sensor.getId(), Condition.Operator.GREATER_THAN, 28)
                .thenSetTemperature(thermostatB.getId(), 24)
                .cooldownMinutes(30).build();
        engine.addRule(rule);

        reading(25.0);
        assertEquals(0, rule.getFireCount());
        reading(30.0);
        assertEquals(1, rule.getFireCount());
        reading(31.0);
        assertEquals(1, rule.getFireCount());
        clock.advanceMinutes(31);
        reading(31.0);
        assertEquals(2, rule.getFireCount());
    }

    @Test
    void disabledRuleDoesNotFire() {
        AutomationRule rule = new RuleBuilder("Off rule").atTime(LocalTime.of(23, 0))
                .thenTurnOn(light.getId()).enabled(false).build();
        engine.addRule(rule);
        clock.advanceMinutes(5);
        assertEquals(0, rule.getFireCount());
        assertFalse(light.getState().isOn());
    }

    @Test
    void scheduleWithConditionUsesLatestSensorReading() {
        AutomationRule rule = new RuleBuilder("Evening cool").atTime(LocalTime.of(23, 0))
                .whenSensor(sensor.getId(), Condition.Operator.GREATER_THAN, 28)
                .thenTurnOn(light.getId()).build();
        engine.addRule(rule);

        reading(20.0);
        clock.advanceMinutes(2);
        assertEquals(0, rule.getFireCount());

        clock.setTime(LocalDateTime.of(2026, 12, 15, 22, 58));
        reading(30.0);
        assertEquals(0, rule.getFireCount()); // schedule+condition rules never fire on the event alone
        clock.advanceMinutes(2);
        assertEquals(1, rule.getFireCount());
        assertTrue(light.getState().isOn());
    }

    @Test
    void commandHistoryUndoRestoresPowerAndTemperatureForBothVendors() {
        Device thermostatA = catalog.registerUsingFactory(new VendorAFactory(), "Thermostat", "A Thermostat");

        history.execute(new SetPowerCommand(light, true), "Manual");
        history.execute(new SetTempCommand(thermostatB, 27.0), "Manual");
        history.execute(new SetTempCommand(thermostatA, 18.0), "Manual");
        assertTrue(light.getState().isOn());

        assertTrue(history.undoLast());
        assertTrue(thermostatA.getState().getSettingSummary().startsWith("22.0"));
        assertTrue(history.undoLast());
        assertTrue(thermostatB.getState().getSettingSummary().startsWith("22.0"));
        assertTrue(history.undoLast());
        assertFalse(light.getState().isOn());
        assertFalse(history.canUndo());
        assertFalse(history.undoLast());
        assertEquals(6, history.getLog().size());
    }

    @Test
    void missingDeviceIsLoggedAsFailureInsteadOfCrashing() {
        engine.addRule(new RuleBuilder("Ghost").atTime(LocalTime.of(23, 0)).thenTurnOn("DEV-999").build());
        clock.advanceMinutes(2);
        assertEquals(1, history.getLog().size());
        assertEquals(CommandHistory.Status.FAILED, history.getLog().get(0).status());
    }
}
