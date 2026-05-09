# PDSA Game System ERD

```mermaid
erDiagram
    PLAYERS {
        integer id PK
        text player_name UK
        text created_at
    }

    GAME_TYPES {
        integer id PK
        text code UK
        text display_name UK
        text created_at
    }

    GAME_ROUNDS {
        integer id PK
        integer game_type_id FK
        integer round_no
        text round_input_json
        text expected_output_json
        integer is_closed
        text closed_at
        text created_at
    }

    GAME_ALGORITHMS {
        integer id PK
        integer game_type_id FK
        text algorithm_name
        text description
        integer is_enabled
        text created_at
    }

    ALGORITHM_RUNS {
        integer id PK
        integer game_round_id FK
        text algorithm_name
        text algorithm_variant
        real execution_time_ms
        text result_json
        text created_at
    }

    PLAYER_ANSWERS {
        integer id PK
        integer game_round_id FK
        integer player_id FK
        text answer_json
        integer is_correct
        text submitted_at
    }

    RECOGNIZED_SOLUTIONS {
        integer id PK
        integer game_type_id FK
        text solution_hash UK
        text solution_json
        integer recognized_by_player_id FK
        text recognized_at
        integer is_active
    }

    ALGORITHM_SOLUTION_ANSWERS {
        integer id PK
        integer game_round_id FK
        text algorithm_name
        text solution_hash
        text solution_json
        text created_at
    }

    GAME_RESULTS {
        integer id PK
        text player_name
        integer correct_cost
        integer selected_cost
        integer time_remaining
        integer is_correct
        integer timestamp
    }

    GAME_TYPES ||--o{ GAME_ROUNDS : has
    GAME_TYPES ||--o{ GAME_ALGORITHMS : registers
    GAME_ROUNDS ||--o{ ALGORITHM_RUNS : stores
    GAME_ROUNDS ||--o{ PLAYER_ANSWERS : receives
    PLAYERS ||--o{ PLAYER_ANSWERS : submits
    GAME_TYPES ||--o{ RECOGNIZED_SOLUTIONS : tracks
    PLAYERS ||--o{ RECOGNIZED_SOLUTIONS : recognizes
    GAME_ROUNDS ||--o{ ALGORITHM_SOLUTION_ANSWERS : persists
```

## Notes

- `game_rounds.round_input_json` stores generated round data such as cost matrix, board size, snakes/ladders, traffic capacities, start square, or queen configuration parameters.
- `game_rounds.expected_output_json` stores the correct answer for validation.
- `algorithm_runs` is the timing and result comparison table for all required algorithm approaches.
- `player_answers` stores player submissions for Snake and Ladder, Traffic Simulation, Knight's Tour, and Sixteen Queens.
- `recognized_solutions` stores active duplicate-recognition flags for the Sixteen Queens puzzle.
- `game_results` is retained for the existing Minimum Cost leaderboard UI.

