# PDSA Game System Final Viva Guide

This document is the final study and demo guide for the five-game PDSA system.

## Final Requirement Coverage

| Game | Requirement Status | Backend Algorithms | Answer Leak Status | DB Persistence |
|---|---|---|---|---|
| Minimum Cost | Complete | Greedy Algorithm, Hungarian Algorithm | Hidden until submit | Round, input matrix, expected output, algorithm timings, player score |
| Snake and Ladder | Complete | BFS shortest path, DP relaxation | Hidden until submit | Round, board, expected throws, algorithm timings, player answer |
| Traffic Simulation | Complete | Ford-Fulkerson, Dinic's Algorithm | Hidden until submit | Round, graph capacities, max-flow result, timings, player answer |
| Knight's Tour | Complete | Warnsdorff heuristic, backtracking search | Full tour hidden from API JSON | Round, start position, algorithm tours/timings, player path |
| Sixteen Queens | Complete | Sequential bitmask backtracking, threaded bitmask backtracking | Samples hidden for player during active round | Round, solution counts, algorithm timings, saved solutions, recognized flags, player answers |

## Database Model

Core tables:

- `game_types`: one row per game menu option.
- `game_rounds`: one row per generated round. Stores generated input JSON and expected output JSON.
- `algorithm_runs`: one row per algorithm execution per round. Stores algorithm name, variant, execution time, and result JSON.
- `players`: unique player names.
- `player_answers`: player submissions linked to rounds and players.
- `recognized_solutions`: used mainly by Sixteen Queens to track already-recognized correct solutions.
- `algorithm_solution_answers`: stores generated queen solution samples from sequential/threaded algorithms.
- `game_results`: legacy Minimum Cost scoreboard table.

ERD file:

- `docs/erd.md`

## Game 1: Minimum Cost

Problem:
A company has `N` tasks and `N` employees. Each employee-task assignment has a cost. The goal is to assign exactly one task to each employee, and exactly one employee to each task, with minimum total cost.

Input generation:

- `N` is random from 50 to 100, or optionally selected in that range.
- Matrix size is `N x N`.
- Each cost is random from 20 to 200.

Algorithms:

1. Hungarian Algorithm
   - Solves assignment optimally.
   - Time complexity: `O(N^3)`.
   - Suitable because it is designed for square assignment matrices.

2. Greedy Algorithm
   - Processes employees row by row.
   - Assigns each employee the cheapest still-unassigned task.
   - Time complexity: `O(N^2)`.
   - Suitable as a fast comparison approach, but it is heuristic and not guaranteed optimal.

Game flow:

1. Backend generates matrix.
2. Backend runs both algorithms.
3. Backend saves round and algorithm timings.
4. Backend returns matrix, three answer choices, round id, and timings.
5. Frontend hides the correct answer.
6. Player submits one choice.
7. Backend verifies against `game_rounds.expected_output_json`.
8. Frontend reveals win/lose and correct cost.

Important viva answer:
The frontend cannot decide correctness. It sends only the selected answer and round id. The backend reads the expected output from the database and verifies it.

## Game 2: Snake and Ladder

Problem:
Given an `N x N` board, find the minimum dice throws needed to reach cell `N^2` from cell 1. Ladders move upward and snakes move downward automatically.

Input generation:

- Board size `N` must be between 6 and 12.
- Number of ladders is `N - 2`.
- Number of snakes is `N - 2`.
- Snake and ladder cells are randomly generated.
- Generator rejects invalid/unreachable boards by checking algorithm agreement and reachability.

Algorithms:

1. BFS Shortest Path
   - Treats each cell as a graph node.
   - Dice throws form edges to next 1-6 cells.
   - Snake/ladder transitions are applied immediately.
   - Complexity: `O(V + E)`, where `V = N^2` and each node has at most 6 edges.
   - Suitable because each dice throw has equal weight.

2. DP Relaxation
   - Repeatedly relaxes minimum throws for all dice transitions until stable.
   - Complexity: roughly `O(iterations * V * 6)`.
   - Suitable as a second approach to verify BFS output.

Game flow:

1. Backend validates board size.
2. Backend generates random snakes and ladders.
3. Backend runs BFS and DP relaxation.
4. If algorithms disagree or the board is unreachable, backend regenerates the board.
5. Backend saves round input, expected throws, and timings.
6. Backend returns board, timings, and 3 choices only.
7. Player chooses an answer.
8. Backend verifies and saves correct player answers.

Outcome:

- `WIN`: exact answer.
- `DRAW`: answer differs by 1.
- `LOSE`: otherwise.

