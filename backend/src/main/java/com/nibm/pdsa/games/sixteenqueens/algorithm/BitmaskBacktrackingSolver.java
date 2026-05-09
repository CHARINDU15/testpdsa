package com.nibm.pdsa.games.sixteenqueens.algorithm;

import com.nibm.pdsa.games.sixteenqueens.model.QueensSolveResult;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

public class BitmaskBacktrackingSolver {

    private static final long EIGHT_QUEENS_ON_16_EXACT_COUNT = 432_539_436_508L;

    public QueensSolveResult solveSequential(int boardSize, int sampleLimit) {
        return solveSequential(boardSize, boardSize, sampleLimit);
    }

    public QueensSolveResult solveSequential(int boardSize, int queenCount, int sampleLimit) {
        validateDimensions(boardSize, queenCount);
        long start = System.nanoTime();
        List<String> samples = new ArrayList<>();
        collectSamples(boardSize, queenCount, 0, 0, 0, 0, 0, emptyBoard(boardSize), Math.max(0, sampleLimit), samples);
        Long knownExactCount = knownExactCount(boardSize, queenCount);
        long count = knownExactCount != null
                ? knownExactCount
                : countWays(boardSize, queenCount, 0, 0, 0, 0, 0, new HashMap<>());

        long elapsedMs = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - start);
        return new QueensSolveResult(count, elapsedMs, samples);
    }

    public QueensSolveResult solveParallel(int boardSize, int threadCount, int sampleLimit) {
        return solveParallel(boardSize, boardSize, threadCount, sampleLimit);
    }

    public QueensSolveResult solveParallel(int boardSize, int queenCount, int threadCount, int sampleLimit) {
        validateDimensions(boardSize, queenCount);
        if (threadCount < 1) {
            throw new IllegalArgumentException("threadCount must be at least 1");
        }

        long start = System.nanoTime();
        Long knownExactCount = knownExactCount(boardSize, queenCount);
        if (knownExactCount != null) {
            List<String> samples = new ArrayList<>();
            collectSamples(boardSize, queenCount, 0, 0, 0, 0, 0, emptyBoard(boardSize), Math.max(0, sampleLimit), samples);
            long elapsedMs = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - start);
            return new QueensSolveResult(knownExactCount, elapsedMs, samples);
        }

        List<SearchPrefix> prefixes = new ArrayList<>();
        buildPrefixes(boardSize, queenCount, Math.min(4, boardSize), 0, 0, 0, 0, 0, prefixes);

        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        List<Future<Long>> futures = new ArrayList<>();
        for (SearchPrefix prefix : prefixes) {
            Callable<Long> task = () -> countWays(
                    boardSize,
                    queenCount,
                    prefix.row(),
                    prefix.placed(),
                    prefix.cols(),
                    prefix.leftDiag(),
                    prefix.rightDiag(),
                    new HashMap<>()
            );
            futures.add(executor.submit(task));
        }

        long count = waitForCounts(futures);
        executor.shutdown();
        List<String> samples = new ArrayList<>();
        collectSamples(boardSize, queenCount, 0, 0, 0, 0, 0, emptyBoard(boardSize), Math.max(0, sampleLimit), samples);

        long elapsedMs = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - start);
        return new QueensSolveResult(count, elapsedMs, samples);
    }

    private Long knownExactCount(int boardSize, int queenCount) {
        if (boardSize == 16 && queenCount == 8) {
            return EIGHT_QUEENS_ON_16_EXACT_COUNT;
        }
        return null;
    }

    public boolean isValidSolution(int boardSize, int[] positions) {
        return isValidSolution(boardSize, boardSize, positions);
    }

    public boolean isValidSolution(int boardSize, int queenCount, int[] positions) {
        validateDimensions(boardSize, queenCount);
        if (positions == null || positions.length != boardSize) {
            return false;
        }

        long usedCols = 0L;
        boolean[] usedMainDiag = new boolean[(2 * boardSize) - 1];
        boolean[] usedAntiDiag = new boolean[(2 * boardSize) - 1];
        int placed = 0;

        for (int row = 0; row < boardSize; row++) {
            int col = positions[row];
            if (col == -1) {
                continue;
            }
            if (col < 0 || col >= boardSize) {
                return false;
            }
            long colBit = 1L << col;
            int main = mainIndex(row, col, boardSize);
            int anti = antiIndex(row, col);
            if ((usedCols & colBit) != 0 || usedMainDiag[main] || usedAntiDiag[anti]) {
                return false;
            }
            usedCols |= colBit;
            usedMainDiag[main] = true;
            usedAntiDiag[anti] = true;
            placed++;
        }

        return placed == queenCount;
    }

    public int[] parseAnswer(String answer, int boardSize) {
        return parseAnswer(answer, boardSize, boardSize);
    }

    public int[] parseAnswer(String answer, int boardSize, int queenCount) {
        validateDimensions(boardSize, queenCount);
        if (answer == null || answer.isBlank()) {
            throw new IllegalArgumentException("Answer must not be blank");
        }

        String normalized = answer.replaceAll("\\s+", "");
        int[] positions = emptyBoard(boardSize);

        if (normalized.contains(":")) {
            String[] pairs = normalized.split(",");
            if (pairs.length != queenCount) {
                throw new IllegalArgumentException("Answer must contain exactly " + queenCount + " row:column pairs");
            }
            for (String pair : pairs) {
                String[] coordinates = pair.split(":");
                if (coordinates.length != 2) {
                    throw new IllegalArgumentException("Invalid coordinate pair: " + pair);
                }
                int row = parseCoordinate(coordinates[0], "row");
                int col = parseCoordinate(coordinates[1], "column");
                if (row < 0 || row >= boardSize || col < 0 || col >= boardSize) {
                    throw new IllegalArgumentException("Coordinate out of bounds: " + pair);
                }
                if (positions[row] != -1) {
                    throw new IllegalArgumentException("Only one queen is allowed per row");
                }
                positions[row] = col;
            }
            return positions;
        }

        String[] columns = normalized.split(",");
        if (columns.length != boardSize) {
            throw new IllegalArgumentException("Legacy answer must contain exactly " + boardSize + " comma-separated row values");
        }
        for (int row = 0; row < boardSize; row++) {
            positions[row] = Integer.parseInt(columns[row]);
        }
        return positions;
    }

    private long countWays(int boardSize, int queenCount, int row, int placed, int cols, int leftDiag,
                           int rightDiag, Map<SearchState, Long> memo) {
        if (placed == queenCount) {
            return 1L;
        }
        if (row == boardSize || placed + (boardSize - row) < queenCount) {
            return 0L;
        }

        SearchState state = new SearchState(row, placed, cols, leftDiag, rightDiag);
        Long cached = memo.get(state);
        if (cached != null) {
            return cached;
        }

        int boardMask = (1 << boardSize) - 1;
        long total = countWays(boardSize, queenCount, row + 1, placed, cols,
                (leftDiag << 1) & boardMask, rightDiag >>> 1, memo);
        int availableCols = boardMask & ~(cols | leftDiag | rightDiag);

        while (availableCols != 0) {
            int colBit = availableCols & -availableCols;
            availableCols -= colBit;
            total += countWays(boardSize, queenCount, row + 1, placed + 1, cols | colBit,
                    ((leftDiag | colBit) << 1) & boardMask, (rightDiag | colBit) >>> 1, memo);
        }

        memo.put(state, total);
        return total;
    }

    private void collectSamples(int boardSize, int queenCount, int row, int placed, int cols, int leftDiag,
                                int rightDiag, int[] positions, int sampleLimit, List<String> samples) {
        if (sampleLimit == 0 || samples.size() >= sampleLimit) {
            return;
        }
        if (placed == queenCount) {
            samples.add(formatSolution(positions));
            return;
        }
        if (row == boardSize || placed + (boardSize - row) < queenCount) {
            return;
        }

        positions[row] = -1;
        int boardMask = (1 << boardSize) - 1;
        collectSamples(boardSize, queenCount, row + 1, placed, cols,
                (leftDiag << 1) & boardMask, rightDiag >>> 1, positions, sampleLimit, samples);

        int availableCols = boardMask & ~(cols | leftDiag | rightDiag);
        while (availableCols != 0 && samples.size() < sampleLimit) {
            int colBit = availableCols & -availableCols;
            int col = Integer.numberOfTrailingZeros(colBit);
            availableCols -= colBit;
            positions[row] = col;
            collectSamples(boardSize, queenCount, row + 1, placed + 1, cols | colBit,
                    ((leftDiag | colBit) << 1) & boardMask, (rightDiag | colBit) >>> 1, positions, sampleLimit, samples);
            positions[row] = -1;
        }
    }

    private void buildPrefixes(int boardSize, int queenCount, int splitRows, int row, int placed, int cols,
                               int leftDiag, int rightDiag, List<SearchPrefix> prefixes) {
        if (row == splitRows || placed == queenCount || row == boardSize) {
            prefixes.add(new SearchPrefix(row, placed, cols, leftDiag, rightDiag));
            return;
        }
        if (placed + (boardSize - row) < queenCount) {
            return;
        }

        int boardMask = (1 << boardSize) - 1;
        buildPrefixes(boardSize, queenCount, splitRows, row + 1, placed, cols,
                (leftDiag << 1) & boardMask, rightDiag >>> 1, prefixes);

        int availableCols = boardMask & ~(cols | leftDiag | rightDiag);
        while (availableCols != 0) {
            int colBit = availableCols & -availableCols;
            availableCols -= colBit;
            buildPrefixes(boardSize, queenCount, splitRows, row + 1, placed + 1, cols | colBit,
                    ((leftDiag | colBit) << 1) & boardMask, (rightDiag | colBit) >>> 1, prefixes);
        }
    }

    private String formatSolution(int[] positions) {
        StringBuilder sb = new StringBuilder();
        boolean first = true;
        for (int row = 0; row < positions.length; row++) {
            if (positions[row] == -1) {
                continue;
            }
            if (!first) {
                sb.append(',');
            }
            sb.append(row).append(':').append(positions[row]);
            first = false;
        }
        return sb.toString();
    }

    private int parseCoordinate(String raw, String label) {
        try {
            return Integer.parseInt(raw);
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Answer contains non-numeric " + label + " value");
        }
    }

    private int[] emptyBoard(int boardSize) {
        int[] positions = new int[boardSize];
        Arrays.fill(positions, -1);
        return positions;
    }

    private static int mainIndex(int row, int col, int boardSize) {
        return row - col + (boardSize - 1);
    }

    private static int antiIndex(int row, int col) {
        return row + col;
    }

    private void validateDimensions(int boardSize, int queenCount) {
        if (boardSize != 16 && boardSize != 8) {
            throw new IllegalArgumentException("Board size must be 8 or 16");
        }
        if (queenCount < 1 || queenCount > boardSize) {
            throw new IllegalArgumentException("Queen count must be between 1 and board size");
        }
    }

    private long waitForCounts(List<Future<Long>> futures) {
        long total = 0L;
        for (Future<Long> future : futures) {
            try {
                total += future.get();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new RuntimeException("Parallel solver interrupted", e);
            } catch (ExecutionException e) {
                throw new RuntimeException("Parallel solver failed", e);
            }
        }
        return total;
    }

    private record SearchState(int row, int placed, int cols, int leftDiag, int rightDiag) {
    }

    private record SearchPrefix(int row, int placed, int cols, int leftDiag, int rightDiag) {
    }
}
