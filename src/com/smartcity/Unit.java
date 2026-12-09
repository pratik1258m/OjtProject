package com.smartcity;

/**
 * Represents an emergency response vehicle (Ambulance, FireTruck, or PoliceCar).
 */
public class Unit {

    public enum Type {
        AMBULANCE(Incident.Type.MEDICAL, 2),
        FIRE_TRUCK(Incident.Type.FIRE, 1),
        POLICE_CAR(Incident.Type.CRIME, 2);

        public final Incident.Type handles;
        public final int speed;

        Type(Incident.Type handles, int speed) {
            this.handles = handles;
            this.speed = speed;
        }
    }

    public enum Status {
        IDLE, EN_ROUTE, ON_SCENE, RETURNING
    }

    private final String id;
    private final Type type;
    private final Position homeBase;

    private Position position;
    private Status status = Status.IDLE;
    private Incident assignedIncident;
    private int resolvedCount;

    public Unit(String id, Type type, Position homeBase) {
        this.id = id;
        this.type = type;
        this.homeBase = homeBase;
        this.position = homeBase;
    }

    public boolean isAvailableFor(Incident.Type incidentType) {
        return status == Status.IDLE && type.handles == incidentType;
    }

    public void assign(Incident incident) {
        this.assignedIncident = incident;
        incident.assign(id);
        this.status = position.equals(incident.getPosition()) ? Status.ON_SCENE : Status.EN_ROUTE;
    }

    /** Advances this unit by 1 simulation step and returns a short status message (or null). */
    public String step(Dispatcher statsTarget) {
        switch (status) {
            case IDLE -> {
                return null;
            }
            case EN_ROUTE -> {
                position = position.moveToward(assignedIncident.getPosition(), type.speed);
                if (position.equals(assignedIncident.getPosition())) {
                    status = Status.ON_SCENE;
                    return id + " arrived at " + assignedIncident.getId() + " " + position;
                }
                return id + " moving toward " + assignedIncident.getId() + " (now at " + position + ")";
            }
            case ON_SCENE -> {
                boolean done = assignedIncident.workOneStep();
                if (done) {
                    Incident finished = assignedIncident;
                    assignedIncident = null;
                    resolvedCount++;
                    statsTarget.recordResolved(finished.getSeverity().cost);
                    status = position.equals(homeBase) ? Status.IDLE : Status.RETURNING;
                    return id + " RESOLVED " + finished.getId() + " (cost $" + finished.getSeverity().cost + ")";
                }
                int left = assignedIncident.getRemainingTicks();
                return id + " working on " + assignedIncident.getId()
                        + " (" + left + (left == 1 ? " step left)" : " steps left)");
            }
            case RETURNING -> {
                position = position.moveToward(homeBase, type.speed);
                if (position.equals(homeBase)) {
                    status = Status.IDLE;
                    return id + " returned to base " + homeBase;
                }
                return id + " returning to base (now at " + position + ")";
            }
        }
        return null;
    }

    public String getId() {
        return id;
    }

    public Type getType() {
        return type;
    }

    public Position getPosition() {
        return position;
    }

    public Status getStatus() {
        return status;
    }

    public Incident getAssignedIncident() {
        return assignedIncident;
    }

    public int getResolvedCount() {
        return resolvedCount;
    }
}
