package com.smartcity;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.PriorityQueue;

/**
 * Central 911/112 control room managing vehicles, incoming emergencies,
 * nearest-unit dispatch, and priority queuing when all matching units are busy.
 */
public class ControlRoom {

    private final List<EmergencyUnit> units;
    private final List<Emergency> emergencyLog = new ArrayList<>();
    private final PriorityQueue<Emergency> waitingQueue = new PriorityQueue<>(
            Comparator.comparingInt((Emergency e) -> e.getUrgency().priority).reversed()
                    .thenComparingInt(Emergency::getSequence));

    private int callSequence;
    private int totalCost;

    public ControlRoom(List<EmergencyUnit> units) {
        this.units = List.copyOf(units);
    }

    /** Logs a new 911 emergency and immediately dispatches the nearest free vehicle if available. */
    public String logEmergency(String callerName, Emergency.Type type,
                               Emergency.Area area, Emergency.Urgency urgency) {
        callSequence++;
        Emergency emergency = new Emergency(callSequence, callerName, type, area, urgency);
        emergencyLog.add(emergency);

        Optional<EmergencyUnit> nearest = findNearestAvailableUnit(type, area);
        if (nearest.isPresent()) {
            EmergencyUnit unit = nearest.get();
            assign(unit, emergency);
            int distanceKm = unit.distanceKmTo(area);
            return "Emergency " + emergency.getId() + " logged at " + emergency.getFormattedTime() + ".\n"
                    + "Dispatched: " + unit.getUnitId() + " (" + unit.getVehicleType().getLabel()
                    + " from " + unit.getStationArea().getLabel() + ") | Distance: " + distanceKm
                    + " km | ETA: " + emergency.getEtaMinutes() + " mins | Cost: $" + urgency.cost;
        }

        waitingQueue.offer(emergency);
        return "Emergency " + emergency.getId() + " logged at " + emergency.getFormattedTime() + ".\n"
                + "All " + type.getLabel() + " units are currently busy — placed in WAITING queue ("
                + urgency + " priority).";
    }

    /** Marks an active emergency resolved, frees its unit, and serves the top waiting call if any. */
    public String resolveEmergency(Emergency emergency) {
        if (emergency.getStatus() != Emergency.Status.ACTIVE) {
            return emergency.getId() + " is not currently active.";
        }
        EmergencyUnit freedUnit = emergency.getAssignedUnit();
        emergency.markResolved();
        totalCost += emergency.getUrgency().cost;
        freedUnit.releaseFromCall();

        StringBuilder result = new StringBuilder();
        result.append("Resolved ").append(emergency.getId())
                .append(" (").append(emergency.getType().getLabel())
                .append(" at ").append(emergency.getArea().getLabel())
                .append("). ").append(freedUnit.getUnitId()).append(" is now AVAILABLE.");

        Optional<Emergency> nextCall = pollHighestWaitingFor(freedUnit);
        if (nextCall.isPresent()) {
            Emergency waiting = nextCall.get();
            assign(freedUnit, waiting);
            result.append("\nAuto-dispatched ").append(freedUnit.getUnitId())
                    .append(" to waiting ").append(waiting.getUrgency())
                    .append(" call ").append(waiting.getId())
                    .append(" (").append(waiting.getArea().getLabel())
                    .append(", ETA ").append(waiting.getEtaMinutes()).append(" mins).");
        }
        return result.toString();
    }

    private void assign(EmergencyUnit unit, Emergency emergency) {
        int eta = unit.estimateEtaMinutes(emergency.getArea());
        unit.assignTo(emergency);
        emergency.assignUnit(unit, eta);
    }

    private Optional<EmergencyUnit> findNearestAvailableUnit(Emergency.Type type, Emergency.Area area) {
        return units.stream()
                .filter(u -> u.canHandle(type))
                .min(Comparator.comparingInt(u -> u.distanceKmTo(area)));
    }

    private Optional<Emergency> pollHighestWaitingFor(EmergencyUnit unit) {
        List<Emergency> skipped = new ArrayList<>();
        Emergency match = null;
        while (!waitingQueue.isEmpty()) {
            Emergency candidate = waitingQueue.poll();
            if (candidate.getStatus() == Emergency.Status.WAITING
                    && unit.canHandle(candidate.getType())) {
                match = candidate;
                break;
            }
            skipped.add(candidate);
        }
        waitingQueue.addAll(skipped);
        return Optional.ofNullable(match);
    }

    public List<EmergencyUnit> getUnits() {
        return units;
    }

    public List<Emergency> getAllEmergencies() {
        return List.copyOf(emergencyLog);
    }

    public List<Emergency> getActiveEmergencies() {
        return emergencyLog.stream()
                .filter(e -> e.getStatus() == Emergency.Status.ACTIVE)
                .toList();
    }

    public long countByStatus(Emergency.Status status) {
        return emergencyLog.stream()
                .filter(e -> e.getStatus() == status)
                .count();
    }

    public long countByType(Emergency.Type type) {
        return emergencyLog.stream()
                .filter(e -> e.getType() == type)
                .count();
    }

    public int getTotalCost() {
        return totalCost;
    }
}
