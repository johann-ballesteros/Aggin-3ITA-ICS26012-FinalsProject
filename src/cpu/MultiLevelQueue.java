package cpu;

import cpu.CPUScheduler.CPUProcess;

import java.util.ArrayList;
import java.util.List;

/*
- Algorithm: Multilevel Queue (MLQ) Scheduling
- Type: Non-preemptive across queues (Queue 1 Round Robin; Queue 2 FCFS to completion)
- Owner: Dominic Cyrus Lu
 *
- Queue 1 - Foreground (Round Robin, time quantum)  highest priority
- Queue 2 - Background (FCFS)                       lowest priority
- Queue 2 runs only when Queue 1 is empty. A running process is never preempted
- by a new arrival. When a new arrival and a quantum-expired process reach Queue 1
- at the same instant, the new arrival is queued first (project convention).
 */
public class MultiLevelQueue implements CPUScheduler {

    @Override
    public String getName() { return "Multilevel Queue (MLQ)"; }

    @Override
    public String getType() { return "Non-preemptive"; }

    @Override
    public boolean usesQueueLevel() { return true; }

    @Override
    public boolean usesTimeQuantum() { return true; }

    /** Run-time state for one process during the simulation. */
    private static final class State {
        final CPUProcess process;
        int remaining;
        int firstStart = -1;
        int completion;
        boolean admitted = false;   // already placed in a queue?

        State(CPUProcess process) {
            this.process = process;
            this.remaining = process.getBurstTime();
        }
    }

    /** Next not-yet-admitted process that has arrived by 'time' (earliest arrival, then lowest PID). */
    private State nextArrived(List<State> states, int time) {
        State best = null;
        for (State s : states) {
            if (s.admitted || s.process.getArrivalTime() > time) {
                continue;
            }
            if (best == null
                    || s.process.getArrivalTime() < best.process.getArrivalTime()
                    || (s.process.getArrivalTime() == best.process.getArrivalTime()
                        && s.process.getPid() < best.process.getPid())) {
                best = s;
            }
        }
        return best;
    }

    /** Earliest arrival time among processes not yet admitted (used to skip idle time). */
    private int earliestPending(List<State> states) {
        int earliest = Integer.MAX_VALUE;
        for (State s : states) {
            if (!s.admitted && s.process.getArrivalTime() < earliest) {
                earliest = s.process.getArrivalTime();
            }
        }
        return earliest;
    }

    @Override
    public CPUResult schedule(List<CPUProcess> processes, int timeQuantum) {
        CPUScheduler.validate(processes);
        if (timeQuantum <= 0) {
            throw new IllegalArgumentException("Time quantum must be greater than 0.");
        }
        for (CPUProcess p : processes) {
            if (p.getQueueLevel() < 1 || p.getQueueLevel() > 2) {
                throw new IllegalArgumentException(p.getLabel() + ": queue level must be 1 or 2.");
            }
        }

        List<State> states = new ArrayList<>();
        for (CPUProcess p : processes) {
            states.add(new State(p));
        }

        List<State> queue1 = new ArrayList<>();   // Round Robin
        List<State> queue2 = new ArrayList<>();   // FCFS
        CPUResult.GanttBuilder gantt = new CPUResult.GanttBuilder();

        int time = 0;
        int completed = 0;
        int quantumUsed = 0;
        State current = null;
        State expired = null;   // Queue 1 process whose quantum just ended

        while (completed < states.size()) {
            // 1. Admit every process that has arrived
            State arrived;
            while ((arrived = nextArrived(states, time)) != null) {
                arrived.admitted = true;
                if (arrived.process.getQueueLevel() == 1) {
                    queue1.add(arrived);
                } else {
                    queue2.add(arrived);
                }
            }

            // 2. Quantum-expired process goes behind the new arrivals
            if (expired != null) {
                queue1.add(expired);
                expired = null;
            }

            // 3. If the CPU is free, pick from Queue 1 first, then Queue 2
            if (current == null) {
                if (!queue1.isEmpty()) {
                    current = queue1.remove(0);
                } else if (!queue2.isEmpty()) {
                    current = queue2.remove(0);
                }
                quantumUsed = 0;
            }

            // 4. Nothing ready: idle until the next arrival
            if (current == null) {
                int nextTime = earliestPending(states);
                gantt.add(CPUResult.Block.IDLE, time, nextTime);
                time = nextTime;
                continue;
            }

            // 5. Run for one time unit
            if (current.firstStart == -1) {
                current.firstStart = time;
            }
            gantt.add(current.process.getLabel(), time, time + 1);
            current.remaining--;
            time++;

            boolean inQueue1 = current.process.getQueueLevel() == 1;
            if (inQueue1) {
                quantumUsed++;
            }

            if (current.remaining == 0) {
                current.completion = time;
                completed++;
                current = null;
            } else if (inQueue1 && quantumUsed == timeQuantum) {
                expired = current;
                current = null;
            }
        }

        List<CPUResult.Row> results = new ArrayList<>();
        for (State s : states) {
            results.add(new CPUResult.Row(s.process, s.completion, s.firstStart));
        }
        return new CPUResult(results, gantt.getBlocks());
    }
}