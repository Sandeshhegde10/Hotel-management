package com.hotel.view;

import com.hotel.dao.CustomerDAO;
import com.hotel.model.Customer;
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

/**
 * Customer Management View
 */
public class CustomerView {

    private CustomerDAO customerDAO;
    private TableView<Customer> customerTable;
    private ObservableList<Customer> customerList;

    public CustomerView() {
        this.customerDAO = new CustomerDAO();
        this.customerList = FXCollections.observableArrayList();
    }

    public VBox getView() {
        VBox mainContainer = new VBox(20);
        mainContainer.setPadding(new Insets(20));

        // Header
        HBox header = createHeader();

        // Search section
        HBox searchSection = createSearchSection();

        // Table
        customerTable = createCustomerTable();
        loadCustomers();

        // Actions section
        HBox actionsSection = createActionsSection();

        mainContainer.getChildren().addAll(header, searchSection, customerTable, actionsSection);

        return mainContainer;
    }

    private HBox createHeader() {
        HBox header = new HBox(20);
        header.setAlignment(Pos.CENTER_LEFT);

        Label titleLabel = new Label("Customer Management");
        titleLabel.getStyleClass().add("label-heading");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button addButton = new Button("+ Add New Customer");
        addButton.getStyleClass().addAll("btn", "btn-primary");
        addButton.setOnAction(e -> showAddCustomerDialog());

        header.getChildren().addAll(titleLabel, spacer, addButton);

        return header;
    }

    private HBox createSearchSection() {
        HBox searchBox = new HBox(15);
        searchBox.setAlignment(Pos.CENTER_LEFT);
        searchBox.setPadding(new Insets(10));
        searchBox.getStyleClass().add("card");

        Label searchLabel = new Label("Search:");

        TextField searchField = new TextField();
        searchField.setPromptText("Search by name or phone...");
        searchField.setPrefWidth(300);

        Button searchButton = new Button("🔍 Search");
        searchButton.getStyleClass().addAll("btn", "btn-info");
        searchButton.setOnAction(e -> {
            String keyword = searchField.getText().trim();
            if (!keyword.isEmpty()) {
                searchCustomers(keyword);
            }
        });

        Button refreshButton = new Button("🔄 Show All");
        refreshButton.getStyleClass().addAll("btn", "btn-secondary");
        refreshButton.setOnAction(e -> {
            searchField.clear();
            loadCustomers();
        });

        searchBox.getChildren().addAll(searchLabel, searchField, searchButton, refreshButton);

        return searchBox;
    }

    private TableView<Customer> createCustomerTable() {
        TableView<Customer> table = new TableView<>();
        table.getStyleClass().add("table-view");
        table.setItems(customerList);

        TableColumn<Customer, Integer> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("customerId"));
        idCol.setPrefWidth(60);

        TableColumn<Customer, String> firstNameCol = new TableColumn<>("First Name");
        firstNameCol.setCellValueFactory(new PropertyValueFactory<>("firstName"));
        firstNameCol.setPrefWidth(120);

        TableColumn<Customer, String> lastNameCol = new TableColumn<>("Last Name");
        lastNameCol.setCellValueFactory(new PropertyValueFactory<>("lastName"));
        lastNameCol.setPrefWidth(120);

        TableColumn<Customer, String> emailCol = new TableColumn<>("Email");
        emailCol.setCellValueFactory(new PropertyValueFactory<>("email"));
        emailCol.setPrefWidth(200);

        TableColumn<Customer, String> phoneCol = new TableColumn<>("Phone");
        phoneCol.setCellValueFactory(new PropertyValueFactory<>("phone"));
        phoneCol.setPrefWidth(130);

        TableColumn<Customer, String> addressCol = new TableColumn<>("Address");
        addressCol.setCellValueFactory(new PropertyValueFactory<>("address"));
        addressCol.setPrefWidth(200);

        TableColumn<Customer, String> idProofCol = new TableColumn<>("ID Proof");
        idProofCol.setCellValueFactory(new PropertyValueFactory<>("idProofType"));
        idProofCol.setPrefWidth(100);

        table.getColumns().addAll(idCol, firstNameCol, lastNameCol, emailCol, phoneCol, addressCol, idProofCol);

