package com.smarthome.rules;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Builder pattern: assembles an AutomationRule step by step. Every part except the name,
 * one trigger and one action is optional, and build() validates the combination.
 */
public class RuleBuilder {
    private final String name;
    private Condition condition;
    private Schedule schedule;
    private final List<Action> actions = new ArrayList<>();
    private int cooldownMinutes = 0;
    private boolean enabled = true;

    public RuleBuilder(String name) {
        this.name = name;
    }

    /** Trigger: a sensor reading that satisfies the comparison. */
    public RuleBuilder whenSensor(String sensorId, Condition.Operator operator, double threshold) {
        this.condition = new Condition(sensorId, operator, threshold);
        return this;
    }

    /** Trigger: a time of day. Pass no days for "every day". */
    public RuleBuilder atTime(LocalTime time, DayOfWeek... days) {
        this.schedule = new Schedule(time, days);
        return this;
    }

    public RuleBuilder thenTurnOn(String deviceId) {
        return then(Action.turnOn(deviceId));
    }

    public RuleBuilder thenTurnOff(String deviceId) {
        return then(Action.turnOff(deviceId));
    }

    public RuleBuilder thenSetTemperature(String deviceId, double celsius) {
        return then(Action.setTemp(deviceId, celsius));
    }

    public RuleBuilder then(Action action) {
        this.actions.add(action);
        return this;
    }

    /** Minimum minutes between two firings of the rule (0 = no limit). */
    public RuleBuilder cooldownMinutes(int minutes) {
        this.cooldownMinutes = minutes;
        return this;
    }

    public RuleBuilder enabled(boolean enabled) {
        this.enabled = enabled;
        return this;
    }

    public AutomationRule build() {
        if (name == null || name.isBlank()) {
            throw new IllegalStateException("A rule needs a name");
        }
        if (condition == null && schedule == null) {
            throw new IllegalStateException("A rule needs a schedule or a sensor condition");
        }
        if (actions.isEmpty()) {
            throw new IllegalStateException("A rule needs at least one action");
        }
        if (cooldownMinutes < 0) {
            throw new IllegalStateException("Cooldown cannot be negative");
        }
        return new AutomationRule(name.trim(), condition, schedule, actions, cooldownMinutes, enabled);
    }
}
