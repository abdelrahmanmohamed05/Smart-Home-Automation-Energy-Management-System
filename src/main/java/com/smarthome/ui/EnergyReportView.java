package com.smarthome.ui;

import com.smarthome.devices.DeviceCatalog;
import com.smarthome.energy.*;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.layout.VBox;

public class EnergyReportView {
    private VBox root = new VBox(8);
    private EnergyManager manager;
    private EnergyPolicy[] policies = {new ComfortPolicy(), new EcoPolicy(), new AwayPolicy()};
    private ComboBox<String> policyBox = new ComboBox<>();
    private Label result = new Label();
    private TextArea details = new TextArea();
    private BarChart<String, Number> chart;

    public EnergyReportView(DeviceCatalog catalog) {
        manager = new EnergyManager(catalog.getAllDevices());
        root.setPadding(new Insets(15));

        for (EnergyPolicy p : policies) {
            policyBox.getItems().add(p.getName());
        }
        policyBox.getSelectionModel().select(0);
        policyBox.setOnAction(e -> showReport());

        NumberAxis yAxis = new NumberAxis();
        yAxis.setLabel("kWh per day");
        chart = new BarChart<>(new CategoryAxis(), yAxis);
        chart.setTitle("Policy Comparison");
        chart.setLegendVisible(false);
        chart.setAnimated(false);
        chart.setPrefHeight(220);

        details.setEditable(false);
        details.setPrefRowCount(6);

        root.getChildren().addAll(new Label("Energy Policy:"), policyBox, chart, result, details);
    }

    private void showReport() {
        double[] totals = new double[policies.length];
        XYChart.Series<String, Number> series = new XYChart.Series<>();
        for (int i = 0; i < policies.length; i++) {
            manager.setPolicy(policies[i]);
            totals[i] = manager.runDay();
            series.getData().add(new XYChart.Data<>(policies[i].getName(), totals[i]));
        }
        chart.getData().setAll(java.util.List.of(series));

        int selected = policyBox.getSelectionModel().getSelectedIndex();
        manager.setPolicy(policies[selected]);
        manager.runDay();

        double savings = totals[0] == 0 ? 0 : (totals[0] - totals[selected]) / totals[0] * 100;
        result.setText(String.format("Daily total: %.2f kWh    Savings vs Comfort: %.1f%%",
                totals[selected], savings));

        String text = "";
        for (EnergyMeteredDevice meter : manager.getMeters()) {
            text += String.format("%s: %.2f kWh%n", meter.getName(), meter.getKwh());
        }
        text += "\nLog:\n" + String.join("\n", manager.getLog());
        details.setText(text);
    }

    public Parent getView() {
        showReport();
        return root;
    }
}
