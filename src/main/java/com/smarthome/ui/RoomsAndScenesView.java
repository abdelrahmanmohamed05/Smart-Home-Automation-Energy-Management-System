package com.smarthome.ui;

import com.smarthome.core.Device;
import com.smarthome.devices.DeviceCatalog;
import com.smarthome.groups.DeviceComponent;
import com.smarthome.groups.DeviceGroup;
import com.smarthome.groups.Floor;
import com.smarthome.groups.Room;
import com.smarthome.groups.SampleHouseFactory;
import com.smarthome.groups.Scene;
import com.smarthome.groups.SnapshotHistory;
import java.util.Objects;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.TreeCell;
import javafx.scene.control.TreeItem;
import javafx.scene.control.TreeView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

/** JavaFX screen for controlling Composite groups and demonstrating scenes and undo. */
public class RoomsAndScenesView {
    private final DeviceCatalog catalog;
    private final SnapshotHistory history = new SnapshotHistory();
    private final VBox content = new VBox(10);
    private final ScrollPane scroll = new ScrollPane(content);
    private final TreeView<DeviceComponent> houseTree = new TreeView<>();
    private final TextArea statusArea = new TextArea();
    private final Label feedbackLabel = new Label("Select a floor, room, group, or device.");
    private final Button turnOnButton = new Button("Power On");
    private final Button turnOffButton = new Button("Power Off");
    private final Button setTemperatureButton = new Button("Set Temperature");
    private final Button goodNightButton = new Button("Good Night");
    private final Button awayButton = new Button("Away");
    private final Button undoButton = new Button("Undo");
    private final TextField temperatureField = new TextField();
    private DeviceGroup house;

    public RoomsAndScenesView(DeviceCatalog catalog) {
        this.catalog = Objects.requireNonNull(catalog, "catalog");
        content.setPadding(new Insets(15));
        scroll.setFitToWidth(true);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);

        houseTree.setPrefWidth(245);
        houseTree.setPrefHeight(300);
        houseTree.setCellFactory(view -> new TreeCell<>() {
            @Override
            protected void updateItem(DeviceComponent component, boolean empty) {
                super.updateItem(component, empty);
                setText(empty || component == null ? null : displayName(component));
            }
        });
        houseTree.getSelectionModel().selectedItemProperty().addListener(
                (observable, previous, selected) -> {
                    refreshStatus();
                    updateControls();
                });

        statusArea.setEditable(false);
        statusArea.setWrapText(true);
        statusArea.setPrefRowCount(9);
        temperatureField.setPromptText("Temperature in °C");
        temperatureField.setPrefColumnCount(12);

        turnOnButton.setOnAction(event -> applyCommand("TURN_ON", "", "Power on applied"));
        turnOffButton.setOnAction(event -> applyCommand("TURN_OFF", "", "Power off applied"));
        setTemperatureButton.setOnAction(event -> setTemperature());
        goodNightButton.setOnAction(event -> applyScene(Scene.goodNight()));
        awayButton.setOnAction(event -> applyScene(Scene.away()));
        undoButton.setOnAction(event -> undo());

        VBox controls = new VBox(
                8,
                new Label("Selected device status"),
                statusArea,
                new HBox(8, turnOnButton, turnOffButton),
                new HBox(8, temperatureField, setTemperatureButton),
                new Label("Scenes"),
                new HBox(8, goodNightButton, awayButton, undoButton));

        content.getChildren().addAll(
                new Label("Rooms & Scenes (Composite + Memento)"),
                new HBox(12, houseTree, controls),
                feedbackLabel);

        rebuildHouseTree();
    }

    public Parent getView() {
        rebuildHouseTree();
        return scroll;
    }

    private void rebuildHouseTree() {
        house = SampleHouseFactory.create(catalog.getAllDevices());
        TreeItem<DeviceComponent> root = createTreeItem(house);
        houseTree.setRoot(root);
        houseTree.getSelectionModel().select(root);
    }

    private TreeItem<DeviceComponent> createTreeItem(DeviceComponent component) {
        TreeItem<DeviceComponent> item = new TreeItem<>(component);
        if (component instanceof DeviceGroup group) {
            for (DeviceComponent child : group.getChildren()) {
                item.getChildren().add(createTreeItem(child));
            }
            item.setExpanded(true);
        }
        return item;
    }

    private String displayName(DeviceComponent component) {
        if (component instanceof Floor) {
            return "Floor: " + component.getName();
        }
        if (component instanceof Room) {
            return "Room: " + component.getName();
        }
        if (component instanceof DeviceGroup) {
            return "Group: " + component.getName();
        }
        Device device = component.getDevices().get(0);
        return device.getName() + " (" + device.getType() + ")";
    }

    private DeviceComponent getSelectedComponent() {
        TreeItem<DeviceComponent> selected = houseTree.getSelectionModel().getSelectedItem();
        return selected == null ? null : selected.getValue();
    }

    private void applyCommand(String command, String value, String message) {
        DeviceComponent selected = getSelectedComponent();
        if (selected == null) {
            feedbackLabel.setText("Select a device or group first.");
            return;
        }
        selected.applyCommand(command, value);
        feedbackLabel.setText(message + ": " + selected.getName());
        refreshStatus();
    }

    private void setTemperature() {
        String input = temperatureField.getText().trim();
        final double temperature;
        try {
            temperature = Double.parseDouble(input);
        } catch (NumberFormatException exception) {
            feedbackLabel.setText("Enter a valid temperature.");
            return;
        }
        if (!Double.isFinite(temperature)) {
            feedbackLabel.setText("Enter a finite temperature.");
            return;
        }
        applyCommand("SET_TEMP", Double.toString(temperature), "Temperature set for");
    }

    private void applyScene(Scene scene) {
        DeviceComponent selected = getSelectedComponent();
        if (!(selected instanceof DeviceGroup target)) {
            feedbackLabel.setText("Select a floor, room, or group to apply a scene.");
            return;
        }
        scene.apply(target, history);
        feedbackLabel.setText(scene.getName() + " applied to " + target.getName());
        refreshStatus();
        updateControls();
    }

    private void undo() {
        if (history.isEmpty()) {
            return;
        }
        house.restore(history.pop());
        feedbackLabel.setText("Last scene undone.");
        refreshStatus();
        updateControls();
    }

    private void refreshStatus() {
        DeviceComponent selected = getSelectedComponent();
        if (selected == null) {
            statusArea.clear();
            return;
        }
        StringBuilder text = new StringBuilder();
        for (Device device : selected.getDevices()) {
            if (text.length() > 0) {
                text.append("\n\n");
            }
            text.append(device.getStatus());
        }
        statusArea.setText(text.length() == 0 ? "No devices in " + selected.getName() : text.toString());
    }

    private void updateControls() {
        DeviceComponent selected = getSelectedComponent();
        boolean hasDevices = selected != null && !selected.getDevices().isEmpty();
        turnOnButton.setDisable(!hasDevices);
        turnOffButton.setDisable(!hasDevices);
        setTemperatureButton.setDisable(selected == null || selected.getDevices().stream()
                .noneMatch(device -> "Thermostat".equalsIgnoreCase(device.getType())));
        boolean groupSelected = selected instanceof DeviceGroup;
        goodNightButton.setDisable(!groupSelected);
        awayButton.setDisable(!groupSelected);
        undoButton.setDisable(history.isEmpty());
    }
}