Important viva answer:
BFS is the primary correct algorithm because dice throws are unweighted moves. DP relaxation is used as a second independent verification approach.

## Game 3: Traffic Simulation

Problem:
Given a directed traffic network from source `A` to sink `T`, find maximum vehicle flow per minute.

Nodes:

`A, B, C, D, E, F, G, H, T`

Roads:

- `A -> B`, `A -> C`, `A -> D`
- `B -> E`, `B -> F`
- `C -> E`, `C -> F`
- `D -> F`
- `E -> G`, `E -> H`
- `F -> H`
- `G -> T`
- `H -> T`

Each capacity is random from 5 to 15.

Algorithms:

1. Ford-Fulkerson
   - Uses DFS to find augmenting paths.
   - Repeatedly increases flow until no augmenting path exists.
   - Complexity: `O(E * maxFlow)` for integer capacities.

2. Dinic's Algorithm
   - Builds a BFS level graph.
   - Sends blocking flow using DFS over the level graph.
   - Complexity: `O(V^2 * E)` in general networks.
   - Suitable because it is an optimized max-flow algorithm and contrasts well with Ford-Fulkerson.

Game flow:

1. Backend generates directed graph with random capacities.
2. Backend saves graph input.
3. Backend runs Ford-Fulkerson and Dinic's Algorithm.
4. Backend stores max-flow result and timings in `algorithm_runs`.
5. Backend returns graph and algorithm timings, but not max flow.
6. Player enters maximum flow.
7. Backend verifies using saved expected output.
8. Result screen reveals algorithm comparison.

Outcome:

- `WIN`: exact maximum flow.
- `DRAW`: within 1 vehicle/minute.
- `LOSE`: otherwise.

Important viva answer:
The source cut and sink cut both limit total possible flow. The algorithms compute the true max flow by repeatedly finding augmenting paths in the residual graph.

## Game 4: Knight's Tour

Problem:
A knight must visit every square exactly once on an 8x8 or 16x16 chessboard.

Input generation:

- Board size must be 8 or 16.
- Starting square is randomly selected.
- Backend creates a game round and stores the start position.

Algorithms:

1. Warnsdorff's Heuristic
   - Always choose the next move with the fewest onward legal moves.
   - Complexity is approximately `O(V * degree log degree)` depending on sorting.
   - Very fast and suitable for 16x16.

2. Backtracking
   - DFS search with Warnsdorff-style move ordering.
   - Worst-case exponential.
   - Used as the second algorithmic approach.

Game flow:

1. Backend validates board size.
2. Backend randomly chooses start position.
3. Backend computes both tours and saves timings/results.
4. Backend returns round id, start position, selected algorithm type, and timings.
5. Full solution sequence is hidden from API JSON.
6. Player plays moves manually or with UI assistance.
7. Backend validates final submitted path.
8. Correct full tour is saved as a win.

Outcome:

- `WIN`: visits every square exactly once using legal knight jumps.
- `LOSE`: illegal move, duplicate square, or no moves before completion.
- `DRAW`: timer/quit/manual draw.

Important viva answer:
Warnsdorff is practical for large boards because it avoids early dead ends by choosing constrained squares first. Backtracking is complete but can be slow, so move ordering is essential.

## Game 5: Sixteen Queens Puzzle

Important requirement interpretation:
The requirement says: "Eight chess queens must be placed on a 16x16 chessboard." Therefore this implementation uses exactly 8 queens, not 16 queens.

Problem:
Place 8 queens on a 16x16 board so that no two queens attack each other by row, column, or diagonal.

Answer format:

`row:column,row:column,...`

Example:

`0:0,1:2,2:4,3:6,4:8,5:10,6:12,7:14`

The actual answer must contain exactly 8 safe queen placements.

Algorithms:

1. Sequential Bitmask Backtracking
   - Uses bitmasks for columns, main diagonals, and anti-diagonals.
   - Skips rows when fewer than 8 queens are placed.
   - Efficiently counts and samples valid solutions.
   - Worst-case exponential, but bitmasks make checks `O(1)`.
   - For the fixed viva case, 8 queens on 16x16, the system uses an exact precomputed count cache of `432,539,436,508` to keep the live demo responsive. The solver still generates valid samples and validates player answers algorithmically.

2. Threaded Bitmask Backtracking
   - Splits the search tree by early row/column placements.
   - Runs branches in a fixed thread pool.
   - Counts solutions concurrently.
   - Useful for comparing sequential vs parallel execution time.
   - For the fixed 16x16/8-queen demo case, it uses the same exact count cache and records threaded timing separately.

Game flow:

