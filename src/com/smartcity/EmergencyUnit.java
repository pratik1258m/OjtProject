package com.smartcity;

/**
 * Represents a real-world emergency vehicle stationed in a city district.
 */
public class EmergencyUnit {

    public enum VehicleType {
        AMBULANCE("Ambulance", Emergency.Type.MEDICAL, 2),
        FIRE_TRUCK("Fire Truck", Emergency.Type.FIRE, 1),
        POLICE_CAR("Police Car", Emergency.Type.CRIME, 2);

        private final String label;
        private final Emergency.Type handles;
        private final int speedTier;

        VehicleType(String label, Emergency.Type handles, int speedTier) {
            this.label = label;
            this.handles = handles;
            this.speedTier = speedTier;
        }

        public String getLabel() {
            return label;
        }
    }

    private final String unitId;
    private final VehicleType vehicleType;
    private final Emergency.Area stationArea;

    private boolean available = true;
    private String currentEmergencyId;
    private int casesHandled;

    public EmergencyUnit(String unitId, VehicleType vehicleType, Emergency.Area stationArea) {
        this.unitId = unitId;
        this.vehicleType = vehicleType;
        this.stationArea = stationArea;
    }

    public boolean canHandle(Emergency.Type emergencyType) {
        return available && vehicleType.handles == emergencyType;
    }

    public int distanceKmTo(Emergency.Area targetArea) {
        return stationArea.distanceKmTo(targetArea);
    }

    public int estimateEtaMinutes(Emergency.Area targetArea) {
        int km = distanceKmTo(targetArea);
        return Math.max(2, (km * 2) / vehicleType.speedTier);
    }

    public void assignTo(Emergency emergency) {
        this.available = false;
        this.currentEmergencyId = emergency.getId();
    }

    public void releaseFromCall() {
        this.available = true;
        this.currentEmergencyId = null;
        this.casesHandled++;
    }

    public String getUnitId() {
        return unitId;
    }

    public VehicleType getVehicleType() {
        return vehicleType;
    }

    public Emergency.Area getStationArea() {
        return stationArea;
    }

    public boolean isAvailable() {
        return available;
    }

    public String getCurrentEmergencyId() {
        return currentEmergencyId;
    }

    public int getCasesHandled() {
        return casesHandled;
    }
}
