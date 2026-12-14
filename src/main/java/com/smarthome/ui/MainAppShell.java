package com.smarthome.ui;

import com.smarthome.devices.DeviceCatalog;
import com.smarthome.security.AccessControlProxy;
import com.smarthome.security.DeviceControl;
import com.smarthome.security.Household;
import com.smarthome.security.RealDevice;
import com.smarthome.security.Role;
import com.smarthome.security.SessionManager;
import com.smarthome.security.User;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class MainAppShell extends Application {
    private Stage primaryStage;
    private DeviceControl livingRoomLight;

    @Override
    public void start(Stage primaryStage) {
        this.primaryStage = primaryStage;
        this.livingRoomLight = new AccessControlProxy(new RealDevice("Living Room Light"));

        setupSampleHousehold();

        primaryStage.setTitle("Smart Home Automation System");
        showLoginScreen();
        primaryStage.show();
    }

    private void setupSampleHousehold() {
        Household household = new Household("My Smart Home");
        household.addUser(new User("admin", "1234", Role.ADMIN));
        household.addUser(new User("member", "1234", Role.MEMBER));
        household.addUser(new User("guest", "1234", Role.GUEST));
        SessionManager.getInstance().setCurrentHousehold(household);
    }

    private void showLoginScreen() {
        LoginView loginView = new LoginView(this::showMainShell);
        primaryStage.setScene(new Scene(loginView.getView(), 400, 300));
    }

    private void showMainShell() {
        User currentUser = SessionManager.getInstance().getCurrentUser();

        BorderPane root = new BorderPane();


        Label userLabel = new Label("Logged in as: " + currentUser.getUsername() + " (" + currentUser.getRole() + ")");
        Button logoutButton = new Button("Logout");
        logoutButton.setOnAction(e -> {
            SessionManager.getInstance().logout();
            showLoginScreen();
        });
        HBox topBar = new HBox(15, userLabel, logoutButton);
        topBar.setPadding(new Insets(10));
        topBar.setAlignment(Pos.CENTER_LEFT);
        root.setTop(topBar);


        Button dashboardBtn = new Button("Dashboard");
        Button devicesBtn = new Button("Devices");
        Button accessDemoBtn = new Button("Access Proxy Demo");
        Button roomsBtn = new Button("Rooms & Scenes");
        Button rulesBtn = new Button("Rules");
        Button energyBtn = new Button("Energy Report");

        VBox menu = new VBox(10, dashboardBtn, devicesBtn, accessDemoBtn, roomsBtn, rulesBtn, energyBtn);
        menu.setPadding(new Insets(10));
        root.setLeft(menu);

        Label centerLabel = new Label("Welcome to " + SessionManager.getInstance().getCurrentHousehold().getName());
        root.setCenter(centerLabel);

        DeviceCatalog catalog = new DeviceCatalog();
        DevicesView devicesView = new DevicesView(catalog);
        RoomsAndScenesView roomsAndScenesView = new RoomsAndScenesView(catalog);
        EnergyReportView energyView = new EnergyReportView(catalog);
        DashboardView dashboardView = new DashboardView();

        dashboardBtn.setOnAction(e -> root.setCenter(dashboardView.getView()));
        devicesBtn.setOnAction(e -> root.setCenter(devicesView.getView()));
        accessDemoBtn.setOnAction(e -> root.setCenter(createDevicesDemoPane()));
        roomsBtn.setOnAction(e -> root.setCenter(roomsAndScenesView.getView()));
        rulesBtn.setOnAction(e -> root.setCenter(new Label("Rules View (Coming soon)")));
        energyBtn.setOnAction(e -> root.setCenter(energyView.getView()));

        primaryStage.setScene(new Scene(root, 820, 480));
    }

    private VBox createDevicesDemoPane() {
        Label statusLabel = new Label(livingRoomLight.getStatus());
        Button onBtn = new Button("Turn ON");
        Button offBtn = new Button("Turn OFF");
        TextField settingField = new TextField();
        settingField.setPromptText("New setting (e.g. Warm 70%)");
        settingField.setMaxWidth(200);
        Button settingBtn = new Button("Change Setting");
        Label feedbackLabel = new Label();

        onBtn.setOnAction(e -> {
            livingRoomLight.turnOn();
            statusLabel.setText(livingRoomLight.getStatus());
            feedbackLabel.setText("Checked Turn ON via AccessControlProxy (see console for details).");
        });

        offBtn.setOnAction(e -> {
            livingRoomLight.turnOff();
            statusLabel.setText(livingRoomLight.getStatus());
            feedbackLabel.setText("Checked Turn OFF via AccessControlProxy (see console for details).");
        });

        settingBtn.setOnAction(e -> {
            livingRoomLight.changeSettings(settingField.getText());
            statusLabel.setText(livingRoomLight.getStatus());
            feedbackLabel.setText("Checked Change Setting via AccessControlProxy (see console for details).");
        });

        VBox box = new VBox(10, statusLabel, new HBox(10, onBtn, offBtn), settingField, settingBtn, feedbackLabel);
        box.setPadding(new Insets(15));
        return box;
    }

    public static void main(String[] args) {
        launch(args);
    }
}
