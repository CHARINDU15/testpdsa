import { analyzeBoard, createEmptyBoard, evaluatePreview, getBoardStatus, parseAnswerString, toAnswerString } from './validation';

describe('validation engine', () => {
  it('serializes a complete board and reports status', () => {
    const board = createEmptyBoard(16);
    [0, 4, 7, 5, 2, 6, 1, 3].forEach((col, row) => {
      board[row] = col;
    });
    const analysis = analyzeBoard(board, 16);

    expect(analysis.isComplete).toBe(true);
    expect(getBoardStatus(analysis)).toBe('valid');
    expect(toAnswerString(board)).toBe('0:0,1:4,2:7,3:5,4:2,5:6,6:1,7:3');
  });

  it('detects column and diagonal conflicts', () => {
    const board = createEmptyBoard(16);
    board[0] = 0;
    board[1] = 0;
    board[2] = 2;

    const analysis = analyzeBoard(board, 16);

    expect(analysis.isValid).toBe(false);
    expect(analysis.conflictColumns.has(0)).toBe(true);
    expect(analysis.conflictingCells.size).toBeGreaterThan(0);
  });

  it('evaluates hover preview before placement', () => {
    const board = createEmptyBoard(16);
    board[0] = 2;

    const preview = evaluatePreview(board, 3, 8, 16);
    const conflictPreview = evaluatePreview(board, 1, 3, 16);

    expect(preview.isValidPlacement).toBe(true);
    expect(conflictPreview.isValidPlacement).toBe(false);
  });

  it('rejects samples that contain 16 queens instead of 8', () => {
    const legacySixteenQueenSample = Array.from({ length: 16 }, (_, index) => index).join(',');
    expect(parseAnswerString(legacySixteenQueenSample, 16)).toBeNull();
  });
});
