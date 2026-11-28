package disk;

import java.util.List;

/**
 * Shared interface for all disk scheduling algorithms.
 * Agree on this with the Leader so every module plugs into the GUI unchanged.
 */
public interface DiskScheduler {

    /** Initial head direction (used by SCAN, C-SCAN, LOOK, C-LOOK). */
    enum Direction { LEFT, RIGHT }

    /**
     * @param requests  cylinder numbers requested (duplicates allowed)
     * @param head      initial head position
     * @param diskSize  number of cylinders (cylinders run 0 .. diskSize-1)
     * @param direction initial head direction
     * @throws IllegalArgumentException on invalid input
     */
    DiskResult schedule(List<Integer> requests, int head, int diskSize, Direction direction);

    /** Algorithm name for the menu and output screens. */
    String getName();
}
