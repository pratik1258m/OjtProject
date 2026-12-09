package com.smartcity;

import java.util.List;
import java.util.Scanner;

/**
 * Console UI for the SmartCity 911 Emergency Control Room.
 */
public class Main {

    public static void main(String[] args) {
        ControlRoom controlRoom = new ControlRoom(List.of(
                new EmergencyUnit("AMB-1", EmergencyUnit.VehicleType.AMBULANCE, Emergency.Area.CENTRAL_HOSPITAL),
                new EmergencyUnit("AMB-2", EmergencyUnit.VehicleType.AMBULANCE, Emergency.Area.NORTH_SUBURB),
                new EmergencyUnit("FIR-1", EmergencyUnit.VehicleType.FIRE_TRUCK, Emergency.Area.DOWNTOWN),
                new EmergencyUnit("FIR-2", EmergencyUnit.VehicleType.FIRE_TRUCK, Emergency.Area.INDUSTRIAL_PARK),
                new EmergencyUnit("POL-1", EmergencyUnit.VehicleType.POLICE_CAR, Emergency.Area.DOWNTOWN),
                new EmergencyUnit("POL-2", EmergencyUnit.VehicleType.POLICE_CAR, Emergency.Area.HARBOR)
        ));

        try (Scanner scanner = new Scanner(System.in, "UTF-8")) {
            System.out.println("========================================");
            System.out.println("  SMARTCITY 911 EMERGENCY CONTROL ROOM");
            System.out.println("========================================");

            boolean running = true;
            while (running) {
                printMenu();
                String choice = readLine(scanner);
                if (choice == null) {
                    break;
                }
                switch (choice.trim()) {
                    case "1" -> handleNewCall(scanner, controlRoom);
                    case "2" -> handleResolveCall(scanner, controlRoom);
                    case "3" -> showVehicles(controlRoom);
                    case "4" -> showEmergencyLogs(controlRoom);
                    case "5" -> showSummary(controlRoom);
                    case "6" -> running = false;
                    default -> System.out.println("Please enter a number from 1 to 6.");
                }
            }
            System.out.println("System closed. Stay safe!");
        }
    }

    private static void printMenu() {
        System.out.println();
        System.out.println("1. Report New Emergency (911 Call)");
        System.out.println("2. Complete / Resolve an Active Emergency");
        System.out.println("3. View All Emergency Vehicles");
        System.out.println("4. View Emergency Logs");
        System.out.println("5. View City Summary Report");
        System.out.println("6. Exit");
        System.out.print("Choose (1-6): ");
    }

    private static void handleNewCall(Scanner scanner, ControlRoom controlRoom) {
        System.out.print("Caller Name: ");
        String caller = readLine(scanner);
        if (caller == null) {
            return;
        }
        caller = caller.isBlank() ? "Anonymous" : caller.trim();

        Emergency.Type type = askEmergencyType(scanner);
        Emergency.Area area = askArea(scanner);
        Emergency.Urgency urgency = askUrgency(scanner);
        if (type == null || area == null || urgency == null) {
            return;
        }

        System.out.println();
        System.out.println(controlRoom.logEmergency(caller, type, area, urgency));
    }

    private static Emergency.Type askEmergencyType(Scanner scanner) {
        while (true) {
            System.out.print("Emergency Type (1=Medical, 2=Fire, 3=Crime): ");
            String input = readLine(scanner);
            if (input == null) {
                return null;
            }
            switch (input.trim()) {
                case "1" -> { return Emergency.Type.MEDICAL; }
                case "2" -> { return Emergency.Type.FIRE; }
                case "3" -> { return Emergency.Type.CRIME; }
                default -> System.out.println("Please enter 1, 2, or 3.");
            }
        }
    }

    private static Emergency.Area askArea(Scanner scanner) {
        Emergency.Area[] areas = Emergency.Area.values();
        while (true) {
            System.out.println("Select City Area:");
            for (int i = 0; i < areas.length; i++) {
                System.out.println("  " + (i + 1) + ". " + areas[i].getLabel());
            }
            System.out.print("Area (1-" + areas.length + "): ");
            String input = readLine(scanner);
            if (input == null) {
                return null;
            }
            try {
                int idx = Integer.parseInt(input.trim()) - 1;
                if (idx >= 0 && idx < areas.length) {
                    return areas[idx];
                }
            } catch (NumberFormatException ignored) {
                // Re-prompt below.
            }
            System.out.println("Please enter a number from 1 to " + areas.length + ".");
        }
    }

