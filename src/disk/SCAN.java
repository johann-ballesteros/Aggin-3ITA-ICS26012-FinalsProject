package disk;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * SCAN (elevator) disk scheduling.
 * Owner: Johann Sebastian Ballesteros
 *
 * The head moves in its initial direction serving requests, travels all the way
 * to the physical end of the disk (cylinder 0 or diskSize-1), then reverses and
 * serves the remaining requests.
 *
 * Conventions (project section 4.3):
 *  - cylinders run 0 .. diskSize-1
 *  - SCAN always goes to the physical end before reversing
 *  - duplicate requests are served consecutively (zero movement)
 *  - a request at the initial head position is served first (zero movement)
 *  - head movement = sum of |differences| between successive head positions
 */
public class SCAN implements DiskScheduler {

    @Override
    public String getName() {
        return "SCAN";
    }

    @Override
    public DiskResult schedule(List<Integer> requests, int head, int diskSize, Direction direction) {
        validate(requests, head, diskSize, direction);

        List<Integer> left = new ArrayList<>();   // requests below the head
        List<Integer> right = new ArrayList<>();  // requests above the head
        List<Integer> serviceOrder = new ArrayList<>();
        List<Integer> path = new ArrayList<>();
        List<Integer> stepMovement = new ArrayList<>();

        path.add(head);

        // Split requests around the head. Requests exactly at the head cost
        // nothing, so they are served immediately.
        for (int r : requests) {
            if (r < head) {
                left.add(r);
            } else if (r > head) {
                right.add(r);
            } else {
                serviceOrder.add(r);
                path.add(r);
                stepMovement.add(0);
            }
        }

        Collections.sort(left);
        Collections.sort(right);

        int current = head;
        int totalMovement = 0;

        // Nothing pending on either side: no movement at all.
        boolean firstPassLeft = (direction == Direction.LEFT);
        boolean anyPending = !left.isEmpty() || !right.isEmpty();

        if (anyPending) {
            // Pass 1 (initial direction), then pass 2 (after reversing).
            for (int pass = 0; pass < 2; pass++) {
                boolean goingLeft = (pass == 0) == firstPassLeft;
                List<Integer> side = goingLeft ? left : right;
                List<Integer> other = goingLeft ? right : left;

                // Serve requests in travel order: descending going left, ascending going right.
                if (goingLeft) {
                    for (int i = side.size() - 1; i >= 0; i--) {
                        current = visit(side.get(i), current, serviceOrder, path, stepMovement);
                    }
                } else {
                    for (int i = 0; i < side.size(); i++) {
                        current = visit(side.get(i), current, serviceOrder, path, stepMovement);
                    }
                }

                // After the first pass SCAN travels to the physical end before
                // reversing. If nothing is waiting on the other side, the run is over.
                int end = goingLeft ? 0 : diskSize - 1;
                boolean needEnd = (pass == 0) && !other.isEmpty();
                if (needEnd && current != end) {
                    stepMovement.add(Math.abs(end - current));
                    path.add(end);
                    current = end;
                }
            }
        }

        for (int step : stepMovement) {
            totalMovement += step;
        }

        double averageSeek = requests.isEmpty() ? 0.0 : (double) totalMovement / requests.size();

        return new DiskResult(serviceOrder, path, stepMovement, totalMovement, averageSeek);
    }

    /** Moves the head to a request, recording the step. Returns the new head position. */
    private int visit(int track, int current, List<Integer> serviceOrder,
                      List<Integer> path, List<Integer> stepMovement) {
        serviceOrder.add(track);
        path.add(track);
        stepMovement.add(Math.abs(track - current));
        return track;
    }

    private void validate(List<Integer> requests, int head, int diskSize, Direction direction) {
        if (requests == null || requests.isEmpty()) {
            throw new IllegalArgumentException("Request queue is empty. Enter at least one cylinder number.");
        }
        if (diskSize <= 0) {
            throw new IllegalArgumentException("Disk size must be a positive number.");
        }
        if (head < 0 || head >= diskSize) {
            throw new IllegalArgumentException("Initial head must be between 0 and " + (diskSize - 1) + ".");
        }
        if (direction == null) {
            throw new IllegalArgumentException("Select an initial direction (Left or Right).");
        }
        for (Integer r : requests) {
            if (r == null || r < 0 || r >= diskSize) {
                throw new IllegalArgumentException(
                        "Request " + r + " is out of range. Cylinders run from 0 to " + (diskSize - 1) + ".");
            }
        }
    }
}