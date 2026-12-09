package com.smartcity;

/**
 * Represents an emergency incident reported somewhere in the city.
 */
public class Incident {

    public enum Type {
        MEDICAL, FIRE, CRIME
    }

    public enum Severity {
        LOW(1, 1, 500),
        MEDIUM(2, 2, 1200),
        HIGH(3, 3, 2500),
        CRITICAL(4, 4, 5000);

        public final int priority;
        public final int ticksToResolve;
        public final int cost;

        Severity(int priority, int ticksToResolve, int cost) {
            this.priority = priority;
            this.ticksToResolve = ticksToResolve;
            this.cost = cost;
        }
    }

    public enum Status {
        PENDING, ASSIGNED, RESOLVED, MISSED
    }

    private final String id;
    private final Type type;
    private final Severity severity;
    private final Position position;
    private final int createdStep;

    private Status status = Status.PENDING;
    private int remainingTicks;
    private String assignedUnitId;

    public Incident(String id, Type type, Severity severity, Position position, int createdStep) {
        this.id = id;
        this.type = type;
        this.severity = severity;
        this.position = position;
        this.createdStep = createdStep;
        this.remainingTicks = severity.ticksToResolve;
    }

    public void assign(String unitId) {
        this.assignedUnitId = unitId;
        this.status = Status.ASSIGNED;
    }

    public boolean workOneStep() {
        if (remainingTicks > 0) {
            remainingTicks--;
        }
        if (remainingTicks == 0) {
            status = Status.RESOLVED;
            return true;
        }
        return false;
    }

    public void markMissed() {
        status = Status.MISSED;
    }

    public String getId() {
        return id;
    }

    public Type getType() {
        return type;
    }

    public Severity getSeverity() {
        return severity;
    }

    public Position getPosition() {
        return position;
    }

    public int getCreatedStep() {
        return createdStep;
    }

    public Status getStatus() {
        return status;
    }

    public int getRemainingTicks() {
        return remainingTicks;
    }

    public String getAssignedUnitId() {
        return assignedUnitId;
    }
}
