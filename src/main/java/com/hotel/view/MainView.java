package com.hotel.view;

import com.hotel.model.User;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

/**
 * Main View - Dashboard with navigation
 */
public class MainView {

    private Stage primaryStage;
    private User currentUser;
    private BorderPane root;
    private StackPane contentArea;

    public MainView(Stage primaryStage, User currentUser) {
        this.primaryStage = primaryStage;
        this.currentUser = currentUser;
    }

    public Scene createScene() {
        root = new BorderPane();
        root.getStyleClass().add("root");

        // Top menu bar
        MenuBar menuBar = createMenuBar();
        root.setTop(menuBar);

        // Left navigation panel
        VBox navigationPanel = createNavigationPanel();
        root.setLeft(navigationPanel);

        // Center content area
        contentArea = new StackPane();
        contentArea.setPadding(new Insets(20));

        // Show dashboard by default
        showDashboard();

        root.setCenter(contentArea);

        Scene scene = new Scene(root, 1400, 800);
        scene.getStylesheets().add(getClass().getResource("/css/bootstrap-style.css").toExternalForm());

        return scene;
    }

    private MenuBar createMenuBar() {
        MenuBar menuBar = new MenuBar();
        menuBar.getStyleClass().add("menu-bar");

        // File menu
        Menu fileMenu = new Menu("File");
        MenuItem logoutItem = new MenuItem("Logout");
        logoutItem.setOnAction(e -> handleLogout());
        MenuItem exitItem = new MenuItem("Exit");
        exitItem.setOnAction(e -> primaryStage.close());
        fileMenu.getItems().addAll(logoutItem, new SeparatorMenuItem(), exitItem);

        // Help menu
        Menu helpMenu = new Menu("Help");
        MenuItem aboutItem = new MenuItem("About");
        aboutItem.setOnAction(e -> showAbout());
        helpMenu.getItems().add(aboutItem);

        menuBar.getMenus().addAll(fileMenu, helpMenu);

        return menuBar;
    }

    private VBox createNavigationPanel() {
        VBox navPanel = new VBox(10);
        navPanel.setPadding(new Insets(20));
        navPanel.setStyle("-fx-background-color: #343a40; -fx-min-width: 200px;");

        // User info
        Label userLabel = new Label("Welcome,");
        userLabel.setStyle("-fx-text-fill: #adb5bd; -fx-font-size: 12px;");

        Label nameLabel = new Label(currentUser.getFullName());
        nameLabel.setStyle("-fx-text-fill: white; -fx-font-size: 16px; -fx-font-weight: bold;");

        VBox userInfo = new VBox(5, userLabel, nameLabel);
        userInfo.setPadding(new Insets(0, 0, 20, 0));

        // Navigation buttons
        Button dashboardBtn = createNavButton("Dashboard", "📊");
        dashboardBtn.setOnAction(e -> showDashboard());

        Button roomsBtn = createNavButton("Rooms", "🛏️");
        roomsBtn.setOnAction(e -> showRooms());

        Button customersBtn = createNavButton("Customers", "👥");
        customersBtn.setOnAction(e -> showCustomers());

        Button bookingsBtn = createNavButton("Bookings", "📅");
        bookingsBtn.setOnAction(e -> showBookings());

        navPanel.getChildren().addAll(
                userInfo,
                new Separator(),
                dashboardBtn,
                roomsBtn,
                customersBtn,
                bookingsBtn);

        return navPanel;
    }

    private Button createNavButton(String text, String icon) {
        Button btn = new Button(icon + "  " + text);
        btn.getStyleClass().addAll("btn", "btn-light");
        btn.setPrefWidth(160);
        btn.setPrefHeight(40);
        btn.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
        btn.setStyle("-fx-background-color: transparent; -fx-text-fill: white; -fx-border-color: transparent;");

        btn.setOnMouseEntered(e -> btn.setStyle(
                "-fx-background-color: #495057; -fx-text-fill: white; -fx-border-color: transparent;"));
        btn.setOnMouseExited(e -> btn.setStyle(
                "-fx-background-color: transparent; -fx-text-fill: white; -fx-border-color: transparent;"));

        return btn;
    }

    private void showDashboard() {
        DashboardView dashboardView = new DashboardView();
        contentArea.getChildren().setAll(dashboardView.getView());
    }

    private void showRooms() {
        RoomView roomView = new RoomView();
        contentArea.getChildren().setAll(roomView.getView());
    }

    private void showCustomers() {
        CustomerView customerView = new CustomerView();
        contentArea.getChildren().setAll(customerView.getView());
    }

    private void showBookings() {
        BookingView bookingView = new BookingView();
        contentArea.getChildren().setAll(bookingView.getView());
    }

    private void handleLogout() {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Logout");
        alert.setHeaderText("Confirm Logout");
        alert.setContentText("Are you sure you want to logout?");

        alert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                LoginView loginView = new LoginView(primaryStage);
                Scene loginScene = loginView.createScene();
                primaryStage.setScene(loginScene);
                primaryStage.setTitle("Hotel Management System - Login");
            }
        });
    }

    private void showAbout() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("About");
        alert.setHeaderText("Hotel Management System");
        alert.setContentText("Version 1.0\n\nA simple hotel management application built with JavaFX.\n\n" +
                "Features:\n" +
                "• Room Management\n" +
                "• Customer Management\n" +
                "• Booking & Billing\n" +
                "• Check-in/Check-out");
        alert.showAndWait();
    }
}
