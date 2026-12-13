package com.smarthome.rules;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Product built by RuleBuilder. Trigger = schedule and/or sensor condition; effect = list of actions.
 * Construction is package-private on purpose: rules are always created through RuleBuilder.
 */
public class AutomationRule {
    private static final AtomicInteger SEQUENCE = new AtomicInteger(1);

    private final String id;
    private final String name;
    private final Condition condition;   // may be null
    private final Schedule schedule;     // may be null
    private final List<Action> actions;
    private final int cooldownMinutes;
    private boolean enabled;
    private LocalDateTime lastFired;
    private int fireCount;

    AutomationRule(String name, Condition condition, Schedule schedule, List<Action> actions,
                   int cooldownMinutes, boolean enabled) {
        this.id = "RULE-" + SEQUENCE.getAndIncrement();
        this.name = name;
        this.condition = condition;
        this.schedule = schedule;
        this.actions = Collections.unmodifiableList(new ArrayList<>(actions));
        this.cooldownMinutes = cooldownMinutes;
        this.enabled = enabled;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public Condition getCondition() {
        return condition;
    }

    public Schedule getSchedule() {
        return schedule;
    }

    public List<Action> getActions() {
        return actions;
    }

    public int getCooldownMinutes() {
        return cooldownMinutes;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public LocalDateTime getLastFired() {
        return lastFired;
    }

    public int getFireCount() {
        return fireCount;
    }

    boolean isCoolingDown(LocalDateTime now) {
        return lastFired != null && cooldownMinutes > 0 && now.isBefore(lastFired.plusMinutes(cooldownMinutes));
    }

    void markFired(LocalDateTime now) {
        lastFired = now;
        fireCount++;
    }

    public String describe() {
        List<String> triggers = new ArrayList<>();
        if (schedule != null) {
            triggers.add(schedule.describe());
        }
        if (condition != null) {
            triggers.add(condition.describe());
        }
        List<String> acts = new ArrayList<>();
        for (Action a : actions) {
            acts.add(a.describe());
        }
        return "WHEN " + String.join(" AND ", triggers) + " DO " + String.join(", ", acts)
                + (cooldownMinutes > 0 ? " (cooldown " + cooldownMinutes + " min)" : "");
    }

    @Override
    public String toString() {
        return "[" + (enabled ? "ON " : "OFF") + "] " + id + " " + name + ": " + describe()
                + " | fired " + fireCount + "x";
    }
}
