package controller;

import dataaccess.BookingDAO;
import dataaccess.ZoneDAO;
import domain.Booking;
import domain.DeliveryCompany;
import domain.Driver;
import domain.Vehicle;
import domain.Zone;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class BookZoneController {
    private final DeliveryCompany company;
    private final Driver driver;
    private final Vehicle vehicle;
    private final ZoneDAO zoneDAO = new ZoneDAO();
    private final BookingDAO bookingDAO = new BookingDAO();

    public BookZoneController() {
        // TEMPORARY logged-in user
        company = new DeliveryCompany("C1", "Demo Delivery");
        driver = new Driver("D1", "Joe", "L123");
        vehicle = new Vehicle("V1", "ABC 123", 5);
    }

    public String getDriverID() { return driver.getDriverID(); }
    public String getVehicleID() { return vehicle.getVehicleID(); }
    public double getVehicleLength() { return vehicle.getLengthMeters(); }

    public List<String> getAvailableZones(double vehicleLen) {
        return describe(zoneDAO.findAvailableZones(vehicleLen));
    }

    public String createBooking(String driverID, String vehicleID, String zoneID,
                                LocalDateTime startTime, int duration) {
        Zone zone = zoneDAO.findZoneById(zoneID);
        if (zone == null) return "Zone not found";

        boolean capacityOK = zone.hasCapacity(vehicle.getLengthMeters());
        double peakShare = bookingDAO.getCompanyPeakShare(company.getCompanyID(), startTime);

        if (!capacityOK) {
            return "Declined: zone is full. Alternatives: "
                    + describe(zoneDAO.findAlternatives(zoneID, vehicle.getLengthMeters()));
        }
        if (peakShare > company.getPeakCapRatio()) {
            return "Rejected: company is over the 40% peak cap";
        }

        zone.reserveMeters(vehicle.getLengthMeters());
        Booking booking = new Booking(driver, vehicle, zone, startTime, duration);
        double fee = booking.calculateFee(duration, zone.getHourlyRate());
        booking.setBookingID(bookingDAO.saveBooking(booking));
        zoneDAO.updateFreeMeters(zone);

        return String.format("Confirmed %s. Fee: %.2f", booking.getBookingID(), fee);
    }

    private List<String> describe(List<Zone> zones) {
        List<String> result = new ArrayList<>();
        for (Zone z : zones) {
            result.add(z.getZoneID() + " - " + z.getLocation() + " (" + z.getFreeMeters() + " m free)");
        }
        return result;
    }
}