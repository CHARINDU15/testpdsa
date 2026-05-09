export const BOARD_SIZE = 16;
export const QUEEN_COUNT = 8;

export function createEmptyBoard(size = BOARD_SIZE) {
  return Array(size).fill(-1);
}

function keyFor(row, col) {
  return `${row}-${col}`;
}

export function toAnswerString(board) {
  const placements = board
    .map((col, row) => ({ row, col }))
    .filter(({ col }) => col >= 0);

  if (placements.length !== QUEEN_COUNT) {
    return '';
  }

  return placements.map(({ row, col }) => `${row}:${col}`).join(',');
}

export function parseAnswerString(answer, size = BOARD_SIZE) {
  if (!answer || typeof answer !== 'string') {
    return null;
  }

  const board = createEmptyBoard(size);

  if (answer.includes(':')) {
    const pairs = answer.split(',');
    if (pairs.length !== QUEEN_COUNT) {
      return null;
    }

    for (const pair of pairs) {
      const [rowRaw, colRaw] = pair.split(':');
      const row = Number(rowRaw);
      const col = Number(colRaw);
      if (
        !Number.isInteger(row) ||
        !Number.isInteger(col) ||
        row < 0 ||
        row >= size ||
        col < 0 ||
        col >= size ||
        board[row] !== -1
      ) {
        return null;
      }
      board[row] = col;
    }

    return board;
  }

  const parsed = answer.split(',').map((value) => Number(value));
  const placedCount = parsed.filter((value) => value >= 0).length;
  if (
    parsed.length !== size ||
    placedCount !== QUEEN_COUNT ||
    parsed.some((value) => !Number.isInteger(value) || value < -1 || value >= size)
  ) {
    return null;
  }

  return parsed;
}

export function analyzeBoard(board, size = BOARD_SIZE) {
  const columnCounts = new Map();
  const diagonalCounts = new Map();
  const antiDiagonalCounts = new Map();

  board.forEach((col, row) => {
    if (col < 0) {
      return;
    }

    const diagonal = row - col;
    const antiDiagonal = row + col;

    columnCounts.set(col, (columnCounts.get(col) || 0) + 1);
    diagonalCounts.set(diagonal, (diagonalCounts.get(diagonal) || 0) + 1);
    antiDiagonalCounts.set(antiDiagonal, (antiDiagonalCounts.get(antiDiagonal) || 0) + 1);
  });

  const conflictingCells = new Set();
  const conflictRows = new Set();
  const conflictColumns = new Set();
  const conflictDiagonals = new Set();
  const conflictAntiDiagonals = new Set();

  board.forEach((col, row) => {
    if (col < 0) {
      return;
    }

    const diagonal = row - col;
    const antiDiagonal = row + col;
    const inConflict =
      (columnCounts.get(col) || 0) > 1 ||
      (diagonalCounts.get(diagonal) || 0) > 1 ||
      (antiDiagonalCounts.get(antiDiagonal) || 0) > 1;

    if (!inConflict) {
      return;
    }

    conflictingCells.add(keyFor(row, col));
    conflictRows.add(row);
    conflictColumns.add(col);

    if ((diagonalCounts.get(diagonal) || 0) > 1) {
      conflictDiagonals.add(diagonal);
    }

    if ((antiDiagonalCounts.get(antiDiagonal) || 0) > 1) {
      conflictAntiDiagonals.add(antiDiagonal);
    }
  });

  const queensPlaced = board.filter((value) => value >= 0).length;

  return {
    queensPlaced,
    isComplete: queensPlaced === QUEEN_COUNT,
    isValid: queensPlaced <= QUEEN_COUNT && conflictingCells.size === 0,
    conflictingCells,
    conflictRows,
    conflictColumns,
    conflictDiagonals,
    conflictAntiDiagonals
  };
}

export function evaluatePreview(board, row, col, size = BOARD_SIZE) {
  const simulated = [...board];
  simulated[row] = col;
  const analysis = analyzeBoard(simulated, size);
  const simulatedKey = keyFor(row, col);

  return {
    isValidPlacement: !analysis.conflictingCells.has(simulatedKey),
    attackRows: analysis.conflictRows,
    attackColumns: analysis.conflictColumns,
    attackDiagonals: analysis.conflictDiagonals,
    attackAntiDiagonals: analysis.conflictAntiDiagonals
  };
}

export function getBoardStatus(analysis) {
  if (!analysis.isComplete) {
    return 'incomplete';
  }

  if (!analysis.isValid) {
    return 'conflict';
  }

  return 'valid';
}
