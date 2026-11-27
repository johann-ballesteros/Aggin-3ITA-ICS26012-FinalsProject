package cpu;

import cpu.CPUScheduler.CPUProcess;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
	Result of a CPU scheduling run: Gantt chart,
	per-process rows and the summary of results.
 
	Formulas used:
	Turnaround = Completion - Arrival      
	Waiting = Turnaround - Burst
	Response = First CPU time - Arrival
	Utilization = busy time / total time x 100      Throughput = processes / total time
 */
public final class CPUResult {

    // One contiguous interval on the Gantt chart: a process or CPU idle time.
    public static final class Block {
        public static final String IDLE = "IDLE";

        private final String label;
        private final int startTime;
        private final int endTime;

        public Block(String label, int startTime, int endTime) {
            this.label = label;
            this.startTime = startTime;
            this.endTime = endTime;
        }

        public String getLabel() { return label; }
        public int getStartTime() { return startTime; }
        public int getEndTime() { return endTime; }
        public int getLength() { return endTime - startTime; }
        public boolean isIdle() { return IDLE.equals(label); }
    }

    // Per-process output row: completion, turnaround, waiting and response time.
    public static final class Row {
        private final CPUProcess process;
        private final int completionTime;
        private final int turnaroundTime;
        private final int waitingTime;
        private final int responseTime;

        // @param firstCpuTime the time the process first received the CPU
        public Row(CPUProcess process, int completionTime, int firstCpuTime) {
            this.process = process;
            this.completionTime = completionTime;
            this.turnaroundTime = completionTime - process.getArrivalTime();
            this.waitingTime = turnaroundTime - process.getBurstTime();
            this.responseTime = firstCpuTime - process.getArrivalTime();
        }

        public CPUProcess getProcess() { return process; }
        public int getCompletionTime() { return completionTime; }
        public int getTurnaroundTime() { return turnaroundTime; }
        public int getWaitingTime() { return waitingTime; }
        public int getResponseTime() { return responseTime; }
    }

    // Builds a Gantt chart, merging adjacent slices of the same process (or idle).
    public static final class GanttBuilder {
        private final List<Block> blocks = new ArrayList<>();

        public void add(String label, int start, int end) {
            if (end <= start) {
                return;
            }
            if (!blocks.isEmpty()) {
                Block last = blocks.get(blocks.size() - 1);
                if (last.getLabel().equals(label) && last.getEndTime() == start) {
                    blocks.set(blocks.size() - 1, new Block(label, last.getStartTime(), end));
                    return;
                }
            }
            blocks.add(new Block(label, start, end));
        }

        public List<Block> getBlocks() {
            return blocks;
        }
    }

    private final List<Row> rows;
    private final List<Block> gantt;
    private final int totalTime;
    private final int busyTime;

    public CPUResult(List<Row> rows, List<Block> gantt) {
        List<Row> sorted = new ArrayList<>(rows);
        sorted.sort(Comparator.comparingInt(r -> r.getProcess().getPid()));
        this.rows = Collections.unmodifiableList(sorted);
        this.gantt = Collections.unmodifiableList(new ArrayList<>(gantt));

        int end = 0;
        int busy = 0;
        for (Block b : gantt) {
            end = Math.max(end, b.getEndTime());
            if (!b.isIdle()) {
                busy += b.getLength();
            }
        }
        this.totalTime = end;
        this.busyTime = busy;
    }

    public List<Row> getRows() { return rows; }
    public List<Block> getGantt() { return gantt; }
    public int getTotalTime() { return totalTime; }
    public int getBusyTime() { return busyTime; }

    public double getAverageCompletionTime() { return average(0); }
    public double getAverageTurnaroundTime() { return average(1); }
    public double getAverageWaitingTime() { return average(2); }
    public double getAverageResponseTime() { return average(3); }

    public double getCpuUtilization() {
        return totalTime == 0 ? 0 : busyTime * 100.0 / totalTime;
    }

    public double getThroughput() {
        return totalTime == 0 ? 0 : (double) rows.size() / totalTime;
    }

    private double average(int which) {
        if (rows.isEmpty()) {
            return 0;
        }
        double sum = 0;
        for (Row r : rows) {
            switch (which) {
                case 0: sum += r.getCompletionTime(); break;
                case 1: sum += r.getTurnaroundTime(); break;
                case 2: sum += r.getWaitingTime(); break;
                default: sum += r.getResponseTime(); break;
            }
        }
        return sum / rows.size();
    }
}
