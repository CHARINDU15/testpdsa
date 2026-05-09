package com.nibm.pdsa.games.knightstour.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;

import java.util.List;

public class StartGameResponse {

    private Long knightId;
    private String startPosition;
    private String algorithmType;
    private List<String> solutionSequence;
    private double backtrackingExecutionTimeMs;
    private double warnsdorffExecutionTimeMs;

    public Long getKnightId() {
        return knightId;
    }

    public void setKnightId(Long knightId) {
        this.knightId = knightId;
    }

    public String getStartPosition() {
        return startPosition;
    }

    public void setStartPosition(String startPosition) {
        this.startPosition = startPosition;
    }

    public String getAlgorithmType() {
        return algorithmType;
    }

    public void setAlgorithmType(String algorithmType) {
        this.algorithmType = algorithmType;
    }

    @JsonIgnore
    public List<String> getSolutionSequence() {
        return solutionSequence;
    }

    public void setSolutionSequence(List<String> solutionSequence) {
        this.solutionSequence = solutionSequence;
    }

    public double getBacktrackingExecutionTimeMs() {
        return backtrackingExecutionTimeMs;
    }

    public void setBacktrackingExecutionTimeMs(double backtrackingExecutionTimeMs) {
        this.backtrackingExecutionTimeMs = backtrackingExecutionTimeMs;
    }

    public double getWarnsdorffExecutionTimeMs() {
        return warnsdorffExecutionTimeMs;
    }

    public void setWarnsdorffExecutionTimeMs(double warnsdorffExecutionTimeMs) {
        this.warnsdorffExecutionTimeMs = warnsdorffExecutionTimeMs;
    }
}
