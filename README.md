# SmartCity Emergency Response Simulator

A simple, single-threaded, menu-driven Core Java 17 console simulator of a city's emergency dispatch system — no Maven, no threads, no databases, and no file I/O.

## Project Structure

All code lives in 5 files under `src/com/smartcity/`:

| File | Purpose |
| :--- | :--- |
| [Position.java](src/com/smartcity/Position.java) | `(row, col)` grid coordinate (`0..9`), Manhattan distance, and step movement |
| [Incident.java](src/com/smartcity/Incident.java) | Emergency incident (`MEDICAL`, `FIRE`, `CRIME`), severity, status, and remaining steps |
| [Unit.java](src/com/smartcity/Unit.java) | Responder (`AMBULANCE`, `FIRE_TRUCK`, `POLICE_CAR`) and step lifecycle (`IDLE -> EN_ROUTE -> ON_SCENE -> RETURNING`) |
| [Dispatcher.java](src/com/smartcity/Dispatcher.java) | `PriorityQueue` ordered by severity/age, nearest-idle-unit dispatch, and totals |
| [Main.java](src/com/smartcity/Main.java) | Numbered console menu (`1`–`5`) reading user input with `Scanner` |

## How to Run

```bash
mkdir -p out
javac --release 17 -d out src/com/smartcity/*.java
java -cp out com.smartcity.Main
```

Or click **Run** on `Main.java` in your IDE.

## Sample Session

```text
=== SmartCity Emergency Response ===

1. Report Emergency (Medical / Fire / Crime)
2. Advance 1 Step (Move & Resolve)
3. View Units & Active Incidents
4. View Stats
5. Exit
Choose (1-5): 1
Emergency type (1=Medical, 2=Fire, 3=Crime): 2
Severity (1=Low, 2=Medium, 3=High, 4=Critical): 3
Row (0-9, or 'row col' like 3 7): 3 7
Reported INC-1 (HIGH FIRE at (3,7)). Dispatched FIR-2 (distance 1).

1. Report Emergency (Medical / Fire / Crime)
2. Advance 1 Step (Move & Resolve)
3. View Units & Active Incidents
4. View Stats
5. Exit
Choose (1-5): 2
--- Step #1 ---
- FIR-2 arrived at INC-1 (3,7)

Choose (1-5): 4
--- Stats ---
  Steps Run : 1
  Reported  : 1
  Resolved  : 0
  Missed    : 0
  Total Cost: $0

Choose (1-5): 5
Goodbye!
```
