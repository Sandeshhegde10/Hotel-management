package com.hotel.dao;

import com.hotel.model.Booking;
import com.hotel.util.DatabaseConfig;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for Booking operations
 */
public class BookingDAO {

    /**
     * Get all bookings with customer and room details
     */
    public List<Booking> getAllBookings() {
        List<Booking> bookings = new ArrayList<>();
        String sql = "SELECT b.*, c.first_name, c.last_name, r.room_number, r.room_type " +
                "FROM bookings b " +
                "JOIN customers c ON b.customer_id = c.customer_id " +
                "JOIN rooms r ON b.room_id = r.room_id " +
                "ORDER BY b.booking_id DESC";

        try (Connection conn = DatabaseConfig.getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                bookings.add(extractBookingFromResultSet(rs));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return bookings;
    }

    /**
     * Get bookings by status
     */
    public List<Booking> getBookingsByStatus(String status) {
        List<Booking> bookings = new ArrayList<>();
        String sql = "SELECT b.*, c.first_name, c.last_name, r.room_number, r.room_type " +
                "FROM bookings b " +
                "JOIN customers c ON b.customer_id = c.customer_id " +
                "JOIN rooms r ON b.room_id = r.room_id " +
                "WHERE b.status = ? " +
                "ORDER BY b.booking_id DESC";

        try (Connection conn = DatabaseConfig.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, status);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                bookings.add(extractBookingFromResultSet(rs));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return bookings;
    }

    /**
     * Get booking by ID
     */
    public Booking getBookingById(int bookingId) {
        String sql = "SELECT b.*, c.first_name, c.last_name, r.room_number, r.room_type " +
                "FROM bookings b " +
                "JOIN customers c ON b.customer_id = c.customer_id " +
                "JOIN rooms r ON b.room_id = r.room_id " +
                "WHERE b.booking_id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, bookingId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return extractBookingFromResultSet(rs);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    /**
     * Add new booking
     */
    public int addBooking(Booking booking) {
        String sql = "INSERT INTO bookings (customer_id, room_id, check_in_date, expected_check_out_date, " +
                "number_of_guests, total_amount, advance_payment, status) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConfig.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setInt(1, booking.getCustomerId());
            pstmt.setInt(2, booking.getRoomId());
            pstmt.setDate(3, Date.valueOf(booking.getCheckInDate()));
            pstmt.setDate(4, Date.valueOf(booking.getExpectedCheckOutDate()));
            pstmt.setInt(5, booking.getNumberOfGuests());
            pstmt.setDouble(6, booking.getTotalAmount());
            pstmt.setDouble(7, booking.getAdvancePayment());
            pstmt.setString(8, booking.getStatus());

            int affectedRows = pstmt.executeUpdate();

            if (affectedRows > 0) {
                ResultSet generatedKeys = pstmt.getGeneratedKeys();
                if (generatedKeys.next()) {
                    return generatedKeys.getInt(1);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return -1;
    }

    /**
     * Update booking status
     */
    public boolean updateBookingStatus(int bookingId, String status) {
        String sql = "UPDATE bookings SET status = ? WHERE booking_id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, status);
            pstmt.setInt(2, bookingId);

            return pstmt.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Check-in booking
     */
    public boolean checkIn(int bookingId, LocalDate checkInDate) {
        String sql = "UPDATE bookings SET status = 'CHECKED_IN', check_in_date = ? WHERE booking_id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setDate(1, Date.valueOf(checkInDate));
            pstmt.setInt(2, bookingId);

            return pstmt.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Check-out booking
     */
    public boolean checkOut(int bookingId, LocalDate checkOutDate, double totalAmount) {
        String sql = "UPDATE bookings SET status = 'CHECKED_OUT', check_out_date = ?, total_amount = ? " +
                "WHERE booking_id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setDate(1, Date.valueOf(checkOutDate));
            pstmt.setDouble(2, totalAmount);
            pstmt.setInt(3, bookingId);

            return pstmt.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Extract Booking object from ResultSet
     */
    private Booking extractBookingFromResultSet(ResultSet rs) throws SQLException {
        Booking booking = new Booking();
        booking.setBookingId(rs.getInt("booking_id"));
        booking.setCustomerId(rs.getInt("customer_id"));
        booking.setRoomId(rs.getInt("room_id"));

        Date checkInDate = rs.getDate("check_in_date");
        if (checkInDate != null) {
            booking.setCheckInDate(checkInDate.toLocalDate());
        }

        Date checkOutDate = rs.getDate("check_out_date");
        if (checkOutDate != null) {
            booking.setCheckOutDate(checkOutDate.toLocalDate());
        }

        booking.setExpectedCheckOutDate(rs.getDate("expected_check_out_date").toLocalDate());
        booking.setNumberOfGuests(rs.getInt("number_of_guests"));
        booking.setTotalAmount(rs.getDouble("total_amount"));
        booking.setAdvancePayment(rs.getDouble("advance_payment"));
        booking.setStatus(rs.getString("status"));
        booking.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        booking.setUpdatedAt(rs.getTimestamp("updated_at").toLocalDateTime());

        // Additional fields from joins
        booking.setCustomerName(rs.getString("first_name") + " " + rs.getString("last_name"));
        booking.setRoomNumber(rs.getString("room_number"));
        booking.setRoomType(rs.getString("room_type"));

        return booking;
    }
}
