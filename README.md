# CPU and Disk Scheduling Simulator

**Course: ICS26012 – Operating Systems, 3ITA**

**Group: Aggin**

**Term: 1st Semester, AY 2026–2027**

**Repository:** https://github.com/johann-ballesteros/Aggin-3ITA-ICS26012-FinalsProject

A stand-alone Java (Swing) application that simulates CPU scheduling and disk
scheduling algorithms. It shows a Gantt chart or head-path graph, a
step-by-step table, and performance metrics. All results are computed by the
algorithms. Nothing is hard-coded.

## Team

```
| Johann Sebastian Ballesteros | Leader             | SCAN                     |
| Eyric Jan Bandong            | Documentation Lead | Shortest Job First (SJF) |
| Sam Aeron Certeza            | Testing Lead       | LOOK                     |
| Dominic Cyrus Lu             | Testing Lead       | Multilevel Queue (MLQ)   |
| Matthew James C. Velasco     | Video Lead         | Priority (Preemptive)    |
```

## Algorithms

**CPU scheduling**

- Shortest Job First (non-preemptive)
- Priority (preemptive)
- Multilevel Queue (Queue 1: Round Robin, Queue 2: FCFS)

**Disk scheduling**

- LOOK
- SCAN

## Requirements

- Java JDK/JRE **version "22.0.2" 2024-07-16** or newer
- No other software, database, or internet connection is needed

## How to Run

Double-click `Aggin_ICS26012.jar`(included in SourceCode.zip), or run from a terminal:

```
java -jar Aggin_ICS26012.jar
```

## How to Build from Source

Run these from the project root (the folder that contains `src/`):

```
mkdir out
javac -d out -sourcepath src src/main/Main.java
```

Then build and run the JAR:

```
jar cfm Aggin_ICS26012.jar manifest.txt -C out .
java -jar Aggin_ICS26012.jar
```

## How to Use

1. Choose an algorithm from the Main Menu.
2. Enter the input, or press **Load Sample Data**.
   - **CPU**: use Add Row/Remove Row to set the number of processes (up to 20).
     Enter arrival time and burst time per process. Priority applies to the Priority
     algorithm only. Queue (1–2) and Time Quantum apply to MLQ only. Process IDs
     (P1, P2, …) are assigned automatically in row order.
   - **Disk:** enter the request queue (up to 50 cylinders, separated by spaces or commas),
     initial head position, disk size, seek rate (ms per cylinder), and initial direction
     (Left = toward cylinder 0, Right = toward the last cylinder).
3. Press **Run**.
4. **Reset / Clear** empties the inputs and results. **Back to Menu** returns to the menu.

## Output

- **CPU:** Gantt chart on a time scale (idle time shown); completion, turnaround, waiting,
  and response time per process; their averages; CPU utilization; throughput.
- **Disk:** seek sequence; head movement per step; total head movement; average seek
  distance; total seek time; head-path graph.

## Conventions Followed

- Time starts at 0 in whole time units. Context-switch time is 0. Idle CPU time is shown in the Gantt chart.
- CPU ties: earlier arrival first, then lower PID.
- Priority: a lower number means a higher priority. No aging. Preemption happens only if the new priority is strictly higher.
- Round Robin / MLQ Queue 1: a new arrival is queued before a preempted process when both enter at the same instant.
- Turnaround = Completion − Arrival. Waiting = Turnaround − Burst. Response = First CPU time − Arrival.
- Utilization = busy time ÷ total time × 100. Throughput = processes ÷ total time.
- Cylinders run from 0 to N−1 (default N = 200). Head movement is the sum of absolute differences between successive head positions.
- Duplicate requests are served consecutively (zero movement).
- SCAN travels to the physical end of the disk. LOOK turns around at the last pending request.

## Project Structure

```
ICS26012-Project/
├── src/
│   ├── cpu/    CPU schedulers (CPUScheduler interface, SJF, PriorityPreemptive, MultiLevelQueue, CPUResult)
│   ├── disk/   Disk schedulers (DiskScheduler interface, SCAN, LOOK, DiskResult)
│   ├── gui/    Swing screens (MainFrame, MainMenu, CPUPanel, DiskPanel, result panels, Gantt chart)
│   └── main/   Main.java (entry point)
├── manifest.txt
└── README.md
```

Algorithm logic is kept separate from the user interface. Each algorithm implements
`CPUScheduler` or `DiskScheduler`, so the GUI works with any of them unchanged.

## Troubleshooting

| Problem                           | Fix                                                                               |
| --------------------------------- | --------------------------------------------------------------------------------- |
| `java` is not recognized          | Install the JDK/JRE and add it to your PATH.                                      |
| "Unsupported class version" error | Your Java is older than the one used to build. Install version "22.0.2" or newer. |
| JAR does not open on double-click | Run `java -jar Aggin_ICS26012.jar` from a terminal.                               |
| "Invalid input" message           | Read the message. It names the field and the allowed range.                       |

## Tool Declaration

See Appendix D of the documentation for libraries, online sources, and AI tools used.
