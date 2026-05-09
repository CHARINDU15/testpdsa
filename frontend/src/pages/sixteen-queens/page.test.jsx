import { MemoryRouter } from 'react-router-dom';
import { act, fireEvent, render, screen, waitFor } from '@testing-library/react';
import SixteenQueensPage from './page';
import { useQueensGameStore } from '../../features/sixteen-queens/useQueensGameStore';
import * as api from '../../api/sixteenQueensApi';

vi.mock('../../api/sixteenQueensApi');

function renderPage() {
  return render(
    <MemoryRouter>
      <SixteenQueensPage />
    </MemoryRouter>
  );
}

describe('SixteenQueensPage UI', () => {
  beforeEach(() => {
    api.fetchSixteenQueensHistory.mockResolvedValue({ rounds: [], recentAnswers: [] });
    api.fetchSixteenQueensLeaderboard.mockResolvedValue({ leaderboard: [] });
    api.fetchSixteenQueensReport.mockResolvedValue({
      totalKnownSolutionsPersisted: 20,
      activeRecognizedSolutions: 1,
      averageSequentialTimeMs: 1200,
      averageParallelTimeMs: 500
    });
    api.submitSixteenQueens.mockResolvedValue({
      correct: true,
      alreadyRecognized: false,
      message: 'Unique!'
    });
    api.solveSixteenQueens.mockResolvedValue({
      gameRoundId: 1,
      sequentialTimeMs: 1000,
      parallelTimeMs: 400,
      speedup: 2.5,
      sampleSolutions: []
    });
    api.fetchSixteenQueensSamples.mockResolvedValue({ sampleSolutions: [] });
    api.closeSixteenQueensRound.mockResolvedValue({});
    api.resetSixteenQueensRecognized.mockResolvedValue({});

    useQueensGameStore.getState().clearBoard();
    useQueensGameStore.setState({
      submitForm: { playerName: '', gameRoundId: '' },
      celebration: null,
      gameState: 'playing',
      toasts: []
    });
  });

  it('places queens and marks conflict lanes', async () => {
    const { container } = renderPage();

    expect(screen.getByRole('heading', { name: /Place 8 Safe Queens/i })).toBeInTheDocument();

    const row1col1 = await screen.findByRole('button', { name: /^Row 1 column 1$/i });
    const row2col1 = screen.getByRole('button', { name: /^Row 2 column 1$/i });

    fireEvent.click(row1col1);
    fireEvent.click(row2col1);

    expect(container.querySelectorAll('.conflict-lane').length).toBeGreaterThan(0);
  });

  it('does not allow placing more than eight queens', async () => {
    renderPage();

    const safeCells = [
      ['Row 1 column 1', 0],
      ['Row 2 column 5', 4],
      ['Row 3 column 8', 7],
      ['Row 4 column 6', 5],
      ['Row 5 column 3', 2],
      ['Row 6 column 7', 6],
      ['Row 7 column 2', 1],
      ['Row 8 column 4', 3]
    ];

    for (const [label] of safeCells) {
      fireEvent.click(screen.getByRole('button', { name: label }));
    }

    fireEvent.click(screen.getByRole('button', { name: 'Row 10 column 10' }));

    await waitFor(() => {
      expect(screen.getByText(/8 queens only/i)).toBeInTheDocument();
    });
    expect(screen.getByText(/Queens:/i)).toHaveTextContent('8/8');
  });

  it('shows duplicate toast when backend marks solution as already recognized', async () => {
    api.submitSixteenQueens.mockResolvedValueOnce({
      correct: true,
      alreadyRecognized: true,
      message: 'Duplicate solution'
    });

    renderPage();

    const validBoard = Array(16).fill(-1);
    [0, 4, 7, 5, 2, 6, 1, 3].forEach((col, row) => {
      validBoard[row] = col;
    });
    await act(async () => {
      useQueensGameStore.setState({
        board: validBoard,
        analysis: {
          queensPlaced: 8,
          isComplete: true,
          isValid: true,
          conflictingCells: new Set(),
          conflictRows: new Set(),
          conflictColumns: new Set(),
          conflictDiagonals: new Set(),
          conflictAntiDiagonals: new Set()
        }
      });
    });

    fireEvent.change(screen.getByLabelText(/Player name/i), { target: { value: 'Ari' } });
    fireEvent.click(screen.getByRole('button', { name: /Submit arrangement/i }));

    await waitFor(() => {
      expect(screen.getByText(/already discovered/i)).toBeInTheDocument();
    });
  });

  it('clears the board and player form after a unique accepted solution', async () => {
    renderPage();

    const validBoard = Array(16).fill(-1);
    [0, 4, 7, 5, 2, 6, 1, 3].forEach((col, row) => {
      validBoard[row] = col;
    });
    await act(async () => {
      useQueensGameStore.setState({
        board: validBoard,
        analysis: {
          queensPlaced: 8,
          isComplete: true,
          isValid: true,
          conflictingCells: new Set(),
          conflictRows: new Set(),
          conflictColumns: new Set(),
          conflictDiagonals: new Set(),
          conflictAntiDiagonals: new Set()
        }
      });
    });

    fireEvent.change(screen.getByLabelText(/Player name/i), { target: { value: 'Ari' } });
    fireEvent.click(screen.getByRole('button', { name: /Submit arrangement/i }));

    await waitFor(() => {
      expect(screen.getByLabelText(/Player name/i)).toHaveValue('');
      expect(screen.getByLabelText(/Answer/i)).toHaveValue('Incomplete board');
    });
  });
});