    private static Emergency.Urgency askUrgency(Scanner scanner) {
        while (true) {
            System.out.print("Urgency (1=Low, 2=Medium, 3=High, 4=Critical): ");
            String input = readLine(scanner);
            if (input == null) {
                return null;
            }
            switch (input.trim()) {
                case "1" -> { return Emergency.Urgency.LOW; }
                case "2" -> { return Emergency.Urgency.MEDIUM; }
                case "3" -> { return Emergency.Urgency.HIGH; }
                case "4" -> { return Emergency.Urgency.CRITICAL; }
                default -> System.out.println("Please enter 1, 2, 3, or 4.");
            }
        }
    }

    private static void handleResolveCall(Scanner scanner, ControlRoom controlRoom) {
        List<Emergency> active = controlRoom.getActiveEmergencies();
        if (active.isEmpty()) {
            System.out.println("No active emergencies to resolve.");
            return;
        }
        System.out.println("Active Emergencies:");
        for (int i = 0; i < active.size(); i++) {
            Emergency e = active.get(i);
            System.out.printf("  %d. %s | %s (%s) at %s | Caller: %s | Unit: %s%n",
                    i + 1, e.getId(), e.getType().getLabel(), e.getUrgency(),
                    e.getArea().getLabel(), e.getCallerName(), e.getAssignedUnit().getUnitId());
        }
        System.out.print("Select number to resolve (0 to cancel): ");
        String input = readLine(scanner);
        if (input == null) {
            return;
        }
        try {
            int choice = Integer.parseInt(input.trim());
            if (choice == 0) {
                return;
            }
            if (choice >= 1 && choice <= active.size()) {
                System.out.println(controlRoom.resolveEmergency(active.get(choice - 1)));
                return;
            }
        } catch (NumberFormatException ignored) {
            // Fall through to error message.
        }
        System.out.println("Invalid selection.");
    }

    private static void showVehicles(ControlRoom controlRoom) {
        System.out.println("--- Emergency Vehicles ---");
        for (EmergencyUnit u : controlRoom.getUnits()) {
            String status = u.isAvailable()
                    ? "AVAILABLE"
                    : "ON CALL (" + u.getCurrentEmergencyId() + ")";
            System.out.printf("  %-6s %-11s | Station: %-17s | %-18s | Handled: %d%n",
                    u.getUnitId(), u.getVehicleType().getLabel(),
                    u.getStationArea().getLabel(), status, u.getCasesHandled());
        }
    }

    private static void showEmergencyLogs(ControlRoom controlRoom) {
        List<Emergency> all = controlRoom.getAllEmergencies();
        System.out.println("--- Emergency Call Log ---");
        if (all.isEmpty()) {
            System.out.println("  No emergencies reported yet.");
            return;
        }
        for (Emergency e : all) {
            String unitText = e.getAssignedUnit() == null
                    ? "Unassigned"
                    : e.getAssignedUnit().getUnitId() + " (ETA " + e.getEtaMinutes() + "m)";
            System.out.printf("  %s [%s] | %-8s %-7s | %-17s | Caller: %-10s | %s | $%d%n",
                    e.getId(), e.getFormattedTime(), e.getStatus(), e.getType().getLabel(),
                    e.getArea().getLabel(), e.getCallerName(), unitText, e.getUrgency().cost);
        }
    }

    private static void showSummary(ControlRoom controlRoom) {
        System.out.println("--- City Summary Report ---");
        System.out.println("  Total Calls : " + controlRoom.getAllEmergencies().size());
        System.out.println("  Active      : " + controlRoom.countByStatus(Emergency.Status.ACTIVE));
        System.out.println("  Waiting     : " + controlRoom.countByStatus(Emergency.Status.WAITING));
        System.out.println("  Resolved    : " + controlRoom.countByStatus(Emergency.Status.RESOLVED));
        System.out.println("  Medical/Fire/Crime: "
                + controlRoom.countByType(Emergency.Type.MEDICAL) + " / "
                + controlRoom.countByType(Emergency.Type.FIRE) + " / "
                + controlRoom.countByType(Emergency.Type.CRIME));
        System.out.println("  Total Cost  : $" + controlRoom.getTotalCost());
    }

    private static String readLine(Scanner scanner) {
        return scanner.hasNextLine() ? scanner.nextLine() : null;
    }
}
