package com.hotel.view;

import com.hotel.dao.BookingDAO;
import com.hotel.dao.CustomerDAO;
import com.hotel.dao.RoomDAO;
import com.hotel.model.Booking;
import com.hotel.model.Customer;
import com.hotel.model.Room;
import com.hotel.util.AlertUtil;
import com.hotel.util.Util;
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

import java.time.LocalDate;

/**
 * Booking Management View
 */
public class BookingView {

    private BookingDAO bookingDAO;
    private RoomDAO roomDAO;
    private CustomerDAO customerDAO;
    private TableView<Booking> bookingTable;
    private ObservableList<Booking> bookingList;

    public BookingView() {
        this.bookingDAO = new BookingDAO();
        this.roomDAO = new RoomDAO();
        this.customerDAO = new CustomerDAO();
        this.bookingList = FXCollections.observableArrayList();
    }

    public VBox getView() {
        VBox mainContainer = new VBox(20);
        mainContainer.setPadding(new Insets(20));

        // Header
        HBox header = createHeader();

        // Filter section
        HBox filterSection = createFilterSection();

        // Table
        bookingTable = createBookingTable();
        loadBookings();

        // Actions section
        HBox actionsSection = createActionsSection();

        mainContainer.getChildren().addAll(header, filterSection, bookingTable, actionsSection);

        return mainContainer;
    }

    private HBox createHeader() {
        HBox header = new HBox(20);
        header.setAlignment(Pos.CENTER_LEFT);

        Label titleLabel = new Label("Booking Management");
        titleLabel.getStyleClass().add("label-heading");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button addButton = new Button("+ New Booking");
        addButton.getStyleClass().addAll("btn", "btn-primary");
        addButton.setOnAction(e -> showNewBookingDialog());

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
        statusFilter.getItems().addAll("All", "BOOKED", "CHECKED_IN", "CHECKED_OUT", "CANCELLED");
        statusFilter.setValue("All");
        statusFilter.getStyleClass().add("combo-box");
        statusFilter.setOnAction(e -> {
            String selected = statusFilter.getValue();
            if (selected.equals("All")) {
                loadBookings();
            } else {
                loadBookingsByStatus(selected);
            }
        });

        Button refreshButton = new Button("🔄 Refresh");
        refreshButton.getStyleClass().addAll("btn", "btn-secondary");
        refreshButton.setOnAction(e -> loadBookings());

        filterBox.getChildren().addAll(filterLabel, statusFilter, refreshButton);

        return filterBox;
    }

