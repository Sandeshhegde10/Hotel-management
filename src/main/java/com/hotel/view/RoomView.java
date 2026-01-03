package com.hotel.view;

import com.hotel.dao.RoomDAO;
import com.hotel.model.Room;
import com.hotel.util.AlertUtil;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.stage.Modality;
import javafx.stage.Stage;

/**
 * Room Management View
 */
public class RoomView {

    private RoomDAO roomDAO;
    private TableView<Room> roomTable;
    private ObservableList<Room> roomList;

    public RoomView() {
        this.roomDAO = new RoomDAO();
        this.roomList = FXCollections.observableArrayList();
    }

    public VBox getView() {
        VBox mainContainer = new VBox(20);
        mainContainer.setPadding(new Insets(20));

        // Header
        HBox header = createHeader();

        // Filter section
        HBox filterSection = createFilterSection();

        // Table
        roomTable = createRoomTable();
        loadRooms();

        // Actions section
        HBox actionsSection = createActionsSection();

        mainContainer.getChildren().addAll(header, filterSection, roomTable, actionsSection);

        return mainContainer;
    }

    private HBox createHeader() {
        HBox header = new HBox(20);
        header.setAlignment(Pos.CENTER_LEFT);

        Label titleLabel = new Label("Room Management");
        titleLabel.getStyleClass().add("label-heading");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button addButton = new Button("+ Add New Room");
        addButton.getStyleClass().addAll("btn", "btn-primary");
        addButton.setOnAction(e -> showAddRoomDialog());

        header.getChildren().addAll(titleLabel, spacer, addButton);

        return header;
    }

    private HBox createFilterSection() {
        HBox filterBox = new HBox(15);
        filterBox.setAlignment(Pos.CENTER_LEFT);
        filterBox.setPadding(new Insets(10));
        filterBox.getStyleClass().add("card");

        Label filterLabel = new Label("Filter by Status:");

        ComboBox<String> statusFilter = new ComboBox<>();
        statusFilter.getItems().addAll("All", "AVAILABLE", "BOOKED", "OCCUPIED", "MAINTENANCE");
        statusFilter.setValue("All");
        statusFilter.getStyleClass().add("combo-box");
        statusFilter.setOnAction(e -> {
            String selected = statusFilter.getValue();
            if (selected.equals("All")) {
                loadRooms();
            } else {
                loadRoomsByStatus(selected);
            }
        });

        Button refreshButton = new Button("🔄 Refresh");
        refreshButton.getStyleClass().addAll("btn", "btn-secondary");
        refreshButton.setOnAction(e -> loadRooms());

        filterBox.getChildren().addAll(filterLabel, statusFilter, refreshButton);

        return filterBox;
    }

    private TableView<Room> createRoomTable() {
        TableView<Room> table = new TableView<>();
        table.getStyleClass().add("table-view");
        table.setItems(roomList);

        TableColumn<Room, String> roomNumberCol = new TableColumn<>("Room Number");
        roomNumberCol.setCellValueFactory(new PropertyValueFactory<>("roomNumber"));
        roomNumberCol.setPrefWidth(120);

        TableColumn<Room, String> roomTypeCol = new TableColumn<>("Room Type");
        roomTypeCol.setCellValueFactory(new PropertyValueFactory<>("roomType"));
        roomTypeCol.setPrefWidth(150);

        TableColumn<Room, Double> priceCol = new TableColumn<>("Price/Night");
        priceCol.setCellValueFactory(new PropertyValueFactory<>("pricePerNight"));
        priceCol.setPrefWidth(120);
        priceCol.setCellFactory(column -> new TableCell<Room, Double>() {
            @Override
            protected void updateItem(Double price, boolean empty) {
                super.updateItem(price, empty);
                if (empty || price == null) {
                    setText(null);
                } else {
                    setText(String.format("₹%.2f", price));
                }
            }
        });

        TableColumn<Room, Integer> capacityCol = new TableColumn<>("Capacity");
        capacityCol.setCellValueFactory(new PropertyValueFactory<>("capacity"));
        capacityCol.setPrefWidth(100);

        TableColumn<Room, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(new PropertyValueFactory<>("status"));
        statusCol.setPrefWidth(120);
        statusCol.setCellFactory(column -> new TableCell<Room, String>() {
            @Override
            protected void updateItem(String status, boolean empty) {
                super.updateItem(status, empty);
                if (empty || status == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(status);
                    switch (status) {
                        case "AVAILABLE":
                            setStyle("-fx-text-fill: #28a745; -fx-font-weight: bold;");
                            break;
                        case "BOOKED":
                            setStyle("-fx-text-fill: #ffc107; -fx-font-weight: bold;");
                            break;
                        case "OCCUPIED":
                            setStyle("-fx-text-fill: #dc3545; -fx-font-weight: bold;");
                            break;
                        default:
                            setStyle("-fx-text-fill: #6c757d; -fx-font-weight: bold;");
                    }
                }
            }
        });

        TableColumn<Room, String> descriptionCol = new TableColumn<>("Description");
        descriptionCol.setCellValueFactory(new PropertyValueFactory<>("description"));
        descriptionCol.setPrefWidth(250);

        table.getColumns().addAll(roomNumberCol, roomTypeCol, priceCol, capacityCol, statusCol, descriptionCol);

        return table;
    }

