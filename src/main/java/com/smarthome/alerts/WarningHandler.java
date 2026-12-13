package com.smarthome.alerts;

public class WarningHandler extends AlertHandler {
    public WarningHandler() {
        super("Homeowner");
    }

    @Override
    protected boolean canHandle(Alert alert) {
        return alert.getSeverity() == AlertSeverity.WARNING;
    }
}