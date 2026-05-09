# PDSA Game System: Backend Architecture and Viva Notes

## Architecture

The backend is a Spring Boot application organized by game module. Each module follows the same flow:

UI -> REST controller -> service validation/orchestration -> algorithm class -> repository/JDBC persistence -> response DTO.

Shared database tables are initialized from `backend/src/main/resources/db/migration`:

- `players`: unique player identity.
- `game_types`: one row per game code.
- `game_rounds`: generated inputs and expected outputs for each round.
- `algorithm_runs`: algorithm name, variant, result JSON, and execution time.
- `player_answers`: submitted player answers and correctness.
- `recognized_solutions`: active duplicate-recognition state for queen solutions.
- `algorithm_solution_answers`: persisted solver-known queen answers.
- `game_results`: compatibility table for the Minimum Cost legacy UI leaderboard.

Errors are returned through `GlobalExceptionHandler` with a stable JSON shape containing `message` and `status`.

## Game 01: Minimum Cost

Problem: generate an `N x N` cost matrix where `N` is 50 to 100 and each cost is 20 to 200. Assign every employee to exactly one task and every task to exactly one employee with minimum total cost.

Data structures: `int[][]` matrix, task-used boolean array for Greedy, and dual/assignment arrays for Hungarian labels.

Algorithms:

- Hungarian Algorithm: exact assignment optimization, `O(N^3)`.
- Greedy Algorithm: assigns each employee the cheapest currently available task, `O(N^2)`.

Why suitable: Hungarian gives the optimal answer, while Greedy gives a fast heuristic comparison for viva discussion.

Persistence: `game_rounds.round_input_json` stores matrix and task count; `expected_output_json` stores optimal and greedy cost; `algorithm_runs` stores Hungarian and Greedy timings/results; `game_results` stores legacy player scores.

## Game 02: Snake and Ladder

Problem: generate an `N x N` board where `N` is 6 to 12, with `N-2` ladders and `N-2` snakes. Player chooses the minimum dice throws to finish.

Data structures: board object with snake/ladder destination map, queue for BFS, distance array for relaxation.

Algorithms:

- BFS shortest path over dice transitions, `O(V + E)` where `V = N^2` and each cell has at most six dice edges.
- DP-style iterative relaxation, worst case `O(VE)`, used as an independent correctness comparison.

Persistence: generated board, expected throw count, both algorithm timings, and player answers are saved in the shared round/algorithm/player tables.

Viva points: model each dice throw as one graph edge; BFS is optimal because all throws have equal cost.

## Game 03: Traffic Simulation

Problem: directed traffic graph from `A` to `T`; every road capacity is randomized from 5 to 15; player enters max flow.

Data structures: directed adjacency graph, residual capacities, parent map for BFS, flow map for display.

Algorithms:

- Ford-Fulkerson with DFS augmenting paths, complexity depends on capacities: `O(E * max_flow)` for integer capacities.
- Dinic's Algorithm with BFS level graph and DFS blocking flow, `O(V^2E)` in general.

Persistence: generated capacities, source/sink, algorithm max-flow results, execution times, and player answers are saved.

Viva points: max flow represents maximum cars/traffic units that can pass from source to destination without exceeding road capacity.

## Game 04: Knight's Tour

Problem: for an 8x8 or 16x16 board, choose a random starting square and find a move sequence visiting every square once.

Data structures: boolean visited board, ordered move list, path list of `row,col` strings.

Algorithms:

- Backtracking with Warnsdorff ordering, exponential in the general case but strongly pruned by choosing low-degree next moves first.
- Warnsdorff heuristic greedy tour construction, about `O(N^2 * 8 log 8)` for an `N x N` board.

Persistence: round input stores board size/start; `algorithm_runs` stores both full tours and execution time; player move submissions are validated and saved.

Viva points: pure brute force is too slow on 16x16, so the implementation uses heuristic-first ordering to keep demo runtime stable.

## Game 05: Sixteen Queens Puzzle

Requirement interpretation: place eight queens on a 16x16 chessboard. A solution is valid when exactly eight queens exist and no two share a row, column, or diagonal.

Data structures: 16-length row array with `-1` for empty rows, column bitmask, main/anti-diagonal boolean arrays, canonical `row:col` solution strings.

Algorithms:

- Sequential backtracking: recursively choose skip/place per row until eight queens are placed.
- Threaded backtracking: partitions by first queen position and searches branches in a fixed thread pool.

Complexity: combinatorial/exponential in queen count, heavily pruned by column and diagonal masks. The effective search is much smaller than enumerating all board combinations.

Persistence: solver count/timing comparison is saved in `algorithm_runs`; sample solutions are saved in `algorithm_solution_answers`; player-recognized unique solutions are tracked in `recognized_solutions`. Duplicate correct answers return an already-recognized response. When all target recognized solutions are active, recognition state resets for the next cycle.

Viva points: bitmask/diagonal checks make each placement validation `O(1)`.

## API Surface

- Minimum Cost: `GET /api/games/minimum-cost/game`, `POST /api/games/minimum-cost/score`, leaderboard/history endpoints.
- Snake and Ladder: `POST /api/games/snake-ladder/solve`, `POST /api/games/snake-ladder/submit`, leaderboard endpoint.
- Traffic: `POST /api/games/traffic-simulation/new-round`, `POST /api/games/traffic-simulation/submit?roundId=...`, leaderboard endpoint.
- Knight's Tour: `POST /api/game/start`, `POST /api/game/validate`, leaderboard endpoint.
- Sixteen Queens: `POST /api/games/sixteen-queens/solve`, `POST /api/games/sixteen-queens/submit`, samples/history/leaderboard/report/reset endpoints.

## Run Commands

Backend:

```bash
cd backend
mvn spring-boot:run
```

Frontend:

```bash
cd frontend
npm install
npm run dev
```

Tests:

```bash
cd backend
mvn test

cd frontend
npm test
```

Production frontend build:

```bash
cd frontend
npm run build
```
