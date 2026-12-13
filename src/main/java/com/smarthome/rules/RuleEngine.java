package com.smarthome.rules;

import com.smarthome.alerts.Observer;
import com.smarthome.core.Device;
import com.smarthome.core.SensorEvent;
import com.smarthome.core.SimulatedClock;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

/**
 * Evaluates rules when the simulated clock ticks or a sensor event arrives, and runs the matching
 * actions as Commands through the CommandHistory.
 *
 * Trigger semantics:
 *  - sensor condition only : fires on every matching SensorEvent (subject to cooldown)
 *  - schedule only         : fires when the clock reaches the scheduled minute
 *  - schedule + condition  : fires at the scheduled minute only if the latest reading of that sensor matches
 */
public class RuleEngine implements Observer {
    private final SimulatedClock clock;
    private final Function<String, Device> deviceResolver;
    private final CommandHistory history;
    private final List<AutomationRule> rules = new ArrayList<>();
    private final Map<String, Double> lastReadings = new HashMap<>();

    public RuleEngine(SimulatedClock clock, Function<String, Device> deviceResolver, CommandHistory history) {
        this.clock = clock;
        this.deviceResolver = deviceResolver;
        this.history = history;
        clock.addTickListener(this::onTick);
    }

    public void addRule(AutomationRule rule) {
        rules.add(rule);
    }

    public boolean removeRule(String ruleId) {
        return rules.removeIf(r -> r.getId().equals(ruleId));
    }

    public List<AutomationRule> getRules() {
        return Collections.unmodifiableList(rules);
    }

    public CommandHistory getHistory() {
        return history;
    }

    /**
     * Observer entry point: subscribe the engine to M5's feed with {@code feed.subscribe(engine)}.
     * SensorEvent carries real-world time, so the rules use the simulated clock for cooldowns.
     */
    @Override
    public void update(SensorEvent event) {
        lastReadings.put(event.getSensorId(), event.getValue());
        for (AutomationRule rule : new ArrayList<>(rules)) {
            if (rule.isEnabled() && rule.getSchedule() == null && rule.getCondition() != null
                    && rule.getCondition().matches(event)) {
                fire(rule, clock.now(), "Rule: " + rule.getName());
            }
        }
    }

    private void onTick(LocalDateTime now) {
        for (AutomationRule rule : new ArrayList<>(rules)) {
            if (!rule.isEnabled() || rule.getSchedule() == null || !rule.getSchedule().isDueAt(now)) {
                continue;
            }
            Condition c = rule.getCondition();
            if (c == null) {
                fire(rule, now, "Rule: " + rule.getName());
            } else {
                Double last = lastReadings.get(c.getSensorId());
                if (last != null && c.isMetBy(last)) {
                    fire(rule, now, "Rule: " + rule.getName());
                }
            }
        }
    }

    /** "Run now" button: executes the rule's actions immediately, ignoring triggers, cooldown and enabled flag. */
    public void runNow(String ruleId) {
        for (AutomationRule rule : rules) {
            if (rule.getId().equals(ruleId)) {
                runActions(rule, "Manual: " + rule.getName());
                return;
            }
        }
    }

    private boolean fire(AutomationRule rule, LocalDateTime now, String source) {
        if (rule.isCoolingDown(now)) {
            return false;
        }
        runActions(rule, source);
        rule.markFired(now);
        return true;
    }

    private void runActions(AutomationRule rule, String source) {
        for (Action action : rule.getActions()) {
            Device device = deviceResolver.apply(action.getDeviceId());
            if (device == null) {
                history.logFailure(source, action.describe(), "device not found");
                continue;
            }
            history.execute(action.toCommand(device), source);
        }
    }
}
