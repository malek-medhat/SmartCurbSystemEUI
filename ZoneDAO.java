package dataaccess;

import domain.Zone;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class ZoneDAO {

    public List<Zone> findAvailableZones(double vehicleLen) {
        return query("SELECT * FROM zones WHERE status = 'AVAILABLE' AND free_meters >= ?", vehicleLen);
    }

    public Zone findZoneById(String zoneID) {
        List<Zone> zones = query("SELECT * FROM zones WHERE zone_id = ?", zoneID);
        return zones.isEmpty() ? null : zones.get(0);
    }

    public List<Zone> findAlternatives(String zoneID, double vehicleLen) {
        List<Zone> zones = findAvailableZones(vehicleLen);
        zones.removeIf(z -> z.getZoneID().equals(zoneID));
        return zones;
    }

    public List<Zone> findAlternativeSlots(String zoneID, LocalDate date, LocalTime startTime) {
        List<Zone> zones = query("SELECT * FROM zones WHERE status = 'AVAILABLE' AND free_meters >= ?", 5);
        zones.removeIf(z -> z.getZoneID().equals(zoneID));
        return zones;
    }

    public void updateFreeMeters(Zone zone) {
        String sql = "UPDATE zones SET free_meters = ? WHERE zone_id = ?";
        try (Connection c = Database.getConnection(); PreparedStatement s = c.prepareStatement(sql)) {
            s.setDouble(1, zone.getFreeMeters());
            s.setString(2, zone.getZoneID());
            s.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    private List<Zone> query(String sql, Object value) {
        try (Connection c = Database.getConnection(); PreparedStatement s = c.prepareStatement(sql)) {
            s.setObject(1, value);
            try (ResultSet r = s.executeQuery()) {
                List<Zone> zones = new ArrayList<>();
                while (r.next()) {
                    zones.add(new Zone(r.getString("zone_id"), r.getString("location"),
                            r.getDouble("total_length_meters"), r.getDouble("free_meters"),
                            r.getDouble("hourly_rate")));
                }
                return zones;
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}
