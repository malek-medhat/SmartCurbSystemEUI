package domain;

import java.util.ArrayList;
import java.util.List;

public class DeliveryCompany {
    private String companyID;
    private String name;
    private double peakCapRatio = 0.40;
    private List<Driver> drivers = new ArrayList<>();
    private List<Vehicle> vehicles = new ArrayList<>();

    public DeliveryCompany(String companyID, String name) {
        this.companyID = companyID;
        this.name = name;
    }

    public void addDriver(Driver driver) { drivers.add(driver); }
    public void addVehicle(Vehicle vehicle) { vehicles.add(vehicle); }

    public String getCompanyID() { return companyID; }
    public String getName() { return name; }
    public double getPeakCapRatio() { return peakCapRatio; }
    public List<Driver> getDrivers() { return drivers; }
    public List<Vehicle> getVehicles() { return vehicles; }
}