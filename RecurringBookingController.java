package controller;

import dataaccess.BookingDAO;
import dataaccess.ZoneDAO;
import domain.Booking;
import domain.DeliveryCompany;
import domain.Driver;
import domain.RecurringSchedule;
import domain.Vehicle;
import domain.Zone;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

public class RecurringBookingController {
    private final DeliveryCompany company = new DeliveryCompany("C1", "Demo Delivery");
    private final Driver driver = new Driver("D1", "Joe", "L123");
    private final Vehicle vehicle = new Vehicle("V1", "ABC 123", 5);
    private final ZoneDAO zoneDAO = new ZoneDAO();
    private final BookingDAO bookingDAO = new BookingDAO();

    public String createRecurringBooking(String zoneID, List<DayOfWeek> repeatDays,
                                         LocalTime startTime, int duration) {
        LocalDate first = LocalDate.now().plusDays(1);
        RecurringSchedule schedule = new RecurringSchedule(first, first.plusDays(13));
        List<LocalDate> dates = schedule.generateDates(repeatDays);
        Zone zone = zoneDAO.findZoneById(zoneID);
        if (zone == null) return "Zone not found";

        StringBuilder summary = new StringBuilder("Summary:\n");
        for (LocalDate date : dates) {
            boolean capacityOK = zone.hasCapacity(vehicle.getLengthMeters());
            double peakShare = bookingDAO.getCompanyPeakShare(company.getCompanyID(), date, startTime);

            if (capacityOK && peakShare <= company.getPeakCapRatio()) {
                zone.reserveMeters(vehicle.getLengthMeters());
                Booking booking = new Booking(driver, vehicle, zone,
                        LocalDateTime.of(date, startTime), duration);
                booking.calculateFee(duration, zone.getHourlyRate());
                bookingDAO.saveBooking(booking);
                zoneDAO.updateFreeMeters(zone);
                summary.append(date).append(": booked\n");
            } else {
                summary.append(date).append(": rejected. Try:");
                for (Zone z : zoneDAO.findAlternativeSlots(zoneID, date, startTime)) {
                    summary.append(' ').append(z.getZoneID());
                }
                summary.append('\n');
            }
        }
        return summary.toString();
    }
}
