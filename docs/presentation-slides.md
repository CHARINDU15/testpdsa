# PDSA Game System Presentation Slides

## Slide 1: Title

PDSA Algorithm Game System  
Minimum Cost, Snake and Ladder, Traffic Simulation, Knight's Tour, and Sixteen Queens

## Slide 2: Project Goal

- Build a web-based game menu with five algorithm games.
- Generate random game rounds.
- Solve each problem using two suitable algorithms.
- Store round data, player submissions, correct answers, and algorithm execution times.
- Provide a UI for win, lose, draw, and duplicate-recognition behavior.
- Hide correct answers until after backend-verified submission.

## Slide 3: Architecture

- React frontend for game interaction.
- Spring Boot backend for APIs, validation, services, and algorithms.
- SQLite database for persistence.
- Layer flow: UI -> Controller -> Service -> Algorithm -> Repository -> Database.

## Slide 4: Database Design

- `players`: player identity.
- `game_types`: five game modules.
- `game_rounds`: generated input and expected answer.
- `algorithm_runs`: algorithm result and execution time.
- `player_answers`: player submissions and correctness.
- `recognized_solutions`: Sixteen Queens duplicate tracking.
- `algorithm_solution_answers`: solver-generated queen answers.

## Slide 5: Minimum Cost Game

- Random `N` from 50 to 100.
- Cost matrix values from 20 to 200.
- One employee gets one task; one task gets one employee.
- Algorithms:
  - Hungarian Algorithm, `O(N^3)`.
  - Greedy Algorithm, fast heuristic assignment.
- Stores both execution times in `algorithm_runs`.
- Correct cost is not sent as visible game data before submission.

## Slide 6: Snake and Ladder

- Board size `N` from 6 to 12.
- `N-2` snakes and `N-2` ladders generated per round.
- Player chooses from three answer choices.
- Algorithms:
  - BFS shortest path.
  - DP-style iterative relaxation.
- Win, lose, and draw responses are shown in UI.
- Minimum throws are hidden from the JSON response until submit.

## Slide 7: Traffic Simulation

- Directed graph: `A, B, C, D, E, F, G, H, T`.
- Each road capacity is randomly 5 to 15 vehicles/min.
- Player enters maximum flow from A to T.
- Algorithms:
  - Ford-Fulkerson with DFS.
  - Dinic's Algorithm with BFS level graph and DFS blocking flow.
- Graph is displayed in the UI.
- Max-flow value is revealed only after player submission.

## Slide 8: Knight's Tour

- Board size is 8x8 or 16x16.
- Starting square is random each round.
- Goal: visit every square exactly once.
- Algorithms:
  - Backtracking with Warnsdorff ordering.
  - Warnsdorff heuristic.
- Backend stores generated tours and execution time.
- Full backend solution sequence is hidden from API JSON.

## Slide 9: Sixteen Queens Puzzle

- Requirement: place eight queens on a 16x16 board.
- No two queens can share row, column, or diagonal.
- Algorithms:
  - Sequential backtracking.
  - Threaded backtracking.
- Fixed demo count for 8 queens on 16x16 uses exact cached value `432,539,436,508` so the solver view loads quickly.
- Duplicate recognized solutions are rejected until the target set is completed.
- UI and backend enforce exactly 8 queens, not 16 queens.

## Slide 10: Validation and Exceptions

- Board size validation for Snake and Ladder and Knight's Tour.
- Player name validation.
- Numeric answer validation.
- Duplicate queen solution handling.
- Global exception response: `message` and `status`.

## Slide 11: Unit Testing

- Minimum Cost algorithm and controller tests.
- Snake and Ladder algorithm and service tests.
- Traffic max-flow algorithm tests.
- Knight's Tour solver tests.
- Sixteen Queens solver and duplicate-recognition tests.
- Frontend validation and Sixteen Queens UI tests.

## Slide 12: Demo Flow

1. Open dashboard.
2. Select a game menu option.
3. Generate a round.
4. Submit player answer.
5. Show win, lose, draw, or duplicate response.
6. Show stored timing/leaderboard/report data.

## Slide 13: Viva Talking Points

- Why BFS is correct for Snake and Ladder: equal-cost dice throws.
- Why max-flow fits Traffic: road capacity constraints.
- Why Hungarian fits Minimum Cost: exact assignment optimization.
- Why Warnsdorff improves Knight's Tour: chooses constrained squares first.
- Why bitmasking helps Queens: `O(1)` column/diagonal conflict checks.

## Slide 14: Conclusion

- All five required games are implemented.
- Two algorithmic approaches are used where required.
- Execution times and player answers are persisted.
- UI supports natural game flow and result feedback.
- Documentation, ERD, and tests support viva explanation.