    private HBox createActionsSection() {
        HBox actionsBox = new HBox(15);
        actionsBox.setAlignment(Pos.CENTER_RIGHT);
        actionsBox.setPadding(new Insets(10));

        Button editButton = new Button("Edit Room");
        editButton.getStyleClass().addAll("btn", "btn-info");
        editButton.setOnAction(e -> {
            Room selected = roomTable.getSelectionModel().getSelectedItem();
            if (selected != null) {
                showEditRoomDialog(selected);
            } else {
                AlertUtil.showWarning("No Selection", "Please select a room to edit.");
            }
        });

        Button deleteButton = new Button("Delete Room");
        deleteButton.getStyleClass().addAll("btn", "btn-danger");
        deleteButton.setOnAction(e -> {
            Room selected = roomTable.getSelectionModel().getSelectedItem();
            if (selected != null) {
                handleDeleteRoom(selected);
            } else {
                AlertUtil.showWarning("No Selection", "Please select a room to delete.");
            }
        });

        actionsBox.getChildren().addAll(editButton, deleteButton);

        return actionsBox;
    }

    private void loadRooms() {
        roomList.clear();
        roomList.addAll(roomDAO.getAllRooms());
    }

    private void loadRoomsByStatus(String status) {
        roomList.clear();
        roomList.addAll(roomDAO.getRoomsByStatus(status));
    }

    private void showAddRoomDialog() {
        Stage dialog = new Stage();
        dialog.initModality(Modality.APPLICATION_MODAL);
        dialog.setTitle("Add New Room");

        VBox dialogContent = createRoomForm(null, dialog);

        Scene scene = new Scene(dialogContent, 500, 550);
        scene.getStylesheets().add(getClass().getResource("/css/bootstrap-style.css").toExternalForm());
        dialog.setScene(scene);
        dialog.showAndWait();
    }

    private void showEditRoomDialog(Room room) {
        Stage dialog = new Stage();
        dialog.initModality(Modality.APPLICATION_MODAL);
        dialog.setTitle("Edit Room");

        VBox dialogContent = createRoomForm(room, dialog);

        Scene scene = new Scene(dialogContent, 500, 550);
        scene.getStylesheets().add(getClass().getResource("/css/bootstrap-style.css").toExternalForm());
        dialog.setScene(scene);
        dialog.showAndWait();
    }