    private TableView<Booking> createBookingTable() {
        TableView<Booking> table = new TableView<>();
        table.getStyleClass().add("table-view");
        table.setItems(bookingList);

        TableColumn<Booking, Integer> idCol = new TableColumn<>("Booking ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("bookingId"));
        idCol.setPrefWidth(100);

        TableColumn<Booking, String> customerCol = new TableColumn<>("Customer");
        customerCol.setCellValueFactory(new PropertyValueFactory<>("customerName"));
        customerCol.setPrefWidth(150);

        TableColumn<Booking, String> roomCol = new TableColumn<>("Room");
        roomCol.setCellValueFactory(new PropertyValueFactory<>("roomNumber"));
        roomCol.setPrefWidth(80);

        TableColumn<Booking, String> roomTypeCol = new TableColumn<>("Room Type");
        roomTypeCol.setCellValueFactory(new PropertyValueFactory<>("roomType"));
        roomTypeCol.setPrefWidth(130);

        TableColumn<Booking, LocalDate> checkInCol = new TableColumn<>("Check-in");
        checkInCol.setCellValueFactory(new PropertyValueFactory<>("checkInDate"));
        checkInCol.setPrefWidth(100);

        TableColumn<Booking, LocalDate> checkOutCol = new TableColumn<>("Check-out");
        checkOutCol.setCellValueFactory(new PropertyValueFactory<>("expectedCheckOutDate"));
        checkOutCol.setPrefWidth(100);

        TableColumn<Booking, Integer> guestsCol = new TableColumn<>("Guests");
        guestsCol.setCellValueFactory(new PropertyValueFactory<>("numberOfGuests"));
        guestsCol.setPrefWidth(70);

        TableColumn<Booking, Double> amountCol = new TableColumn<>("Total Amount");
        amountCol.setCellValueFactory(new PropertyValueFactory<>("totalAmount"));
        amountCol.setPrefWidth(120);
        amountCol.setCellFactory(column -> new TableCell<Booking, Double>() {
            @Override
            protected void updateItem(Double amount, boolean empty) {
                super.updateItem(amount, empty);
                if (empty || amount == null) {
                    setText(null);
                } else {
                    setText(String.format("₹%.2f", amount));
                }
            }
        });

        TableColumn<Booking, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(new PropertyValueFactory<>("status"));
        statusCol.setPrefWidth(120);
        statusCol.setCellFactory(column -> new TableCell<Booking, String>() {
            @Override
            protected void updateItem(String status, boolean empty) {
                super.updateItem(status, empty);
                if (empty || status == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(status);
                    switch (status) {
                        case "BOOKED":
                            setStyle("-fx-text-fill: #ffc107; -fx-font-weight: bold;");
                            break;
                        case "CHECKED_IN":
                            setStyle("-fx-text-fill: #28a745; -fx-font-weight: bold;");
                            break;
                        case "CHECKED_OUT":
                            setStyle("-fx-text-fill: #17a2b8; -fx-font-weight: bold;");
                            break;
                        case "CANCELLED":
                            setStyle("-fx-text-fill: #dc3545; -fx-font-weight: bold;");
                            break;
                        default:
                            setStyle("-fx-text-fill: #6c757d; -fx-font-weight: bold;");
                    }
                }
            }
        });

        table.getColumns().addAll(idCol, customerCol, roomCol, roomTypeCol, checkInCol,
                checkOutCol, guestsCol, amountCol, statusCol);

        return table;
    }

    private HBox createActionsSection() {
        HBox actionsBox = new HBox(15);
        actionsBox.setAlignment(Pos.CENTER_RIGHT);
        actionsBox.setPadding(new Insets(10));

        Button checkInButton = new Button("Check-in");
        checkInButton.getStyleClass().addAll("btn", "btn-success");
        checkInButton.setOnAction(e -> {
            Booking selected = bookingTable.getSelectionModel().getSelectedItem();
            if (selected != null) {
                handleCheckIn(selected);
            } else {
                AlertUtil.showWarning("No Selection", "Please select a booking.");
            }
        });

        Button checkOutButton = new Button("Check-out");
        checkOutButton.getStyleClass().addAll("btn", "btn-info");
        checkOutButton.setOnAction(e -> {
            Booking selected = bookingTable.getSelectionModel().getSelectedItem();
            if (selected != null) {
                handleCheckOut(selected);
            } else {
                AlertUtil.showWarning("No Selection", "Please select a booking.");
            }
        });

        Button viewButton = new Button("View Details");
        viewButton.getStyleClass().addAll("btn", "btn-secondary");
        viewButton.setOnAction(e -> {
            Booking selected = bookingTable.getSelectionModel().getSelectedItem();
            if (selected != null) {
                showBookingDetails(selected);
            } else {
                AlertUtil.showWarning("No Selection", "Please select a booking.");
            }
        });

        actionsBox.getChildren().addAll(checkInButton, checkOutButton, viewButton);

        return actionsBox;
    }

    private void loadBookings() {
        bookingList.clear();
        bookingList.addAll(bookingDAO.getAllBookings());
    }

    private void loadBookingsByStatus(String status) {
        bookingList.clear();
        bookingList.addAll(bookingDAO.getBookingsByStatus(status));
    }

    private void showNewBookingDialog() {
        Stage dialog = new Stage();
        dialog.initModality(Modality.APPLICATION_MODAL);
        dialog.setTitle("New Booking");

        VBox form = new VBox(15);
        form.setPadding(new Insets(30));
        form.getStyleClass().add("card");

        // Customer selection
        Label customerLabel = new Label("Select Customer:");
        ComboBox<Customer> customerCombo = new ComboBox<>();
        customerCombo.getItems().addAll(customerDAO.getAllCustomers());
        customerCombo.setPrefWidth(400);

        // Room selection
        Label roomLabel = new Label("Select Room:");
        ComboBox<Room> roomCombo = new ComboBox<>();
        roomCombo.getItems().addAll(roomDAO.getRoomsByStatus("AVAILABLE"));
        roomCombo.setPrefWidth(400);

        // Check-in date
        Label checkInLabel = new Label("Check-in Date:");
        DatePicker checkInPicker = new DatePicker(LocalDate.now());

        // Check-out date
        Label checkOutLabel = new Label("Expected Check-out Date:");
        DatePicker checkOutPicker = new DatePicker(LocalDate.now().plusDays(1));

        // Number of guests
        Label guestsLabel = new Label("Number of Guests:");
        Spinner<Integer> guestsSpinner = new Spinner<>(1, 10, 2);

        // Advance payment
        Label advanceLabel = new Label("Advance Payment (₹):");
        TextField advanceField = new TextField("0");

        // Calculate total button
        Label totalLabel = new Label("Estimated Total: ₹0.00");
        totalLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #007bff;");

        Button calculateButton = new Button("Calculate Total");
        calculateButton.getStyleClass().addAll("btn", "btn-info");
        calculateButton.setOnAction(e -> {
            if (roomCombo.getValue() != null && checkInPicker.getValue() != null &&
                    checkOutPicker.getValue() != null) {

                long days = Util.daysBetween(checkInPicker.getValue(), checkOutPicker.getValue());
                if (days > 0) {
                    double total = roomCombo.getValue().getPricePerNight() * days;
                    totalLabel.setText(String.format("Estimated Total: ₹%.2f (%d nights)", total, days));
                } else {
                    AlertUtil.showWarning("Invalid Dates", "Check-out date must be after check-in date.");
                }
            }
        });

        // Buttons
        HBox buttonBox = new HBox(15);
        buttonBox.setAlignment(Pos.CENTER_RIGHT);

        Button saveButton = new Button("Create Booking");
        saveButton.getStyleClass().addAll("btn", "btn-primary");
        saveButton.setOnAction(e -> {
            if (validateBookingForm(customerCombo, roomCombo, checkInPicker, checkOutPicker, advanceField)) {
                Booking booking = new Booking();
                booking.setCustomerId(customerCombo.getValue().getCustomerId());
                booking.setRoomId(roomCombo.getValue().getRoomId());
                booking.setCheckInDate(checkInPicker.getValue());
                booking.setExpectedCheckOutDate(checkOutPicker.getValue());
                booking.setNumberOfGuests(guestsSpinner.getValue());

                long days = Util.daysBetween(checkInPicker.getValue(), checkOutPicker.getValue());
                double total = roomCombo.getValue().getPricePerNight() * days;
                booking.setTotalAmount(total);
                booking.setAdvancePayment(Double.parseDouble(advanceField.getText().trim()));
                booking.setStatus("BOOKED");

                int bookingId = bookingDAO.addBooking(booking);

                if (bookingId > 0) {
                    // Update room status
                    roomDAO.updateRoomStatus(roomCombo.getValue().getRoomId(), "BOOKED");

                    AlertUtil.showSuccess("Success", "Booking created successfully!\nBooking ID: " + bookingId);
                    loadBookings();
                    dialog.close();
                } else {
                    AlertUtil.showError("Error", "Failed to create booking.");
                }
            }
        });

        Button cancelButton = new Button("Cancel");
        cancelButton.getStyleClass().addAll("btn", "btn-secondary");
        cancelButton.setOnAction(e -> dialog.close());

        buttonBox.getChildren().addAll(saveButton, cancelButton);

        form.getChildren().addAll(
                customerLabel, customerCombo,
                roomLabel, roomCombo,
                checkInLabel, checkInPicker,
                checkOutLabel, checkOutPicker,
                guestsLabel, guestsSpinner,
                calculateButton, totalLabel,
                advanceLabel, advanceField,
                buttonBox);

        Scene scene = new Scene(form, 500, 650);
        scene.getStylesheets().add(getClass().getResource("/css/bootstrap-style.css").toExternalForm());
        dialog.setScene(scene);
        dialog.showAndWait();
    }

    private boolean validateBookingForm(ComboBox<Customer> customerCombo, ComboBox<Room> roomCombo,
            DatePicker checkInPicker, DatePicker checkOutPicker,
            TextField advanceField) {
        if (customerCombo.getValue() == null) {
            AlertUtil.showWarning("Validation Error", "Please select a customer.");
            return false;
        }

        if (roomCombo.getValue() == null) {
            AlertUtil.showWarning("Validation Error", "Please select a room.");
            return false;
        }

        if (checkInPicker.getValue() == null || checkOutPicker.getValue() == null) {
            AlertUtil.showWarning("Validation Error", "Please select check-in and check-out dates.");
            return false;
        }

        if (!checkOutPicker.getValue().isAfter(checkInPicker.getValue())) {
            AlertUtil.showWarning("Validation Error", "Check-out date must be after check-in date.");
            return false;
        }

        try {
            double advance = Double.parseDouble(advanceField.getText().trim());
            if (advance < 0) {
                AlertUtil.showWarning("Validation Error", "Advance payment cannot be negative.");
                return false;
            }
        } catch (NumberFormatException e) {
            AlertUtil.showWarning("Validation Error", "Invalid advance payment amount.");
            return false;
        }

        return true;
    }

    private void handleCheckIn(Booking booking) {
        if (!booking.getStatus().equals("BOOKED")) {
            AlertUtil.showWarning("Invalid Action", "Only bookings with BOOKED status can be checked in.");
            return;
        }

        if (AlertUtil.showConfirmation("Check-in Confirmation",
                "Check-in booking #" + booking.getBookingId() + " for " + booking.getCustomerName() + "?")) {

            if (bookingDAO.checkIn(booking.getBookingId(), LocalDate.now())) {
                roomDAO.updateRoomStatus(booking.getRoomId(), "OCCUPIED");
                AlertUtil.showSuccess("Success", "Customer checked in successfully!");
                loadBookings();
            } else {
                AlertUtil.showError("Error", "Failed to check-in.");
            }
        }
    }

    private void handleCheckOut(Booking booking) {
        if (!booking.getStatus().equals("CHECKED_IN")) {
            AlertUtil.showWarning("Invalid Action", "Only checked-in bookings can be checked out.");
            return;
        }

        // Calculate final bill
        long actualDays = Util.daysBetween(booking.getCheckInDate(), LocalDate.now());
        Room room = roomDAO.getRoomById(booking.getRoomId());
        double totalAmount = room.getPricePerNight() * actualDays;
        double remainingAmount = totalAmount - booking.getAdvancePayment();

        String message = String.format(
                "Booking #%d - %s\n\n" +
                        "Room: %s (%s)\n" +
                        "Check-in: %s\n" +
                        "Check-out: %s\n" +
                        "Days: %d\n\n" +
                        "Price per Night: ₹%.2f\n" +
                        "Total Amount: ₹%.2f\n" +
                        "Advance Paid: ₹%.2f\n" +
                        "Remaining: ₹%.2f\n\n" +
                        "Proceed with checkout?",
                booking.getBookingId(),
                booking.getCustomerName(),
                booking.getRoomNumber(),
                booking.getRoomType(),
                booking.getCheckInDate(),
                LocalDate.now(),
                actualDays,
                room.getPricePerNight(),
                totalAmount,
                booking.getAdvancePayment(),
                remainingAmount);

        if (AlertUtil.showConfirmation("Check-out & Billing", message)) {
            if (bookingDAO.checkOut(booking.getBookingId(), LocalDate.now(), totalAmount)) {
                roomDAO.updateRoomStatus(booking.getRoomId(), "AVAILABLE");

                AlertUtil.showSuccess("Check-out Complete",
                        String.format(
                                "Customer checked out successfully!\n\nTotal Bill: ₹%.2f\nRemaining to pay: ₹%.2f",
                                totalAmount, remainingAmount));
                loadBookings();
            } else {
                AlertUtil.showError("Error", "Failed to check-out.");
            }
        }
    }

    private void showBookingDetails(Booking booking) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Booking Details");
        alert.setHeaderText("Booking #" + booking.getBookingId());

        String details = String.format(
                "Customer: %s\n" +
                        "Room: %s - %s\n\n" +
                        "Check-in Date: %s\n" +
                        "Expected Check-out: %s\n" +
                        "Actual Check-out: %s\n" +
                        "Number of Guests: %d\n\n" +
                        "Total Amount: ₹%.2f\n" +
                        "Advance Payment: ₹%.2f\n" +
                        "Remaining: ₹%.2f\n\n" +
                        "Status: %s\n" +
                        "Booked on: %s",
                booking.getCustomerName(),
                booking.getRoomNumber(),
                booking.getRoomType(),
                booking.getCheckInDate(),
                booking.getExpectedCheckOutDate(),
                booking.getCheckOutDate() != null ? booking.getCheckOutDate().toString() : "N/A",
                booking.getNumberOfGuests(),
                booking.getTotalAmount(),
                booking.getAdvancePayment(),
                booking.getTotalAmount() - booking.getAdvancePayment(),
                booking.getStatus(),
                booking.getCreatedAt());

        alert.setContentText(details);
        alert.showAndWait();
    }
}
