package cpu;

import cpu.CPUScheduler.CPUProcess;

import java.util.ArrayList;
import java.util.List;

/*
 * Algorithm: Shortest Job First (SJF)
 * Type: Non-Preemptive CPU Scheduling
 * Owner: Eyric Jan Bandong
 *
 * Among the processes that have already arrived, the one with the shortest burst
 * time runs to completion. Ties: earlier arrival first, then lower PID.
 * If nothing is ready the CPU idles until the next arrival (shown in the Gantt chart).
 */
public class SJF implements CPUScheduler {

    @Override
    public String getName() { return "Shortest Job First (SJF)"; }

    @Override
    public String getType() { return "Non-Preemptive"; }

    @Override
    public boolean usesSJF() { return true; }
	
    @Override
    public CPUResult schedule(List<CPUProcess> processes, int timeQuantum) {
        CPUScheduler.validate(processes);

        int n = processes.size();
        boolean[] done = new boolean[n];
        List<CPUResult.Row> results = new ArrayList<>();
        CPUResult.GanttBuilder gantt = new CPUResult.GanttBuilder();

        int time = 0;
        int completed = 0;

        while (completed < n) {
            int shortest = pickShortest(processes, done, time);

            if (shortest == -1) {
                // CPU idle: jump to the earliest arrival among unfinished processes
                int next = Integer.MAX_VALUE;
                for (int i = 0; i < n; i++) {
                    if (!done[i]) {
                        next = Math.min(next, processes.get(i).getArrivalTime());
                    }
                }
                gantt.add(CPUResult.Block.IDLE, time, next);
                time = next;
                continue;
            }

            CPUProcess p = processes.get(shortest);
            int start = time;
            time += p.getBurstTime();

            gantt.add(p.getLabel(), start, time);
            results.add(new CPUResult.Row(p, time, start));
            done[shortest] = true;
            completed++;
        }

        return new CPUResult(results, gantt.getBlocks());
    }

    /** Returns the index of the ready process with the shortest burst, or -1 if none is ready. */
    private int pickShortest(List<CPUProcess> processes, boolean[] done, int time) {
        int best = -1;
        for (int i = 0; i < processes.size(); i++) {
            CPUProcess c = processes.get(i);
            if (done[i] || c.getArrivalTime() > time) {
                continue;
            }
            if (best == -1 || isBetter(c, processes.get(best))) {
                best = i;
            }
        }
        return best;
    }

    private boolean isBetter(CPUProcess a, CPUProcess b) {
        if (a.getBurstTime() != b.getBurstTime()) {
            return a.getBurstTime() < b.getBurstTime();
        }
        if (a.getArrivalTime() != b.getArrivalTime()) {
            return a.getArrivalTime() < b.getArrivalTime();
        }
        return a.getPid() < b.getPid();
    }
}
