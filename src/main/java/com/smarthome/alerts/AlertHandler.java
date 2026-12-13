package com.smarthome.alerts;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;


public abstract class AlertHandler {
    private final String recipient;
    private final List<Alert> handledAlerts = new ArrayList<>();
    private AlertHandler next;

    protected AlertHandler(String recipient) {
        this.recipient = recipient;
    }

    public AlertHandler setNext(AlertHandler next) {
        this.next = next;
        return next;
    }

    public final void handle(Alert alert) {
        if (alert == null) {
            throw new IllegalArgumentException("alert must not be null.");
        }
        if (canHandle(alert)) {
            alert.routeTo(recipient);
            handledAlerts.add(alert);
            return;
        }
        if (next == null) {
            throw new IllegalStateException("No handler can route alert severity " + alert.getSeverity());
        }
        next.handle(alert);
    }

    public final List<Alert> getHandledAlerts() {
        return Collections.unmodifiableList(handledAlerts);
    }

    protected abstract boolean canHandle(Alert alert);
}