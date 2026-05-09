package com.nibm.pdsa.games.knightstour.algorithm;

import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class KnightTourSolverTest {

    private final KnightTourSolver solver = new KnightTourSolver();

    @Test
    void warnsdorffShouldProduceComplete8By8Tour() {
        List<String> tour = solver.solveWarnsdorff(8, 0, 0);
        assertValidTour(tour, 8, "0,0");
    }

    @Test
    void backtrackingShouldProduceComplete8By8Tour() {
        List<String> tour = solver.solveBacktracking(8, 0, 0);
        assertValidTour(tour, 8, "0,0");
    }

    private void assertValidTour(List<String> tour, int boardSize, String start) {
        assertEquals(boardSize * boardSize, tour.size());
        assertEquals(start, tour.get(0));
        Set<String> visited = new HashSet<>(tour);
        assertEquals(tour.size(), visited.size());

        for (int i = 1; i < tour.size(); i++) {
            int[] previous = parse(tour.get(i - 1));
            int[] current = parse(tour.get(i));
            int rowDelta = Math.abs(previous[0] - current[0]);
            int colDelta = Math.abs(previous[1] - current[1]);
            assertTrue((rowDelta == 1 && colDelta == 2) || (rowDelta == 2 && colDelta == 1));
        }
    }

    private int[] parse(String position) {
        String[] parts = position.split(",");
        return new int[]{Integer.parseInt(parts[0]), Integer.parseInt(parts[1])};
    }
}