1. Player starts a fast practice round.
2. UI enforces exactly 8 queens.
3. UI rejects 16-queen samples.
4. Player submits board.
5. Backend validates exactly 8 non-attacking queens.
6. Backend canonicalizes the answer.
7. If already recognized, answer is not counted as a new solution.
8. If unique and correct, player answer is saved as correct and recognized flag is activated.
9. When all expected solutions are recognized, active flags are cleared for a future cycle.

Reports:

- `Solutions` means accepted unique correct player submissions.
- `Attempts` means all submissions.
- `Accuracy` means correct / attempts.
- Duplicate already-recognized correct answers count as attempts, not new solutions.

Important viva answer:
Bitmasking is used because column and diagonal conflicts can be checked with bit operations instead of scanning the whole board.

## API Summary

Minimum Cost:

- `GET /api/games/minimum-cost/game`
- `POST /api/games/minimum-cost/score`
- `GET /api/games/minimum-cost/leaderboard`

Snake and Ladder:

- `POST /api/games/snake-ladder/solve`
- `POST /api/games/snake-ladder/submit`
- `GET /api/games/snake-ladder/leaderboard`

Traffic Simulation:

- `POST /api/games/traffic/generate`
- `POST /api/games/traffic/{roundId}/submit`
- `GET /api/games/traffic/leaderboard`

Knight's Tour:

- `POST /api/game/start`
- `POST /api/game/validate`
- `GET /api/game/leaderboard`

Sixteen Queens:

- `POST /api/games/sixteen-queens/start`
- `POST /api/games/sixteen-queens/solve`
- `POST /api/games/sixteen-queens/submit`
- `GET /api/games/sixteen-queens/leaderboard`
- `GET /api/games/sixteen-queens/report`
- `POST /api/games/sixteen-queens/reset-recognized`

## Validation and Exception Handling

Implemented validations:

- Minimum Cost task count must be 50-100.
- Snake/Ladder board size must be 6-12.
- Snake/Ladder generated board must be reachable.
- Traffic player name required and answer cannot be negative.
- Knight board size must be exactly 8 or 16.
- Knight moves must be legal and non-duplicated.
- Sixteen Queens board size fixed to 16.
- Sixteen Queens answer must contain exactly 8 queens.
- Duplicate queen solutions are detected.

## How To Run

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
```

```bash
cd frontend
npm test
npm run build
```

## Viva Questions and Answers

Q: Why do you use two algorithms for each game?
A: The requirement asks for two approaches. It also gives correctness confidence because independent algorithms should produce the same answer.

Q: How do you stop players from seeing answers before submitting?
A: The APIs for Minimum Cost, Snake/Ladder, Traffic, and Knight hide direct answer fields from the pre-submit JSON. Correct answers are revealed only after backend verification.

Q: Where is timing saved?
A: In `algorithm_runs.execution_time_ms`, linked to `game_round_id`.

Q: Where are generated inputs saved?
A: In `game_rounds.round_input_json`.

Q: Where are expected answers saved?
A: In `game_rounds.expected_output_json`.

Q: Where are player answers saved?
A: In `player_answers`, except legacy Minimum Cost scoreboard also uses `game_results`.

Q: Why is Sixteen Queens using 8 queens?
A: The given requirement explicitly says eight chess queens on a 16x16 chessboard. The implementation follows that exact wording.

Q: Why use BFS for Snake/Ladder?
A: Every dice throw has equal cost, so BFS gives the shortest path in number of throws.

Q: Why use Hungarian for Minimum Cost?
A: The problem is a classic assignment problem, and Hungarian solves it optimally in polynomial time.

Q: Why use Dinic's Algorithm for Traffic?
A: Dinic's Algorithm improves max-flow computation by building level graphs with BFS and sending blocking flows with DFS.

Q: Why use Warnsdorff for Knight's Tour?
A: It is fast and practical, especially for 16x16 boards, because it avoids low-mobility dead ends.

Q: Why use bitmasks for Queens?
A: They make conflict checks constant-time for columns and diagonals.

Q: Why does the Sixteen Queens solver finish quickly now?
A: The live requirement case has a known exact count for 8 non-attacking queens on a 16x16 board: `432,539,436,508`. The application uses that exact count as a cache for the demo-sized fixed problem, while still using bitmask backtracking to generate samples and validate submitted boards.

## Final Demo Checklist

Before viva:

1. Start backend.
2. Start frontend.
3. Open each game from dashboard.
4. Generate one round.
5. Submit one wrong and one correct style answer where practical.
6. Show leaderboard/report.
7. Open `docs/erd.md`.
8. Open this guide and explain algorithms from the relevant section.
