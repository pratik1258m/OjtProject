package com.smartcity;

import java.util.List;
import java.util.Scanner;

/**
 * Simple menu-driven console entry point for SmartCity Emergency Response.
 */
public class Main {

    public static void main(String[] args) {
        Dispatcher dispatcher = new Dispatcher(List.of(
                new Unit("AMB-1", Unit.Type.AMBULANCE, new Position(4, 4)),
                new Unit("AMB-2", Unit.Type.AMBULANCE, new Position(1, 1)),
                new Unit("FIR-1", Unit.Type.FIRE_TRUCK, new Position(8, 2)),
                new Unit("FIR-2", Unit.Type.FIRE_TRUCK, new Position(2, 7)),
                new Unit("POL-1", Unit.Type.POLICE_CAR, new Position(1, 4)),
                new Unit("POL-2", Unit.Type.POLICE_CAR, new Position(4, 1))
        ));

        try (Scanner scanner = new Scanner(System.in, "UTF-8")) {
            System.out.println("=== SmartCity Emergency Response ===");

            boolean running = true;
            while (running) {
                printMenu();
                String choice = readLine(scanner);
                if (choice == null) {
                    break;
                }
                switch (choice.trim()) {
                    case "1" -> handleReport(scanner, dispatcher);
                    case "2" -> handleStep(dispatcher);
                    case "3" -> printStatus(dispatcher);
                    case "4" -> printStats(dispatcher);
                    case "5" -> running = false;
                    default -> System.out.println("Please enter a number from 1 to 5.");
                }
            }
            System.out.println("Goodbye!");
        }
    }

    private static void printMenu() {
        System.out.println();
        System.out.println("1. Report Emergency (Medical / Fire / Crime)");
        System.out.println("2. Advance 1 Step (Move & Resolve)");
        System.out.println("3. View Units & Active Incidents");
        System.out.println("4. View Stats");
        System.out.println("5. Exit");
        System.out.print("Choose (1-5): ");
    }

    private static void handleReport(Scanner scanner, Dispatcher dispatcher) {
        Incident.Type type = askType(scanner);
        if (type == null) {
            return;
        }
        Incident.Severity severity = askSeverity(scanner);
        if (severity == null) {
            return;
        }
        Position pos = askPosition(scanner);
        if (pos == null) {
            return;
        }
        System.out.println(dispatcher.reportIncident(type, severity, pos));
    }

    private static Incident.Type askType(Scanner scanner) {
        while (true) {
            System.out.print("Emergency type (1=Medical, 2=Fire, 3=Crime): ");
            String input = readLine(scanner);
            if (input == null) {
                return null;
            }
            switch (input.trim()) {
                case "1" -> { return Incident.Type.MEDICAL; }
                case "2" -> { return Incident.Type.FIRE; }
                case "3" -> { return Incident.Type.CRIME; }
                default -> System.out.println("Please enter 1, 2, or 3.");
            }
        }
    }

    private static Incident.Severity askSeverity(Scanner scanner) {
        while (true) {
            System.out.print("Severity (1=Low, 2=Medium, 3=High, 4=Critical): ");
            String input = readLine(scanner);
            if (input == null) {
                return null;
            }
            switch (input.trim()) {
                case "1" -> { return Incident.Severity.LOW; }
                case "2" -> { return Incident.Severity.MEDIUM; }
                case "3" -> { return Incident.Severity.HIGH; }
                case "4" -> { return Incident.Severity.CRITICAL; }
                default -> System.out.println("Please enter 1, 2, 3, or 4.");
            }
        }
    }

    private static Position askPosition(Scanner scanner) {
        while (true) {
            System.out.print("Row (0-9, or 'row col' like 3 7): ");
            String input = readLine(scanner);
            if (input == null) {
                return null;
            }
            String[] parts = input.trim().split("\\s+");
            try {
                if (parts.length == 2) {
                    return new Position(Integer.parseInt(parts[0]), Integer.parseInt(parts[1]));
                }
                if (parts.length == 1 && !parts[0].isEmpty()) {
                    int row = Integer.parseInt(parts[0]);
                    if (row < Position.MIN || row > Position.MAX) {
                        System.out.println("Row must be between 0 and 9.");
                        continue;
                    }
                    System.out.print("Col (0-9): ");
                    String colInput = readLine(scanner);
                    if (colInput == null) {
                        return null;
                    }
                    int col = Integer.parseInt(colInput.trim());
                    return new Position(row, col);
                }
                System.out.println("Please enter a row (0-9) or 'row col' like 3 7.");
            } catch (IllegalArgumentException ex) {
                System.out.println("Invalid coordinates (" + ex.getMessage() + "). Try again.");
            }
        }
    }

    private static void handleStep(Dispatcher dispatcher) {
        List<String> events = dispatcher.step();
        System.out.println("--- Step #" + dispatcher.getStepCount() + " ---");
        if (events.isEmpty()) {
            System.out.println("Nothing active right now. Press 1 to report an emergency.");
        } else {
            for (String event : events) {
                System.out.println("- " + event);
            }
        }
    }

    private static void printStatus(Dispatcher dispatcher) {
        System.out.println("--- Units ---");
        for (Unit u : dispatcher.getUnits()) {
            String extra = u.getAssignedIncident() == null
                    ? ""
                    : " -> " + u.getAssignedIncident().getId();
            System.out.printf("  %-6s %-10s %-9s at %s%s%n",
                    u.getId(), u.getType(), u.getStatus(), u.getPosition(), extra);
        }

        List<Incident> open = dispatcher.getOpenIncidents();
        System.out.println("--- Active Incidents ---");
        if (open.isEmpty()) {
            System.out.println("  None");
        } else {
            for (Incident inc : open) {
                String assigned = inc.getAssignedUnitId() == null ? "waiting" : inc.getAssignedUnitId();
                System.out.printf("  %-6s %-7s %-8s at %s [%s, %d steps left]%n",
                        inc.getId(), inc.getType(), inc.getSeverity(),
                        inc.getPosition(), assigned, inc.getRemainingTicks());
            }
        }
    }

    private static void printStats(Dispatcher dispatcher) {
        System.out.println("--- Stats ---");
        System.out.println("  Steps Run : " + dispatcher.getStepCount());
        System.out.println("  Reported  : " + dispatcher.getTotalReported());
        System.out.println("  Resolved  : " + dispatcher.getResolvedCount());
        System.out.println("  Missed    : " + dispatcher.getMissedCount());
        System.out.println("  Total Cost: $" + dispatcher.getTotalCost());
    }

    private static String readLine(Scanner scanner) {
        return scanner.hasNextLine() ? scanner.nextLine() : null;
    }
}
