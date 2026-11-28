package disk;

import java.util.List;

/** Immutable result of a disk scheduling run. The GUI only reads from this. */
public class DiskResult {
    private final List<Integer> serviceOrder; // real requests, in the order served
    private final List<Integer> path;         // every head position, incl. start and disk ends
    private final List<Integer> stepMovement; // stepMovement[i] = |path[i+1] - path[i]|
    private final int totalMovement;
    private final double averageSeek;         // total movement / number of requests

    public DiskResult(List<Integer> serviceOrder, List<Integer> path,
                      List<Integer> stepMovement, int totalMovement, double averageSeek) {
        this.serviceOrder = serviceOrder;
        this.path = path;
        this.stepMovement = stepMovement;
        this.totalMovement = totalMovement;
        this.averageSeek = averageSeek;
    }

    public List<Integer> getServiceOrder() { return serviceOrder; }
    public List<Integer> getPath() { return path; }
    public List<Integer> getStepMovement() { return stepMovement; }
    public int getTotalMovement() { return totalMovement; }
    public double getAverageSeek() { return averageSeek; }
}
