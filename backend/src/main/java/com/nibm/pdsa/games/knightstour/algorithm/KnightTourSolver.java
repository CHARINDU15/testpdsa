package com.nibm.pdsa.games.knightstour.algorithm;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class KnightTourSolver {

    private static final int[][] MOVES = {
            {2, 1}, {1, 2}, {-1, 2}, {-2, 1},
            {-2, -1}, {-1, -2}, {1, -2}, {2, -1}
    };

    public List<String> solveWarnsdorff(int boardSize, int startRow, int startCol) {
        validate(boardSize, startRow, startCol);
        boolean[][] visited = new boolean[boardSize][boardSize];
        List<String> path = new ArrayList<>(boardSize * boardSize);
        int row = startRow;
        int col = startCol;

        for (int step = 0; step < boardSize * boardSize; step++) {
            visited[row][col] = true;
            path.add(toPosition(row, col));
            if (step == boardSize * boardSize - 1) {
                return path;
            }
            List<int[]> candidates = orderedCandidates(boardSize, row, col, visited);
            if (candidates.isEmpty()) {
                return List.of();
            }
            int[] next = candidates.get(0);
            row = next[0];
            col = next[1];
        }

        return path;
    }

    public List<String> solveBacktracking(int boardSize, int startRow, int startCol) {
        validate(boardSize, startRow, startCol);
        boolean[][] visited = new boolean[boardSize][boardSize];
        List<String> path = new ArrayList<>(boardSize * boardSize);
        if (backtrack(boardSize, startRow, startCol, visited, path)) {
            return path;
        }
        return List.of();
    }

    private boolean backtrack(int boardSize, int row, int col, boolean[][] visited, List<String> path) {
        visited[row][col] = true;
        path.add(toPosition(row, col));

        if (path.size() == boardSize * boardSize) {
            return true;
        }

        for (int[] candidate : orderedCandidates(boardSize, row, col, visited)) {
            if (backtrack(boardSize, candidate[0], candidate[1], visited, path)) {
                return true;
            }
        }

        visited[row][col] = false;
        path.remove(path.size() - 1);
        return false;
    }

    private List<int[]> orderedCandidates(int boardSize, int row, int col, boolean[][] visited) {
        List<int[]> candidates = new ArrayList<>();
        for (int[] move : MOVES) {
            int nextRow = row + move[0];
            int nextCol = col + move[1];
            if (isInside(boardSize, nextRow, nextCol) && !visited[nextRow][nextCol]) {
                candidates.add(new int[]{nextRow, nextCol});
            }
        }
        candidates.sort(Comparator
                .comparingInt((int[] cell) -> onwardDegree(boardSize, cell[0], cell[1], visited))
                .thenComparingInt(cell -> cell[0])
                .thenComparingInt(cell -> cell[1]));
        return candidates;
    }

    private int onwardDegree(int boardSize, int row, int col, boolean[][] visited) {
        int degree = 0;
        visited[row][col] = true;
        for (int[] move : MOVES) {
            int nextRow = row + move[0];
            int nextCol = col + move[1];
            if (isInside(boardSize, nextRow, nextCol) && !visited[nextRow][nextCol]) {
                degree++;
            }
        }
        visited[row][col] = false;
        return degree;
    }

    private boolean isInside(int boardSize, int row, int col) {
        return row >= 0 && row < boardSize && col >= 0 && col < boardSize;
    }

    private void validate(int boardSize, int startRow, int startCol) {
        if (boardSize != 8 && boardSize != 16) {
            throw new IllegalArgumentException("Board size must be exactly 8 or 16");
        }
        if (!isInside(boardSize, startRow, startCol)) {
            throw new IllegalArgumentException("Start position out of bounds");
        }
    }

    private String toPosition(int row, int col) {
        return row + "," + col;
    }
}
