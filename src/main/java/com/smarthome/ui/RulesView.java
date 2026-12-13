package com.smarthome.ui;

import com.smarthome.core.Device;
import com.smarthome.core.SensorEvent;
import com.smarthome.core.SimulatedClock;
import com.smarthome.devices.DeviceCatalog;
import com.smarthome.devices.Sensor;
import com.smarthome.rules.Action;
import com.smarthome.rules.AutomationRule;
import com.smarthome.rules.CommandHistory;
import com.smarthome.rules.Condition;
import com.smarthome.rules.RuleBuilder;
import com.smarthome.rules.RuleEngine;
import com.smarthome.rules.ScenarioRunner;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;

/**
 * Member 4 GUI Screen: build automation rules (Builder), drive them with the simulated clock and
 * sensor readings, and watch / undo what they did (Command).
 */
public class RulesView {
    private final DeviceCatalog catalog;
    private final SimulatedClock clock;
    private final CommandHistory history;
    private final RuleEngine engine;

    private final ScrollPane scroll;
    private final Label clockLabel = new Label();
    private final Label feedbackLabel = new Label("Build a rule, then advance the clock or send a sensor reading.");
    private final ListView<AutomationRule> ruleList = new ListView<>();
    private final ListView<CommandHistory.Entry> historyList = new ListView<>();

    private final ComboBox<Device> targetBox = new ComboBox<>();
    private final ComboBox<Device> conditionSensorBox = new ComboBox<>();
    private final ComboBox<Device> readingSensorBox = new ComboBox<>();

    public RulesView(DeviceCatalog catalog, SimulatedClock clock) {
        this.catalog = catalog;
        this.clock = clock;
        this.history = new CommandHistory(clock);
        this.engine = new RuleEngine(clock, catalog::findById, history);
        this.history.addChangeListener(this::refreshHistory);

        StringConverter<Device> deviceNames = new StringConverter<>() {
            @Override
            public String toString(Device d) {
                return d == null ? "" : d.getId() + " - " + d.getName();
            }

            @Override
            public Device fromString(String s) {
                return null;
            }
        };
        targetBox.setConverter(deviceNames);
        conditionSensorBox.setConverter(deviceNames);
        readingSensorBox.setConverter(deviceNames);

        VBox root = new VBox(10);
        root.setPadding(new Insets(15));
        root.getChildren().addAll(
                new Label("Automation Rules (Builder + Command)"),
                buildClockRow(),
                buildRuleListSection(),
                buildCreateRuleSection(),
                buildSensorReadingRow(),
                buildHistorySection(),
                buildScenarioSection(),
                feedbackLabel);

        scroll = new ScrollPane(root);
        scroll.setFitToWidth(true);
        refreshDeviceChoices();
        refreshAll();
    }

    public Parent getView() {
        refreshDeviceChoices();
        refreshAll();
        return scroll;
    }

    // ------------------------------------------------------------ sections

    private HBox buildClockRow() {
        Button plus1 = new Button("+1 min");
        Button plus15 = new Button("+15 min");
        Button plus60 = new Button("+1 hour");
        Button plus480 = new Button("+8 hours");
        plus1.setOnAction(e -> advance(1));
        plus15.setOnAction(e -> advance(15));
        plus60.setOnAction(e -> advance(60));
        plus480.setOnAction(e -> advance(480));
        return new HBox(8, new Label("Simulated clock:"), clockLabel, plus1, plus15, plus60, plus480);
    }

    private VBox buildRuleListSection() {
        ruleList.setPrefHeight(130);
        Button toggleBtn = new Button("Enable / Disable");
        Button runNowBtn = new Button("Run now");
        Button deleteBtn = new Button("Delete");

        toggleBtn.setOnAction(e -> withSelectedRule(rule -> {
            rule.setEnabled(!rule.isEnabled());
            feedbackLabel.setText(rule.getName() + (rule.isEnabled() ? " enabled" : " disabled"));
        }));
        runNowBtn.setOnAction(e -> withSelectedRule(rule -> {
            engine.runNow(rule.getId());
            feedbackLabel.setText("Ran " + rule.getName() + " manually");
        }));
        deleteBtn.setOnAction(e -> withSelectedRule(rule -> {
            engine.removeRule(rule.getId());
            feedbackLabel.setText("Deleted " + rule.getName());
        }));
        return new VBox(6, new Label("Rules"), ruleList, new HBox(8, toggleBtn, runNowBtn, deleteBtn));
    }

