package cpu;

import cpu.CPUScheduler.CPUProcess;

import java.util.ArrayList;
import java.util.List;

/*
 * Algorithm: Priority Scheduling
 * Type: Preemptive CPU Scheduling
 * Owner: Matthew James C. Velasco
 *
 * A lower priority number means a higher priority (no aging). The CPU is re-assigned
 * whenever a process arrives; the running process is preempted only if the newcomer's
 * priority is strictly higher. Ties: earlier arrival first, then lower PID.
 */
public class PriorityPreemptive implements CPUScheduler {

    @Override
    public String getName() { return "Priority (Preemptive)"; }

    @Override
    public String getType() { return "Preemptive"; }

    @Override
    public boolean usesPriority() { return true; }

    @Override
    public CPUResult schedule(List<CPUProcess> processes, int timeQuantum) {
        CPUScheduler.validate(processes);

        int n = processes.size();
        int[] remaining = new int[n];
        int[] firstCpu = new int[n];
        int[] completion = new int[n];
        for (int i = 0; i < n; i++) {
            remaining[i] = processes.get(i).getBurstTime();
            firstCpu[i] = -1;
        }

        CPUResult.GanttBuilder gantt = new CPUResult.GanttBuilder();
        int time = 0;
        int completed = 0;

        while (completed < n) {
            int selected = pickHighestPriority(processes, remaining, time);

            if (selected == -1) {
                // CPU idle until the next arrival
                int next = nextArrivalAfter(processes, remaining, time);
                gantt.add(CPUResult.Block.IDLE, time, next);
                time = next;
                continue;
            }

            CPUProcess p = processes.get(selected);
            if (firstCpu[selected] == -1) {
                firstCpu[selected] = time;
            }

            // Run until this process finishes or the next arrival (a possible preemption point).
            int finishAt = time + remaining[selected];
            int nextArrival = nextArrivalAfter(processes, remaining, time);
            int runUntil = Math.min(finishAt, nextArrival);

            gantt.add(p.getLabel(), time, runUntil);
            remaining[selected] -= runUntil - time;
            time = runUntil;

            if (remaining[selected] == 0) {
                completion[selected] = time;
                completed++;
            }
        }

        List<CPUResult.Row> results = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            results.add(new CPUResult.Row(processes.get(i), completion[i], firstCpu[i]));
        }
        return new CPUResult(results, gantt.getBlocks());
    }

    /** Ready process with the best priority (ties: earlier arrival, then lower PID); -1 if none. */
    private int pickHighestPriority(List<CPUProcess> processes, int[] remaining, int time) {
        int best = -1;
        for (int i = 0; i < processes.size(); i++) {
            CPUProcess c = processes.get(i);
            if (remaining[i] <= 0 || c.getArrivalTime() > time) {
                continue;
            }
            if (best == -1 || isBetter(c, processes.get(best))) {
                best = i;
            }
        }
        return best;
    }

    private boolean isBetter(CPUProcess a, CPUProcess b) {
        if (a.getPriority() != b.getPriority()) {
            return a.getPriority() < b.getPriority();
        }
        if (a.getArrivalTime() != b.getArrivalTime()) {
            return a.getArrivalTime() < b.getArrivalTime();
        }
        return a.getPid() < b.getPid();
    }

    /** Earliest arrival strictly after 'time' among unfinished processes; MAX_VALUE if none. */
    private int nextArrivalAfter(List<CPUProcess> processes, int[] remaining, int time) {
        int next = Integer.MAX_VALUE;
        for (int i = 0; i < processes.size(); i++) {
            int at = processes.get(i).getArrivalTime();
            if (remaining[i] > 0 && at > time) {
                next = Math.min(next, at);
            }
        }
        return next;
    }
}
