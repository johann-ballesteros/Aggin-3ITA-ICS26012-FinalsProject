package cpu;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
	Shared interface for every CPU scheduling module (same role as DiskScheduler).
	The GUI talks only to this interface.
 */
public interface CPUScheduler {

    // Description of one process submitted to a scheduler.
    final class CPUProcess {
        private final int pid;
        private final int arrivalTime;
        private final int burstTime;
        private final int priority;   // Priority algorithms only
        private final int queueLevel; // Multilevel Queue only (1 = highest)

        public CPUProcess(int pid, int arrivalTime, int burstTime, int priority, int queueLevel) {
            this.pid = pid;
            this.arrivalTime = arrivalTime;
            this.burstTime = burstTime;
            this.priority = priority;
            this.queueLevel = queueLevel;
        }

        /** For algorithms that need neither priority nor queue level. */
        public CPUProcess(int pid, int arrivalTime, int burstTime) {
            this(pid, arrivalTime, burstTime, 0, 1);
        }

        public int getPid() { return pid; }
        public int getArrivalTime() { return arrivalTime; }
        public int getBurstTime() { return burstTime; }
        public int getPriority() { return priority; }
        public int getQueueLevel() { return queueLevel; }

        // Display label such as "P3".
        public String getLabel() { return "P" + pid; }
    }

    // Name shown in menus and window titles, e.g. "Shortest Job First (SJF)".
    String getName();

    // "Non-Preemptive" or "Preemptive".
    String getType();

    // True if the module uses the SJF algorithm.
    default boolean usesSJF() { return false; }
	
    // True if the module needs a priority value for each process.
    default boolean usesPriority() { return false; }

    // True if the module needs a queue level (1-2) for each process.  
    default boolean usesQueueLevel() { return false; }

    // True if the module needs a time quantum.  
    default boolean usesTimeQuantum() { return false; }

    // Runs the simulation.  
    CPUResult schedule(List<CPUProcess> processes, int timeQuantum);

    // Input checks shared by all modules, so every algorithm rejects bad input the same way.  
    static void validate(List<CPUProcess> processes) {
        if (processes == null || processes.isEmpty()) {
            throw new IllegalArgumentException("Please enter at least one process.");
        }
        Set<Integer> seen = new HashSet<>();
        for (CPUProcess p : processes) {
            if (p == null) {
                throw new IllegalArgumentException("Process information cannot be empty.");
            }
            if (!seen.add(p.getPid())) {
                throw new IllegalArgumentException("Duplicate Process ID: P" + p.getPid());
            }
            if (p.getArrivalTime() < 0) {
                throw new IllegalArgumentException(p.getLabel() + ": arrival time cannot be negative.");
            }
            if (p.getBurstTime() <= 0) {
                throw new IllegalArgumentException(p.getLabel() + ": burst time must be greater than 0.");
            }
        }
    }
}
