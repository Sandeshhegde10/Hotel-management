package com.hotel;

import com.hotel.util.DatabaseConfig;
import com.hotel.view.LoginView;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;

/**
 * Main Application Entry Point
 */
public class Main extends Application {

    @Override
    public void start(Stage primaryStage) {
        try {
            // Test database connection
            if (!DatabaseConfig.testConnection()) {
                showDatabaseError();
                return;
            }

            // Initialize login view
            LoginView loginView = new LoginView(primaryStage);
            Scene loginScene = loginView.createScene();

            primaryStage.setTitle("Hotel Management System - Login");
            primaryStage.setScene(loginScene);
            primaryStage.setMinWidth(1000);
            primaryStage.setMinHeight(600);
            primaryStage.show();

        } catch (Exception e) {
            e.printStackTrace();
            showError("Application Error", "Failed to start the application: " + e.getMessage());
        }
    }

    private void showDatabaseError() {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Database Connection Error");
        alert.setHeaderText("Cannot Connect to Database");
        alert.setContentText(
                "Failed to connect to the MySQL database.\n\n" +
                        "Please ensure:\n" +
                        "1. MySQL server is running\n" +
                        "2. Database 'hotel_management' exists\n" +
                        "3. Database credentials in DatabaseConfig.java are correct\n" +
                        "4. MySQL Connector/J is in the classpath\n\n" +
                        "Run the database/schema.sql script to create the database.");
        alert.showAndWait();
    }

    private void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText("Error");
        alert.setContentText(message);
        alert.showAndWait();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
