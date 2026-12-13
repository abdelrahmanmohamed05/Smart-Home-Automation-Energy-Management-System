package com.smarthome.alerts;

import com.smarthome.core.SensorEvent;

import java.util.Objects;


public class Alert {
    private final SensorEvent event;
    private final AlertSeverity severity;
    private final String message;
    private String recipient;

    public Alert(SensorEvent event, AlertSeverity severity, String message) {
        this.event = Objects.requireNonNull(event, "event must not be null.");
        this.severity = Objects.requireNonNull(severity, "severity must not be null.");
        if (message == null || message.isBlank()) {
            throw new IllegalArgumentException("message must not be blank.");
        }
        this.message = message;
    }

    public SensorEvent getEvent() {
        return event;
    }

    public AlertSeverity getSeverity() {
        return severity;
    }

    public String getMessage() {
        return message;
    }

    public String getRecipient() {
        return recipient;
    }

    void routeTo(String recipient) {
        this.recipient = recipient;
    }
}