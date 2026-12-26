package domain;

public class Vehicle {
    private String vehicleID;
    private String licensePlate;
    private double lengthMeters;

    public Vehicle(String vehicleID, String licensePlate, double lengthMeters) {
        this.vehicleID = vehicleID;
        this.licensePlate = licensePlate;
        this.lengthMeters = lengthMeters;
    }

    public String getVehicleID() { return vehicleID; }
    public String getLicensePlate() { return licensePlate; }
    public double getLengthMeters() { return lengthMeters; }
}