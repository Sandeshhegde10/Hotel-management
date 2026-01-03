package com.hotel.view;

import com.hotel.dao.BookingDAO;
import com.hotel.dao.CustomerDAO;
import com.hotel.dao.RoomDAO;
import com.hotel.model.Booking;
import com.hotel.model.Room;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.Separator;
import javafx.scene.layout.*;
import javafx.scene.chart.*;

import java.util.List;

/**
 * Dashboard View showing statistics and overview
 */
public class DashboardView {

    private RoomDAO roomDAO;
    private CustomerDAO customerDAO;
    private BookingDAO bookingDAO;

    public DashboardView() {
        this.roomDAO = new RoomDAO();
        this.customerDAO = new CustomerDAO();
        this.bookingDAO = new BookingDAO();
    }

    public VBox getView() {
        VBox mainContainer = new VBox(20);
        mainContainer.setPadding(new Insets(20));

        // Page title
        Label titleLabel = new Label("Dashboard");
        titleLabel.getStyleClass().add("label-heading");

        // Statistics cards
        HBox statsCards = createStatsCards();

        // Charts
        HBox charts = createCharts();

        // Recent bookings
        VBox recentBookings = createRecentBookings();

        mainContainer.getChildren().addAll(
                titleLabel,
                statsCards,
                charts,
                recentBookings);

        return mainContainer;
    }

    private HBox createStatsCards() {
        HBox cardsContainer = new HBox(20);
        cardsContainer.setAlignment(Pos.CENTER);

        List<Room> allRooms = roomDAO.getAllRooms();
        List<Room> availableRooms = roomDAO.getRoomsByStatus("AVAILABLE");
        int totalCustomers = customerDAO.getAllCustomers().size();
        List<Booking> activeBookings = bookingDAO.getBookingsByStatus("BOOKED");
        activeBookings.addAll(bookingDAO.getBookingsByStatus("CHECKED_IN"));

        VBox totalRoomsCard = createStatCard("Total Rooms", String.valueOf(allRooms.size()), "🛏️", "#007bff");
        VBox availableRoomsCard = createStatCard("Available Rooms", String.valueOf(availableRooms.size()), "✅",
                "#28a745");
        VBox totalCustomersCard = createStatCard("Total Customers", String.valueOf(totalCustomers), "👥", "#17a2b8");
        VBox activeBookingsCard = createStatCard("Active Bookings", String.valueOf(activeBookings.size()), "📅",
                "#ffc107");

        cardsContainer.getChildren().addAll(
                totalRoomsCard,
                availableRoomsCard,
                totalCustomersCard,
                activeBookingsCard);

        return cardsContainer;
    }

    private VBox createStatCard(String title, String value, String icon, String color) {
        VBox card = new VBox(10);
        card.getStyleClass().add("card");
        card.setPadding(new Insets(20));
        card.setPrefWidth(250);
        card.setAlignment(Pos.CENTER);
        card.setStyle("-fx-border-color: " + color + "; -fx-border-width: 0 0 4 0;");

        Label iconLabel = new Label(icon);
        iconLabel.setStyle("-fx-font-size: 40px;");

        Label valueLabel = new Label(value);
        valueLabel.setStyle("-fx-font-size: 36px; -fx-font-weight: bold; -fx-text-fill: " + color + ";");

        Label titleLabel = new Label(title);
        titleLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: #6c757d;");

        card.getChildren().addAll(iconLabel, valueLabel, titleLabel);

        return card;
    }

    private HBox createCharts() {
        HBox chartsContainer = new HBox(20);

        // Room status pie chart
        PieChart roomStatusChart = createRoomStatusChart();
        VBox chartCard1 = new VBox(10);
        chartCard1.getStyleClass().add("card");
        chartCard1.setPadding(new Insets(20));
        chartCard1.getChildren().addAll(
                new Label("Room Status Distribution"),
                roomStatusChart);

        // Booking status bar chart
        BarChart<String, Number> bookingStatusChart = createBookingStatusChart();
        VBox chartCard2 = new VBox(10);
        chartCard2.getStyleClass().add("card");
        chartCard2.setPadding(new Insets(20));
        chartCard2.getChildren().addAll(
                new Label("Booking Status"),
                bookingStatusChart);

        chartsContainer.getChildren().addAll(chartCard1, chartCard2);

        return chartsContainer;
    }

