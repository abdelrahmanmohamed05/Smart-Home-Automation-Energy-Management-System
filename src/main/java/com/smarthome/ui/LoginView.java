package com.smarthome.ui;

import com.smarthome.security.SessionManager;
import com.smarthome.security.User;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

public class LoginView {
    private VBox root;
    private TextField usernameField;
    private PasswordField passwordField;
    private Button loginButton;
    private Label messageLabel;

    public LoginView() {
        this(null);
    }

    public LoginView(Runnable onLoginSuccess) {
        root = new VBox(10);
        root.setPadding(new Insets(20));
        root.setAlignment(Pos.CENTER);

        Label titleLabel = new Label("Smart Home Login");

        usernameField = new TextField();
        usernameField.setPromptText("Username");
        usernameField.setMaxWidth(220);

        passwordField = new PasswordField();
        passwordField.setPromptText("Password");
        passwordField.setMaxWidth(220);

        loginButton = new Button("Login");
        messageLabel = new Label();

        loginButton.setOnAction(event -> {
            String username = usernameField.getText();
            String password = passwordField.getText();

            boolean success = SessionManager.getInstance().login(username, password);
            if (success) {
                User user = SessionManager.getInstance().getCurrentUser();
                messageLabel.setText("Welcome, " + user.getUsername() + " (" + user.getRole() + ")");
                if (onLoginSuccess != null) {
                    onLoginSuccess.run();
                }
            } else {
                messageLabel.setText("Invalid username or password!");
            }
        });

        root.getChildren().addAll(titleLabel, usernameField, passwordField, loginButton, messageLabel);
    }

    public Parent getView() {
        return root;
    }
}
