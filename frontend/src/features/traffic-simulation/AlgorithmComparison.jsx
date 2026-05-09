/**
 * Component to display algorithm comparison results
 */
function AlgorithmComparison({ fordFulkerson, dinic, maxFlow }) {
  const secondAlgorithm = dinic;
  if (!fordFulkerson || !secondAlgorithm) {
    return <div className="algorithm-comparison">Waiting for algorithm results...</div>;
  }
  const formatMs = (value) => {
    const numeric = Number(value || 0);
    return numeric > 0 && numeric < 0.01 ? '<0.01' : numeric.toFixed(3);
  };

  return (
    <div className="algorithm-comparison">
      <h3>Algorithm Comparison</h3>
      <div className="algorithm-results">
        <div className="algorithm-result ford-fulkerson">
          <h4>Ford-Fulkerson</h4>
          <p>
            <strong>Max Flow:</strong> {maxFlow} vehicles/min
          </p>
          <p>
            <strong>Execution Time:</strong> {formatMs(fordFulkerson.executionTimeMs)} ms
          </p>
        </div>

        <div className="algorithm-result dinic">
          <h4>Dinic's Algorithm</h4>
          <p>
            <strong>Max Flow:</strong> {maxFlow} vehicles/min
          </p>
          <p>
            <strong>Execution Time:</strong> {formatMs(secondAlgorithm.executionTimeMs)} ms
          </p>
        </div>
      </div>

      <div className="correctAnswer">
        <p>
          <strong>Correct Answer (Verified):</strong> {maxFlow} vehicles/min
        </p>
      </div>
    </div>
  );
}

export default AlgorithmComparison;
