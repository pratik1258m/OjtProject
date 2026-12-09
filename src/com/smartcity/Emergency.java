package com.smartcity;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

/**
 * Represents a real-world 911/112 emergency call logged in SmartCity.
 */
public class Emergency {

    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("HH:mm:ss");

    /** Real city districts with relative coordinates in km for distance/ETA calculation. */
    public enum Area {
        DOWNTOWN("Downtown", 0, 0),
        CENTRAL_HOSPITAL("Central Hospital", 2, 1),
        NORTH_SUBURB("North Suburb", 1, 5),
        INDUSTRIAL_PARK("Industrial Park", 6, 2),
        HARBOR("Harbor", 5, 6);

        private final String label;
        private final int xKm;
        private final int yKm;

        Area(String label, int xKm, int yKm) {
            this.label = label;
            this.xKm = xKm;
            this.yKm = yKm;
        }

        public String getLabel() {
            return label;
        }

        /** Distance between two city areas in kilometers. */
        public int distanceKmTo(Area other) {
            return Math.abs(this.xKm - other.xKm) + Math.abs(this.yKm - other.yKm);
        }
    }

    public enum Type {
        MEDICAL("Medical"),
        FIRE("Fire"),
        CRIME("Crime");

        private final String label;

        Type(String label) {
            this.label = label;
        }

        public String getLabel() {
            return label;
        }
    }

    public enum Urgency {
        LOW(1, 500),
        MEDIUM(2, 1200),
        HIGH(3, 2500),
        CRITICAL(4, 5000);

        public final int priority;
        public final int cost;

        Urgency(int priority, int cost) {
            this.priority = priority;
            this.cost = cost;
        }
    }

    public enum Status {
        WAITING, ACTIVE, RESOLVED
    }

    private final int sequence;
    private final String id;
    private final String callerName;
    private final Type type;
    private final Area area;
    private final Urgency urgency;
    private final LocalTime reportedAt;

    private Status status = Status.WAITING;
    private EmergencyUnit assignedUnit;
    private int etaMinutes;

    public Emergency(int sequence, String callerName, Type type, Area area, Urgency urgency) {
        this.sequence = sequence;
        this.id = "EMG-" + sequence;
        this.callerName = callerName;
        this.type = type;
        this.area = area;
        this.urgency = urgency;
        this.reportedAt = LocalTime.now();
    }

    public void assignUnit(EmergencyUnit unit, int etaMinutes) {
        this.assignedUnit = unit;
        this.etaMinutes = etaMinutes;
        this.status = Status.ACTIVE;
    }

    public void markResolved() {
        this.status = Status.RESOLVED;
    }

    public int getSequence() {
        return sequence;
    }

    public String getId() {
        return id;
    }

    public String getCallerName() {
        return callerName;
    }

    public Type getType() {
        return type;
    }

    public Area getArea() {
        return area;
    }

    public Urgency getUrgency() {
        return urgency;
    }

    public String getFormattedTime() {
        return reportedAt.format(TIME_FMT);
    }

    public Status getStatus() {
        return status;
    }

    public EmergencyUnit getAssignedUnit() {
        return assignedUnit;
    }

    public int getEtaMinutes() {
        return etaMinutes;
    }
}