    private VBox createRoomForm(Room room, Stage dialog) {
        VBox form = new VBox(15);
        form.setPadding(new Insets(30));
        form.getStyleClass().add("card");

        boolean isEdit = (room != null);

        // Room Number
        Label roomNumberLabel = new Label("Room Number:");
        TextField roomNumberField = new TextField(isEdit ? room.getRoomNumber() : "");
        roomNumberField.setPromptText("e.g., 101");

        // Room Type
        Label roomTypeLabel = new Label("Room Type:");
        ComboBox<String> roomTypeCombo = new ComboBox<>();
        roomTypeCombo.getItems().addAll("Standard Single", "Standard Double", "Deluxe", "Suite", "Presidential Suite");
        roomTypeCombo.setValue(isEdit ? room.getRoomType() : "Standard Single");

        // Price
        Label priceLabel = new Label("Price per Night (₹):");
        TextField priceField = new TextField(isEdit ? String.valueOf(room.getPricePerNight()) : "");
        priceField.setPromptText("e.g., 2500.00");

        // Capacity
        Label capacityLabel = new Label("Capacity (guests):");
        Spinner<Integer> capacitySpinner = new Spinner<>(1, 10, isEdit ? room.getCapacity() : 2);

        // Status
        Label statusLabel = new Label("Status:");
        ComboBox<String> statusCombo = new ComboBox<>();
        statusCombo.getItems().addAll("AVAILABLE", "BOOKED", "OCCUPIED", "MAINTENANCE");
        statusCombo.setValue(isEdit ? room.getStatus() : "AVAILABLE");

        // Description
        Label descriptionLabel = new Label("Description:");
        TextArea descriptionArea = new TextArea(isEdit ? room.getDescription() : "");
        descriptionArea.setPromptText("Enter room description...");
        descriptionArea.setPrefRowCount(3);

        // Buttons
        HBox buttonBox = new HBox(15);
        buttonBox.setAlignment(Pos.CENTER_RIGHT);

        Button saveButton = new Button(isEdit ? "Update" : "Add");
        saveButton.getStyleClass().addAll("btn", "btn-primary");
        saveButton.setOnAction(e -> {
            if (validateRoomForm(roomNumberField, priceField)) {
                Room newRoom = new Room();
                if (isEdit) {
                    newRoom.setRoomId(room.getRoomId());
                }
                newRoom.setRoomNumber(roomNumberField.getText().trim());
                newRoom.setRoomType(roomTypeCombo.getValue());
                newRoom.setPricePerNight(Double.parseDouble(priceField.getText().trim()));
                newRoom.setCapacity(capacitySpinner.getValue());
                newRoom.setStatus(statusCombo.getValue());
                newRoom.setDescription(descriptionArea.getText().trim());

                boolean success = isEdit ? roomDAO.updateRoom(newRoom) : roomDAO.addRoom(newRoom);

                if (success) {
                    AlertUtil.showSuccess("Success", "Room " + (isEdit ? "updated" : "added") + " successfully!");
                    loadRooms();
                    dialog.close();
                } else {
                    AlertUtil.showError("Error", "Failed to " + (isEdit ? "update" : "add") + " room.");
                }
            }
        });

        Button cancelButton = new Button("Cancel");
        cancelButton.getStyleClass().addAll("btn", "btn-secondary");
        cancelButton.setOnAction(e -> dialog.close());

        buttonBox.getChildren().addAll(saveButton, cancelButton);

        form.getChildren().addAll(
                roomNumberLabel, roomNumberField,
                roomTypeLabel, roomTypeCombo,
                priceLabel, priceField,
                capacityLabel, capacitySpinner,
                statusLabel, statusCombo,
                descriptionLabel, descriptionArea,
                buttonBox);

        return form;
    }

    private boolean validateRoomForm(TextField roomNumberField, TextField priceField) {
        if (roomNumberField.getText().trim().isEmpty()) {
            AlertUtil.showWarning("Validation Error", "Room number is required.");
            return false;
        }

        try {
            double price = Double.parseDouble(priceField.getText().trim());
            if (price <= 0) {
                AlertUtil.showWarning("Validation Error", "Price must be greater than 0.");
                return false;
            }
        } catch (NumberFormatException e) {
            AlertUtil.showWarning("Validation Error", "Invalid price format.");
            return false;
        }

        return true;
    }

    private void handleDeleteRoom(Room room) {
        if (AlertUtil.showConfirmation("Delete Room",
                "Are you sure you want to delete room " + room.getRoomNumber() + "?")) {

            if (roomDAO.deleteRoom(room.getRoomId())) {
                AlertUtil.showSuccess("Success", "Room deleted successfully!");
                loadRooms();
            } else {
                AlertUtil.showError("Error", "Failed to delete room. It may have active bookings.");
            }
        }
    }
}
