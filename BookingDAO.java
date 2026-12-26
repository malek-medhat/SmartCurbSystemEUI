package dataaccess;

import domain.Booking;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.LocalDateTime;
import java.util.UUID;

public class BookingDAO {

    // Share of all curb length that this company has booked at that time
    public double getCompanyPeakShare(String companyID, LocalDateTime startTime) {
        String sql = "SELECT COALESCE(SUM(v.length_meters), 0) / (SELECT SUM(total_length_meters) FROM zones) "
                + "FROM bookings b JOIN vehicles v ON v.vehicle_id = b.vehicle_id "
                + "WHERE v.company_id = ? AND b.status = 'CONFIRMED' AND b.start_time <= ? "
                + "AND DATE_ADD(b.start_time, INTERVAL b.duration_mins MINUTE) > ?";
        try (Connection c = Database.getConnection(); PreparedStatement s = c.prepareStatement(sql)) {
            s.setString(1, companyID);
            s.setTimestamp(2, Timestamp.valueOf(startTime));
            s.setTimestamp(3, Timestamp.valueOf(startTime));
            try (ResultSet r = s.executeQuery()) {
                return r.next() ? r.getDouble(1) : 0;
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public double getCompanyPeakShare(String companyID, LocalDate date, LocalTime startTime) {
        return getCompanyPeakShare(companyID, LocalDateTime.of(date, startTime));
    }

    public String saveBooking(Booking b) {
        String id = "B-" + UUID.randomUUID().toString().substring(0, 8);
        String sql = "INSERT INTO bookings (booking_id, driver_id, vehicle_id, zone_id, start_time, "
                + "duration_mins, grace_period_mins, fee, status) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection c = Database.getConnection(); PreparedStatement s = c.prepareStatement(sql)) {
            s.setString(1, id);
            s.setString(2, b.getDriver().getDriverID());
            s.setString(3, b.getVehicle().getVehicleID());
            s.setString(4, b.getZone().getZoneID());
            s.setTimestamp(5, Timestamp.valueOf(b.getStartTime()));
            s.setInt(6, b.getDurationMins());
            s.setInt(7, b.getGracePeriodMins());
            s.setDouble(8, b.getFee());
            s.setString(9, b.getStatus());
            s.executeUpdate();
            return id;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}
