package domain;

public class Zone {
    private String zoneID;
    private String location;
    private double totalLengthMeters;
    private double freeMeters;
    private double hourlyRate;

    public Zone(String zoneID, String location, double totalLengthMeters, double freeMeters, double hourlyRate) {
        this.zoneID = zoneID;
        this.location = location;
        this.totalLengthMeters = totalLengthMeters;
        this.freeMeters = freeMeters;
        this.hourlyRate = hourlyRate;
    }

    public boolean hasCapacity(double vehicleLen) {
        return vehicleLen > 0 && freeMeters >= vehicleLen;
    }

    public void reserveMeters(double vehicleLen) {
        if (!hasCapacity(vehicleLen)) {
            throw new IllegalStateException("Zone is full");
        }
        freeMeters -= vehicleLen;
    }

    public String getZoneID() { return zoneID; }
    public String getLocation() { return location; }
    public double getTotalLengthMeters() { return totalLengthMeters; }
    public double getFreeMeters() { return freeMeters; }
    public double getHourlyRate() { return hourlyRate; }
}