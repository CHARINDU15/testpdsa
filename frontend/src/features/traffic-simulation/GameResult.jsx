function GameResult({ isCorrect, outcome, correctAnswer, playerAnswer, algorithmTime, onPlayAgain }) {
  const result = outcome || (isCorrect ? 'WIN' : 'LOSE');
  const formatMs = (value) => {
    const numeric = Number(value || 0);
    return numeric > 0 && numeric < 0.01 ? '<0.01' : numeric.toFixed(3);
  };

  if (result === 'WIN') {
    return (
      <div className="game-result win">
        <div className="result-icon">✓</div>
        <h2>Correct Answer</h2>
        <p className="result-message">
          You identified the maximum flow as <strong>{correctAnswer}</strong> vehicles/min.
        </p>
        <p className="algorithm-time">
          Algorithm time: <strong>{formatMs(algorithmTime)} ms</strong>
        </p>
        <button onClick={onPlayAgain} className="btn-play-again">Play Again</button>
      </div>
    );
  }

  if (result === 'DRAW') {
    return (
      <div className="game-result draw">
        <div className="result-icon">=</div>
        <h2>Draw</h2>
        <p className="result-message">
          You answered <strong>{playerAnswer}</strong>. The exact maximum flow is <strong>{correctAnswer}</strong> vehicles/min.
        </p>
        <button onClick={onPlayAgain} className="btn-play-again">Try Another Round</button>
      </div>
    );
  }

  return (
    <div className="game-result lose">
      <div className="result-icon">X</div>
      <h2>Incorrect Answer</h2>
      <p className="result-message">
        You answered <strong>{playerAnswer}</strong>, but the correct answer is <strong>{correctAnswer}</strong>.
      </p>
      <p className="result-diff">
        Difference: {Math.abs(playerAnswer - correctAnswer)} vehicles/min
      </p>
      <button onClick={onPlayAgain} className="btn-play-again">Try Again</button>
    </div>
  );
}

export default GameResult;