        return table;
    }

    private HBox createActionsSection() {
        HBox actionsBox = new HBox(15);
        actionsBox.setAlignment(Pos.CENTER_RIGHT);
        actionsBox.setPadding(new Insets(10));

        Button viewButton = new Button("View Details");
        viewButton.getStyleClass().addAll("btn", "btn-info");
        viewButton.setOnAction(e -> {
            Customer selected = customerTable.getSelectionModel().getSelectedItem();
            if (selected != null) {
                showCustomerDetails(selected);
            } else {
                AlertUtil.showWarning("No Selection", "Please select a customer.");
            }
        });

        Button editButton = new Button("Edit Customer");
        editButton.getStyleClass().addAll("btn", "btn-warning");
        editButton.setOnAction(e -> {
            Customer selected = customerTable.getSelectionModel().getSelectedItem();
            if (selected != null) {
                showEditCustomerDialog(selected);
            } else {
                AlertUtil.showWarning("No Selection", "Please select a customer to edit.");
            }
        });

        actionsBox.getChildren().addAll(viewButton, editButton);

        return actionsBox;
    }

    private void loadCustomers() {
        customerList.clear();
        customerList.addAll(customerDAO.getAllCustomers());
    }

    private void searchCustomers(String keyword) {
        customerList.clear();
        customerList.addAll(customerDAO.searchCustomers(keyword));
    }

    private void showAddCustomerDialog() {
        Stage dialog = new Stage();
        dialog.initModality(Modality.APPLICATION_MODAL);
        dialog.setTitle("Add New Customer");

        VBox dialogContent = createCustomerForm(null, dialog);

        Scene scene = new Scene(dialogContent, 550, 650);
        scene.getStylesheets().add(getClass().getResource("/css/bootstrap-style.css").toExternalForm());
        dialog.setScene(scene);
        dialog.showAndWait();
    }

    private void showEditCustomerDialog(Customer customer) {
        Stage dialog = new Stage();
        dialog.initModality(Modality.APPLICATION_MODAL);
        dialog.setTitle("Edit Customer");

        VBox dialogContent = createCustomerForm(customer, dialog);

        Scene scene = new Scene(dialogContent, 550, 650);
        scene.getStylesheets().add(getClass().getResource("/css/bootstrap-style.css").toExternalForm());
        dialog.setScene(scene);
        dialog.showAndWait();
    }

    private VBox createCustomerForm(Customer customer, Stage dialog) {
        VBox form = new VBox(15);
        form.setPadding(new Insets(30));
        form.getStyleClass().add("card");

        boolean isEdit = (customer != null);

        // First Name
        Label firstNameLabel = new Label("First Name:");
        TextField firstNameField = new TextField(isEdit ? customer.getFirstName() : "");
        firstNameField.setPromptText("Enter first name");

        // Last Name
        Label lastNameLabel = new Label("Last Name:");
        TextField lastNameField = new TextField(isEdit ? customer.getLastName() : "");
        lastNameField.setPromptText("Enter last name");

        // Email
        Label emailLabel = new Label("Email:");
        TextField emailField = new TextField(isEdit ? customer.getEmail() : "");
        emailField.setPromptText("customer@example.com");

        // Phone
        Label phoneLabel = new Label("Phone:");
        TextField phoneField = new TextField(isEdit ? customer.getPhone() : "");
        phoneField.setPromptText("+91 1234567890");

        // Address
        Label addressLabel = new Label("Address:");
        TextArea addressArea = new TextArea(isEdit ? customer.getAddress() : "");
        addressArea.setPromptText("Enter full address");
        addressArea.setPrefRowCount(2);

        // ID Proof Type
        Label idProofTypeLabel = new Label("ID Proof Type:");
        ComboBox<String> idProofTypeCombo = new ComboBox<>();
        idProofTypeCombo.getItems().addAll("Passport", "Driver License", "Aadhar Card", "Voter ID", "Other");
        idProofTypeCombo.setValue(isEdit ? customer.getIdProofType() : "Aadhar Card");

        // ID Proof Number
        Label idProofNumberLabel = new Label("ID Proof Number:");
        TextField idProofNumberField = new TextField(isEdit ? customer.getIdProofNumber() : "");
        idProofNumberField.setPromptText("Enter ID number");

        // Buttons
        HBox buttonBox = new HBox(15);
        buttonBox.setAlignment(Pos.CENTER_RIGHT);

        Button saveButton = new Button(isEdit ? "Update" : "Add");
        saveButton.getStyleClass().addAll("btn", "btn-primary");
        saveButton.setOnAction(e -> {
            if (validateCustomerForm(firstNameField, lastNameField, emailField, phoneField)) {
                Customer newCustomer = new Customer();
                if (isEdit) {
                    newCustomer.setCustomerId(customer.getCustomerId());
                }
                newCustomer.setFirstName(firstNameField.getText().trim());
                newCustomer.setLastName(lastNameField.getText().trim());
                newCustomer.setEmail(emailField.getText().trim());
                newCustomer.setPhone(phoneField.getText().trim());
                newCustomer.setAddress(addressArea.getText().trim());
                newCustomer.setIdProofType(idProofTypeCombo.getValue());
                newCustomer.setIdProofNumber(idProofNumberField.getText().trim());

                boolean success;
                if (isEdit) {
                    success = customerDAO.updateCustomer(newCustomer);
                } else {
                    int customerId = customerDAO.addCustomer(newCustomer);
                    success = customerId > 0;
                }

                if (success) {
                    AlertUtil.showSuccess("Success", "Customer " + (isEdit ? "updated" : "added") + " successfully!");
                    loadCustomers();
                    dialog.close();
                } else {
                    AlertUtil.showError("Error", "Failed to " + (isEdit ? "update" : "add") + " customer.");
                }
            }
        });

        Button cancelButton = new Button("Cancel");
        cancelButton.getStyleClass().addAll("btn", "btn-secondary");
        cancelButton.setOnAction(e -> dialog.close());

        buttonBox.getChildren().addAll(saveButton, cancelButton);

        form.getChildren().addAll(
                firstNameLabel, firstNameField,
                lastNameLabel, lastNameField,
                emailLabel, emailField,
                phoneLabel, phoneField,
                addressLabel, addressArea,
                idProofTypeLabel, idProofTypeCombo,
                idProofNumberLabel, idProofNumberField,
                buttonBox);

        return form;
    }

    private boolean validateCustomerForm(TextField firstNameField, TextField lastNameField,
            TextField emailField, TextField phoneField) {
        if (Util.isEmpty(firstNameField.getText()) || Util.isEmpty(lastNameField.getText())) {
            AlertUtil.showWarning("Validation Error", "First name and last name are required.");
            return false;
        }

        String email = emailField.getText().trim();
        if (!Util.isEmpty(email) && !Util.isValidEmail(email)) {
            AlertUtil.showWarning("Validation Error", "Invalid email format.");
            return false;
        }

        if (Util.isEmpty(phoneField.getText())) {
            AlertUtil.showWarning("Validation Error", "Phone number is required.");
            return false;
        }

        if (!Util.isValidPhone(phoneField.getText().trim())) {
            AlertUtil.showWarning("Validation Error", "Invalid phone number format.");
            return false;
        }

        return true;
    }

    private void showCustomerDetails(Customer customer) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Customer Details");
        alert.setHeaderText(customer.getFullName());

        String details = String.format(
                "Customer ID: %d\n\n" +
                        "Name: %s %s\n" +
                        "Email: %s\n" +
                        "Phone: %s\n" +
                        "Address: %s\n\n" +
                        "ID Proof Type: %s\n" +
                        "ID Proof Number: %s\n\n" +
                        "Registered: %s",
                customer.getCustomerId(),
                customer.getFirstName(),
                customer.getLastName(),
                customer.getEmail() != null ? customer.getEmail() : "N/A",
                customer.getPhone(),
                customer.getAddress() != null ? customer.getAddress() : "N/A",
                customer.getIdProofType() != null ? customer.getIdProofType() : "N/A",
                customer.getIdProofNumber() != null ? customer.getIdProofNumber() : "N/A",
                customer.getCreatedAt() != null ? customer.getCreatedAt().toString() : "N/A");

        alert.setContentText(details);
        alert.showAndWait();
    }
}
