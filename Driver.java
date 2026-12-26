package domain;

import java.util.ArrayList;
import java.util.List;

public class Driver {
    private String driverID;
    private String name;
    private String licenseNo;
    private List<Vehicle> vehicles = new ArrayList<>();

    public Driver(String driverID, String name, String licenseNo) {
        this.driverID = driverID;
        this.name = name;
        this.licenseNo = licenseNo;
    }

    public void addVehicle(Vehicle vehicle) { vehicles.add(vehicle); }

    public String getDriverID() { return driverID; }
    public String getName() { return name; }
    public String getLicenseNo() { return licenseNo; }
    public List<Vehicle> getVehicles() { return vehicles; }
}