    private VBox buildCreateRuleSection() {
        TextField nameField = new TextField();
        nameField.setPromptText("Rule name");

        TextField timeField = new TextField();
        timeField.setPromptText("Time HH:mm (optional)");
        timeField.setPrefWidth(160);

        conditionSensorBox.setPromptText("Sensor (optional)");
        ComboBox<Condition.Operator> operatorBox = new ComboBox<>();
        operatorBox.getItems().addAll(Condition.Operator.values());
        operatorBox.setValue(Condition.Operator.GREATER_THAN);
        TextField thresholdField = new TextField();
        thresholdField.setPromptText("Threshold");
        thresholdField.setPrefWidth(90);

        targetBox.setPromptText("Target device");
        ComboBox<String> actionBox = new ComboBox<>();
        actionBox.getItems().addAll(Action.TURN_ON, Action.TURN_OFF, Action.SET_TEMP);
        actionBox.setValue(Action.TURN_ON);
        TextField valueField = new TextField();
        valueField.setPromptText("Value (C for SET_TEMP)");
        valueField.setPrefWidth(150);

        TextField cooldownField = new TextField();
        cooldownField.setPromptText("Cooldown min");
        cooldownField.setPrefWidth(110);

        Button addBtn = new Button("Create Rule");
        addBtn.setOnAction(e -> {
            try {
                RuleBuilder builder = new RuleBuilder(nameField.getText());
                if (!timeField.getText().isBlank()) {
                    builder.atTime(LocalTime.parse(timeField.getText().trim()));
                }
                Device sensor = conditionSensorBox.getValue();
                if (sensor != null && !thresholdField.getText().isBlank()) {
                    builder.whenSensor(sensor.getId(), operatorBox.getValue(),
                            Double.parseDouble(thresholdField.getText().trim()));
                }
                if (targetBox.getValue() == null) {
                    throw new IllegalStateException("Choose a target device");
                }
                builder.then(new Action(targetBox.getValue().getId(), actionBox.getValue(), valueField.getText()));
                if (!cooldownField.getText().isBlank()) {
                    builder.cooldownMinutes(Integer.parseInt(cooldownField.getText().trim()));
                }
                AutomationRule rule = builder.build();
                engine.addRule(rule);
                nameField.clear();
                feedbackLabel.setText("Created via RuleBuilder: " + rule.getName());
                refreshAll();
            } catch (Exception ex) {
                feedbackLabel.setText("Cannot build rule: " + ex.getMessage());
            }
        });

        return new VBox(6,
                new Label("New rule (set a time, a sensor condition, or both)"),
                new HBox(8, nameField, timeField),
                new HBox(8, conditionSensorBox, operatorBox, thresholdField),
                new HBox(8, targetBox, actionBox, valueField, cooldownField),
                addBtn);
    }

    private HBox buildSensorReadingRow() {
        readingSensorBox.setPromptText("Sensor");
        TextField valueField = new TextField();
        valueField.setPromptText("Reading");
        valueField.setPrefWidth(90);
        Button sendBtn = new Button("Send reading");
        sendBtn.setOnAction(e -> {
            Device device = readingSensorBox.getValue();
            if (!(device instanceof Sensor)) {
                feedbackLabel.setText("Choose a sensor first.");
                return;
            }
            try {
                double value = Double.parseDouble(valueField.getText().trim());
                Sensor sensor = (Sensor) device;
                sensor.setSimulatedValue(value);
                engine.update(new SensorEvent(sensor.getId(), sensor.getName(), sensor.getSensorKind(), value));
                feedbackLabel.setText("Sent " + value + " from " + sensor.getName());
                refreshAll();
            } catch (NumberFormatException ex) {
                feedbackLabel.setText("Reading must be a number.");
            }
        });
        return new HBox(8, new Label("Simulate sensor:"), readingSensorBox, valueField, sendBtn);
    }

    private VBox buildHistorySection() {
        historyList.setPrefHeight(130);
        Button undoBtn = new Button("Undo last command");
        undoBtn.setOnAction(e -> {
            boolean done = history.undoLast();
            feedbackLabel.setText(done ? "Last command undone." : "Nothing to undo.");
        });
        return new VBox(6, new Label("Execution history (Command pattern)"), historyList, undoBtn);
    }

    private VBox buildScenarioSection() {
        TextArea output = new TextArea();
        output.setEditable(false);
        output.setPrefRowCount(8);
        Button runBtn = new Button("Run pattern scenarios");
        runBtn.setOnAction(e -> {
            output.clear();
            ScenarioRunner.runAll(line -> output.appendText(line + "\n"));
        });
        return new VBox(6, new Label("Demo scenarios (separate sandbox, does not touch your devices)"), runBtn, output);
    }

    // ------------------------------------------------------------ helpers

    private void advance(int minutes) {
        clock.advanceMinutes(minutes);
        feedbackLabel.setText("Clock advanced by " + minutes + " min");
        refreshAll();
    }

    private void withSelectedRule(java.util.function.Consumer<AutomationRule> action) {
        AutomationRule rule = ruleList.getSelectionModel().getSelectedItem();
        if (rule == null) {
            feedbackLabel.setText("Select a rule first.");
            return;
        }
        action.accept(rule);
        refreshAll();
    }

    private void refreshDeviceChoices() {
        Device target = targetBox.getValue();
        targetBox.getItems().setAll(catalog.getAllDevices());
        targetBox.setValue(target);

        Device cs = conditionSensorBox.getValue();
        Device rs = readingSensorBox.getValue();
        conditionSensorBox.getItems().clear();
        readingSensorBox.getItems().clear();
        for (Device d : catalog.getAllDevices()) {
            if (d instanceof Sensor) {
                conditionSensorBox.getItems().add(d);
                readingSensorBox.getItems().add(d);
            }
        }
        conditionSensorBox.setValue(cs);
        readingSensorBox.setValue(rs);
    }

    private void refreshAll() {
        clockLabel.setText(clock.now().format(DateTimeFormatter.ofPattern("EEE dd/MM HH:mm")));
        int selected = ruleList.getSelectionModel().getSelectedIndex();
        ruleList.getItems().setAll(engine.getRules());
        if (selected >= 0 && selected < ruleList.getItems().size()) {
            ruleList.getSelectionModel().select(selected);
        }
        refreshHistory();
    }

    private void refreshHistory() {
        historyList.getItems().setAll(history.getLog());
        historyList.scrollTo(historyList.getItems().size() - 1);
    }
}
