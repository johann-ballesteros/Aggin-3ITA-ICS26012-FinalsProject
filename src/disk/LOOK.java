package disk;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * LOOK disk scheduling.
 * Owner: Sam Aeron Certeza
 *
 * The head services requests in its initial direction, then reverses at the
 * last pending request. Unlike SCAN, LOOK does not travel to the physical
 * end of the disk unless a request is located there.
 *
 * This implementation follows the supplied LookAlgorithm calculation while
 * implementing the project's shared DiskScheduler interface.
 */
public class LOOK implements DiskScheduler {

    @Override
    public String getName() {
        return "LOOK";
    }

    @Override
    public DiskResult schedule(List<Integer> requests, int head, int diskSize, Direction direction) {
        validate(requests, head, diskSize, direction);

        List<Integer> left = new ArrayList<>();
        List<Integer> right = new ArrayList<>();
        List<Integer> serviceOrder = new ArrayList<>();
        List<Integer> path = new ArrayList<>();
        List<Integer> stepMovement = new ArrayList<>();

        // The initial head position is the starting point of the plotted path.
        path.add(head);

        // Split requests around the head. Requests at the current position
        // are serviced immediately and contribute zero movement.
        for (int request : requests) {
            if (request < head) {
                left.add(request);
            } else if (request > head) {
                right.add(request);
            } else {
                serviceOrder.add(request);
                path.add(request);
                stepMovement.add(0);
            }
        }

        // LOOK visits the nearest pending requests first in each direction.
        Collections.sort(left, Collections.reverseOrder());
        Collections.sort(right);

        int currentPosition = head;
        boolean moveLeftFirst = direction == Direction.LEFT;

        if (moveLeftFirst) {
            for (int track : left) {
                currentPosition = visit(track, currentPosition, serviceOrder, path, stepMovement);
            }
            for (int track : right) {
                currentPosition = visit(track, currentPosition, serviceOrder, path, stepMovement);
            }
        } else {
            for (int track : right) {
                currentPosition = visit(track, currentPosition, serviceOrder, path, stepMovement);
            }
            for (int track : left) {
                currentPosition = visit(track, currentPosition, serviceOrder, path, stepMovement);
            }
        }

        int totalHeadMovement = 0;
        for (int movement : stepMovement) {
            totalHeadMovement += movement;
        }

        double averageSeek = requests.isEmpty()
                ? 0.0
                : (double) totalHeadMovement / requests.size();

        return new DiskResult(serviceOrder, path, stepMovement,
                totalHeadMovement, averageSeek);
    }

    /** Records one request visit and returns the new head position. */
    private int visit(int track, int currentPosition,
                      List<Integer> serviceOrder, List<Integer> path,
                      List<Integer> stepMovement) {
        serviceOrder.add(track);
        path.add(track);
        stepMovement.add(Math.abs(track - currentPosition));
        return track;
    }

    private void validate(List<Integer> requests, int head, int diskSize, Direction direction) {
        if (requests == null || requests.isEmpty()) {
            throw new IllegalArgumentException(
                    "Request queue is empty. Enter at least one cylinder number.");
        }
        if (diskSize <= 0) {
            throw new IllegalArgumentException("Disk size must be a positive number.");
        }
        if (head < 0 || head >= diskSize) {
            throw new IllegalArgumentException(
                    "Initial head must be between 0 and " + (diskSize - 1) + ".");
        }
        if (direction == null) {
            throw new IllegalArgumentException("Select an initial direction (Left or Right).");
        }
        for (Integer request : requests) {
            if (request == null || request < 0 || request >= diskSize) {
                throw new IllegalArgumentException(
                        "Request " + request + " is out of range. Cylinders run from 0 to "
                                + (diskSize - 1) + ".");
            }
        }
    }
}
