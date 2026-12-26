package domain;

import java.time.LocalDateTime;

public class Booking {
    private String bookingID;
    private LocalDateTime startTime;
    private int durationMins;
    private int gracePeriodMins = 5;
    private double fee;
    private String status;
    private Driver driver;
    private Vehicle vehicle;
    private Zone zone;

    public Booking(Driver driver, Vehicle vehicle, Zone zone, LocalDateTime startTime, int durationMins) {
        this.driver = driver;
        this.vehicle = vehicle;
        this.zone = zone;
        this.startTime = startTime;
        this.durationMins = durationMins;
        this.status = "CONFIRMED";
    }

    public double calculateFee(int duration, double rate) {
        fee = (duration / 60.0) * rate;
        return fee;
    }

    public void setBookingID(String bookingID) { this.bookingID = bookingID; }
    public String getBookingID() { return bookingID; }
    public LocalDateTime getStartTime() { return startTime; }
    public int getDurationMins() { return durationMins; }
    public int getGracePeriodMins() { return gracePeriodMins; }
    public double getFee() { return fee; }
    public String getStatus() { return status; }
    public Driver getDriver() { return driver; }
    public Vehicle getVehicle() { return vehicle; }
    public Zone getZone() { return zone; }
}