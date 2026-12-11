package com.smarthome.ui;

import com.smarthome.core.Device;
import com.smarthome.devices.DeviceCatalog;
import com.smarthome.devices.DeviceFactory;
import com.smarthome.devices.VendorAFactory;
import com.smarthome.devices.VendorBFactory;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

/**
 * Member 2 GUI Screen:
 * Register devices from two vendors using Abstract Factory,
 * and control them through one unified Device interface (via Adapters).
 */
public class DevicesView {
    private final VBox root;
    private final DeviceCatalog catalog;
    private final ListView<Device> deviceListView;
    private final Label feedbackLabel;

    public DevicesView() {
        this(new DeviceCatalog());
    }

    public DevicesView(DeviceCatalog catalog) {
        this.catalog = catalog;
        this.root = new VBox(10);
        this.root.setPadding(new Insets(15));

        seedSampleDevices();

        Label titleLabel = new Label("Devices & Vendor Catalog (Abstract Factory + Adapter)");

        // --- 1. Register new device (Abstract Factory) ---
        ComboBox<String> vendorBox = new ComboBox<>();
        vendorBox.getItems().addAll("Vendor A", "Vendor B");
        vendorBox.setValue("Vendor A");

        ComboBox<String> typeBox = new ComboBox<>();
        typeBox.getItems().addAll("Light", "Thermostat", "Plug", "Sensor");
        typeBox.setValue("Light");

        TextField nameField = new TextField();
        nameField.setPromptText("Device name (e.g. Hallway Light)");

        Button addBtn = new Button("Register Device");
        HBox registerRow = new HBox(8, vendorBox, typeBox, nameField, addBtn);

        // --- 2. Device list ---
        deviceListView = new ListView<>();
        deviceListView.setPrefHeight(190);
        refreshDeviceList();

        // --- 3. Device controls & settings ---
        Button onBtn = new Button("Turn ON");
        Button offBtn = new Button("Turn OFF");
        Button toggleConnBtn = new Button("Toggle Online/Offline");
        Button faultBtn = new Button("Simulate Fault");
        Button clearFaultBtn = new Button("Clear Fault");
        HBox powerRow = new HBox(8, onBtn, offBtn, toggleConnBtn, faultBtn, clearFaultBtn);

        TextField settingField = new TextField();
        settingField.setPromptText("Setting value (e.g. 70 for light, 21.5 for temp, 90 for plug)");
        settingField.setPrefWidth(340);
        Button applySettingBtn = new Button("Apply Setting");
        HBox settingRow = new HBox(8, settingField, applySettingBtn);

        feedbackLabel = new Label("Select a device to control it through the unified Device interface.");

        // --- Event handlers ---
        addBtn.setOnAction(e -> {
            DeviceFactory factory = "Vendor A".equals(vendorBox.getValue())
                    ? new VendorAFactory()
                    : new VendorBFactory();
            Device created = catalog.registerUsingFactory(factory, typeBox.getValue(), nameField.getText());
            nameField.clear();
            refreshDeviceList();
            deviceListView.getSelectionModel().select(created);
            feedbackLabel.setText("Registered via " + factory.getVendorName() + " factory: " + created.getName());
        });

        onBtn.setOnAction(e -> runOnSelected("TURN_ON", "", "Turned ON"));
        offBtn.setOnAction(e -> runOnSelected("TURN_OFF", "", "Turned OFF"));

        toggleConnBtn.setOnAction(e -> {
            Device selected = deviceListView.getSelectionModel().getSelectedItem();
            if (selected == null) {
                feedbackLabel.setText("Please select a device first.");
                return;
            }
            String nextCmd = "ONLINE".equalsIgnoreCase(selected.getState().getConnectionStatus())
                    ? "SET_OFFLINE"
                    : "SET_ONLINE";
            runOnSelected(nextCmd, "", "Connection updated");
        });

        faultBtn.setOnAction(e -> runOnSelected("SIMULATE_FAULT", "Simulated Fault", "Fault simulated"));
        clearFaultBtn.setOnAction(e -> runOnSelected("CLEAR_FAULT", "", "Fault cleared"));

        applySettingBtn.setOnAction(e -> {
            String value = settingField.getText();
            if (value == null || value.isBlank()) {
                feedbackLabel.setText("Enter a setting value first.");
                return;
            }
            runOnSelected("SET", value, "Applied setting: " + value);
            settingField.clear();
        });

        root.getChildren().addAll(
                titleLabel,
                registerRow,
                deviceListView,
                powerRow,
                settingRow,
                feedbackLabel
        );
    }

    private void seedSampleDevices() {
        if (!catalog.getAllDevices().isEmpty()) {
            return;
        }
        DeviceFactory vendorA = new VendorAFactory();
        DeviceFactory vendorB = new VendorBFactory();
        catalog.registerUsingFactory(vendorA, "Light", "Living Room Light");
        catalog.registerUsingFactory(vendorB, "Thermostat", "Main Thermostat");
        catalog.registerUsingFactory(vendorA, "Plug", "Desk Smart Plug");
        catalog.registerUsingFactory(vendorB, "Sensor", "Kitchen Power Sensor");
    }

    private void runOnSelected(String command, String value, String actionMessage) {
        Device selected = deviceListView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            feedbackLabel.setText("Please select a device first.");
            return;
        }
        selected.applyCommand(command, value);
        int index = deviceListView.getSelectionModel().getSelectedIndex();
        refreshDeviceList();
        deviceListView.getSelectionModel().select(index);
        feedbackLabel.setText(actionMessage + " -> " + selected.getStatus());
    }

    private void refreshDeviceList() {
        deviceListView.getItems().setAll(catalog.getAllDevices());
    }

    public Parent getView() {
        return root;
    }
}