    private PieChart createRoomStatusChart() {
        List<Room> availableRooms = roomDAO.getRoomsByStatus("AVAILABLE");
        List<Room> bookedRooms = roomDAO.getRoomsByStatus("BOOKED");
        List<Room> occupiedRooms = roomDAO.getRoomsByStatus("OCCUPIED");

        PieChart.Data availableData = new PieChart.Data("Available", availableRooms.size());
        PieChart.Data bookedData = new PieChart.Data("Booked", bookedRooms.size());
        PieChart.Data occupiedData = new PieChart.Data("Occupied", occupiedRooms.size());

        PieChart chart = new PieChart();
        chart.getData().addAll(availableData, bookedData, occupiedData);
        chart.setLegendVisible(true);
        chart.setPrefSize(350, 300);

        return chart;
    }

    private BarChart<String, Number> createBookingStatusChart() {
        CategoryAxis xAxis = new CategoryAxis();
        NumberAxis yAxis = new NumberAxis();
        xAxis.setLabel("Status");
        yAxis.setLabel("Count");

        BarChart<String, Number> barChart = new BarChart<>(xAxis, yAxis);
        barChart.setTitle("Bookings by Status");
        barChart.setPrefSize(400, 300);

        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName("Bookings");

        series.getData().add(new XYChart.Data<>("Booked", bookingDAO.getBookingsByStatus("BOOKED").size()));
        series.getData().add(new XYChart.Data<>("Checked In", bookingDAO.getBookingsByStatus("CHECKED_IN").size()));
        series.getData().add(new XYChart.Data<>("Checked Out", bookingDAO.getBookingsByStatus("CHECKED_OUT").size()));

        barChart.getData().add(series);

        return barChart;
    }

    private VBox createRecentBookings() {
        VBox container = new VBox(10);
        container.getStyleClass().add("card");
        container.setPadding(new Insets(20));

        Label title = new Label("Recent Bookings");
        title.getStyleClass().add("label-subheading");

        List<Booking> recentBookings = bookingDAO.getAllBookings();

        VBox bookingsList = new VBox(10);

        int count = 0;
        for (Booking booking : recentBookings) {
            if (count >= 5)
                break; // Show only 5 recent bookings

            HBox bookingItem = new HBox(20);
            bookingItem.setPadding(new Insets(10));
            bookingItem.setStyle("-fx-background-color: #f8f9fa; -fx-border-radius: 4; -fx-background-radius: 4;");

            Label idLabel = new Label("Booking #" + booking.getBookingId());
            idLabel.setStyle("-fx-font-weight: bold;");
            idLabel.setPrefWidth(120);

            Label customerLabel = new Label(booking.getCustomerName());
            customerLabel.setPrefWidth(150);

            Label roomLabel = new Label(booking.getRoomNumber() + " - " + booking.getRoomType());
            roomLabel.setPrefWidth(200);

            Label statusLabel = new Label(booking.getStatus());
            statusLabel.getStyleClass().add("badge");
            if (booking.getStatus().equals("BOOKED")) {
                statusLabel.getStyleClass().add("badge-warning");
            } else if (booking.getStatus().equals("CHECKED_IN")) {
                statusLabel.getStyleClass().add("badge-success");
            } else {
                statusLabel.getStyleClass().add("badge-primary");
            }

            Region spacer = new Region();
            HBox.setHgrow(spacer, Priority.ALWAYS);

            bookingItem.getChildren().addAll(idLabel, customerLabel, roomLabel, spacer, statusLabel);
            bookingsList.getChildren().add(bookingItem);
            count++;
        }

        if (recentBookings.isEmpty()) {
            Label noBookingsLabel = new Label("No bookings found");
            noBookingsLabel.getStyleClass().add("label-muted");
            bookingsList.getChildren().add(noBookingsLabel);
        }

        container.getChildren().addAll(title, new Separator(), bookingsList);

        return container;
    }
}
