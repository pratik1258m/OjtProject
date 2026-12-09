# SmartCity 911 Emergency Control Room

A clean, real-world, menu-driven Core Java 17 console system simulating a city emergency dispatch center — no Maven, no threads, no databases, and no file I/O.

## Project Structure

Only 4 plain Java files under `src/com/smartcity/`:

| File | Purpose |
| :--- | :--- |
| [Emergency.java](src/com/smartcity/Emergency.java) | Emergency call record (`callerName`, `Type`, `Area`, `Urgency`, `Status`, timestamp, ETA) |
| [EmergencyUnit.java](src/com/smartcity/EmergencyUnit.java) | Emergency vehicle (`Ambulance`, `Fire Truck`, `Police Car`), station area, km distance/ETA, availability |
| [ControlRoom.java](src/com/smartcity/ControlRoom.java) | 911 control room: logs calls, dispatches nearest free vehicle, prioritizes waiting calls (`PriorityQueue`), tracks cost |
| [Main.java](src/com/smartcity/Main.java) | Interactive 1–6 console menu |

## How to Run

```bash
mkdir -p out
javac --release 17 -d out src/com/smartcity/*.java
java -cp out com.smartcity.Main
```

Or click **Run** on `Main.java` in VS Code / IntelliJ.

## Sample Session

```text
========================================
  SMARTCITY 911 EMERGENCY CONTROL ROOM
========================================

1. Report New Emergency (911 Call)
2. Complete / Resolve an Active Emergency
3. View All Emergency Vehicles
4. View Emergency Logs
5. View City Summary Report
6. Exit
Choose (1-6): 1
Caller Name: Rahul
Emergency Type (1=Medical, 2=Fire, 3=Crime): 2
Select City Area:
  1. Downtown
  2. Central Hospital
  3. North Suburb
  4. Industrial Park
  5. Harbor
Area (1-5): 4
Urgency (1=Low, 2=Medium, 3=High, 4=Critical): 3

Emergency EMG-1 logged at 14:58:54.
Dispatched: FIR-2 (Fire Truck from Industrial Park) | Distance: 0 km | ETA: 2 mins | Cost: $2500

Choose (1-6): 2
Active Emergencies:
  1. EMG-1 | Fire (HIGH) at Industrial Park | Caller: Rahul | Unit: FIR-2
Select number to resolve (0 to cancel): 1
Resolved EMG-1 (Fire at Industrial Park). FIR-2 is now AVAILABLE.

Choose (1-6): 5
--- City Summary Report ---
  Total Calls : 1
  Active      : 0
  Waiting     : 0
  Resolved    : 1
  Medical/Fire/Crime: 0 / 1 / 0
  Total Cost  : $2500

Choose (1-6): 6
System closed. Stay safe!
```
