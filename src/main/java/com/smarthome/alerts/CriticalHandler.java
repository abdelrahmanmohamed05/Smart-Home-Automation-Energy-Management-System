package com.smarthome.alerts;

public class CriticalHandler extends AlertHandler {
    public CriticalHandler() {
        super("Emergency Contact");
    }

    @Override
    protected boolean canHandle(Alert alert) {
        return alert.getSeverity() == AlertSeverity.CRITICAL;
    }
}