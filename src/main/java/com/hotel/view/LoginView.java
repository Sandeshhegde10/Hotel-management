package com.hotel.view;

import com.hotel.dao.UserDAO;
import com.hotel.model.User;
import com.hotel.util.AlertUtil;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

/**
 * Login View
 */
public class LoginView {

    private Stage primaryStage;
    private UserDAO userDAO;

    public LoginView(Stage primaryStage) {
        this.primaryStage = primaryStage;
        this.userDAO = new UserDAO();
    }

    public Scene createScene() {
        // Main container
        BorderPane root = new BorderPane();
        root.getStyleClass().add("root");

        // Login card
        VBox loginCard = createLoginCard();

        // Center the login card
        StackPane centerPane = new StackPane(loginCard);
        centerPane.setAlignment(Pos.CENTER);
        centerPane.setPadding(new Insets(50));

        root.setCenter(centerPane);

        Scene scene = new Scene(root, 1000, 600);
        scene.getStylesheets().add(getClass().getResource("/css/bootstrap-style.css").toExternalForm());

        return scene;
    }

    private VBox createLoginCard() {
        VBox card = new VBox(20);
        card.getStyleClass().add("card");
        card.setMaxWidth(400);
        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(40));

        // Title
        Label titleLabel = new Label("Hotel Management System");
        titleLabel.getStyleClass().addAll("label-heading");
        titleLabel.setStyle("-fx-text-fill: #007bff;");

        Label subtitleLabel = new Label("Admin Login");
        subtitleLabel.getStyleClass().add("label-subheading");

        // Username field
        VBox usernameGroup = new VBox(8);
        Label usernameLabel = new Label("Username");
        usernameLabel.getStyleClass().add("label");
        TextField usernameField = new TextField();
        usernameField.getStyleClass().add("text-field");
        usernameField.setPromptText("Enter username");
        usernameField.setPrefHeight(40);
        usernameGroup.getChildren().addAll(usernameLabel, usernameField);

        // Password field
        VBox passwordGroup = new VBox(8);
        Label passwordLabel = new Label("Password");
        passwordLabel.getStyleClass().add("label");
        PasswordField passwordField = new PasswordField();
        passwordField.getStyleClass().add("password-field");
        passwordField.setPromptText("Enter password");
        passwordField.setPrefHeight(40);
        passwordGroup.getChildren().addAll(passwordLabel, passwordField);

        // Login button
        Button loginButton = new Button("Login");
        loginButton.getStyleClass().addAll("btn", "btn-primary");
        loginButton.setPrefWidth(200);
        loginButton.setPrefHeight(45);
        loginButton.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        // Login action
        loginButton.setOnAction(e -> handleLogin(usernameField.getText(), passwordField.getText()));

        // Allow Enter key to login
        passwordField.setOnAction(e -> handleLogin(usernameField.getText(), passwordField.getText()));

        // Default credentials hint
        Label hintLabel = new Label("Default: admin / admin123");
        hintLabel.getStyleClass().add("label-muted");
        hintLabel.setStyle("-fx-font-size: 12px;");

        card.getChildren().addAll(
                titleLabel,
                subtitleLabel,
                new Separator(),
                usernameGroup,
                passwordGroup,
                loginButton,
                hintLabel);

        return card;
    }

    private void handleLogin(String username, String password) {
        if (username.isEmpty() || password.isEmpty()) {
            AlertUtil.showWarning("Login Failed", "Please enter both username and password.");
            return;
        }

        User user = userDAO.authenticate(username, password);

        if (user != null) {
            // Login successful
            MainView mainView = new MainView(primaryStage, user);
            Scene mainScene = mainView.createScene();
            primaryStage.setScene(mainScene);
            primaryStage.setTitle("Hotel Management System - " + user.getFullName());
        } else {
            AlertUtil.showError("Login Failed", "Invalid username or password.");
        }
    }
}
