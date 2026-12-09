package com.smartcity;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.PriorityQueue;

/**
 * Manages the city's units, pending emergency queue, dispatch logic, and stats.
 */
public class Dispatcher {

    public static final int MAX_WAIT_STEPS = 8;

    private final List<Unit> units;
    private final List<Incident> allIncidents = new ArrayList<>();
    private final PriorityQueue<Incident> pendingQueue = new PriorityQueue<>(
            Comparator.comparingInt((Incident i) -> i.getSeverity().priority).reversed()
                    .thenComparingInt(Incident::getCreatedStep));

    private int stepCount;
    private int incidentCounter;
    private int resolvedCount;
    private int missedCount;
    private int totalCost;

    public Dispatcher(List<Unit> units) {
        this.units = List.copyOf(units);
    }

    /** Creates a new incident and immediately tries to dispatch the nearest idle matching unit. */
    public String reportIncident(Incident.Type type, Incident.Severity severity, Position pos) {
        incidentCounter++;
        String id = "INC-" + incidentCounter;
        Incident incident = new Incident(id, type, severity, pos, stepCount);
        allIncidents.add(incident);
        pendingQueue.offer(incident);

        Optional<Unit> unit = findNearestUnit(incident);
        if (unit.isPresent()) {
            pendingQueue.remove(incident);
            Unit chosen = unit.get();
            chosen.assign(incident);
            int dist = chosen.getPosition().distanceTo(pos);
            return "Reported " + id + " (" + severity + " " + type + " at " + pos + "). "
                    + "Dispatched " + chosen.getId() + " (distance " + dist + ").";
        }
        return "Reported " + id + " (" + severity + " " + type + " at " + pos + "). "
                + "No free unit right now — queued as PENDING.";
    }

    /** Advances all units and dispatches any waiting incidents. */
    public List<String> step() {
        stepCount++;
        List<String> events = new ArrayList<>();

        for (Unit unit : units) {
            String msg = unit.step(this);
            if (msg != null) {
                events.add(msg);
            }
        }

        List<Incident> stillWaiting = new ArrayList<>();
        while (!pendingQueue.isEmpty()) {
            Incident inc = pendingQueue.poll();
            if (stepCount - inc.getCreatedStep() > MAX_WAIT_STEPS) {
                inc.markMissed();
                missedCount++;
                events.add(inc.getId() + " MISSED (waited too long).");
                continue;
            }
            Optional<Unit> unit = findNearestUnit(inc);
            if (unit.isPresent()) {
                Unit chosen = unit.get();
                chosen.assign(inc);
                events.add("Dispatched " + chosen.getId() + " to waiting " + inc.getId());
            } else {
                stillWaiting.add(inc);
            }
        }
        pendingQueue.addAll(stillWaiting);

        return events;
    }

    public Optional<Unit> findNearestUnit(Incident incident) {
        return units.stream()
                .filter(u -> u.isAvailableFor(incident.getType()))
                .min(Comparator.comparingInt(u -> u.getPosition().distanceTo(incident.getPosition())));
    }

    public void recordResolved(int cost) {
        resolvedCount++;
        totalCost += cost;
    }

    public List<Unit> getUnits() {
        return units;
    }

    public List<Incident> getOpenIncidents() {
        return allIncidents.stream()
                .filter(i -> i.getStatus() == Incident.Status.PENDING
                        || i.getStatus() == Incident.Status.ASSIGNED)
                .toList();
    }

    public int getStepCount() {
        return stepCount;
    }

    public int getTotalReported() {
        return allIncidents.size();
    }

    public int getResolvedCount() {
        return resolvedCount;
    }

    public int getMissedCount() {
        return missedCount;
    }

    public int getTotalCost() {
        return totalCost;
    }
}
