package com.smarthome.alerts;

public class InfoHandler extends AlertHandler {
    public InfoHandler() {
        super("Dashboard");
    }

    @Override
    protected boolean canHandle(Alert alert) {
        return alert.getSeverity() == AlertSeverity.INFO;
    }
}