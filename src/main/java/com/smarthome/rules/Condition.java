package com.smarthome.rules;

import com.smarthome.core.SensorEvent;

/**
 * A sensor threshold test, e.g. "sensor DEV-4 > 28.0".
 */
public class Condition {

    public enum Operator {
        GREATER_THAN(">"), LESS_THAN("<"), GREATER_OR_EQUAL(">="), LESS_OR_EQUAL("<="), EQUALS("==");

        private final String symbol;

        Operator(String symbol) {
            this.symbol = symbol;
        }

        public String symbol() {
            return symbol;
        }

        boolean test(double value, double threshold) {
            switch (this) {
                case GREATER_THAN:     return value > threshold;
                case LESS_THAN:        return value < threshold;
                case GREATER_OR_EQUAL: return value >= threshold;
                case LESS_OR_EQUAL:    return value <= threshold;
                default:               return Math.abs(value - threshold) < 1e-9;
            }
        }
    }

    private final String sensorId;
    private final Operator operator;
    private final double threshold;

    public Condition(String sensorId, Operator operator, double threshold) {
        if (sensorId == null || sensorId.isBlank()) {
            throw new IllegalArgumentException("Condition needs a sensor id");
        }
        if (operator == null) {
            throw new IllegalArgumentException("Condition needs an operator");
        }
        this.sensorId = sensorId.trim();
        this.operator = operator;
        this.threshold = threshold;
    }

    public String getSensorId() {
        return sensorId;
    }

    public Operator getOperator() {
        return operator;
    }

    public double getThreshold() {
        return threshold;
    }

    public boolean isMetBy(double value) {
        return operator.test(value, threshold);
    }

    public boolean matches(SensorEvent event) {
        return event != null && sensorId.equals(event.getSensorId()) && isMetBy(event.getValue());
    }

    public String describe() {
        return "sensor " + sensorId + " " + operator.symbol() + " " + threshold;
    }

    @Override
    public String toString() {
        return describe();
    }
}
