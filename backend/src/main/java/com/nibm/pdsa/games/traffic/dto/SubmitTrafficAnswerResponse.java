package com.nibm.pdsa.games.traffic.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public class SubmitTrafficAnswerResponse {
    @JsonProperty("isCorrect")
    private boolean isCorrect;
    
    @JsonProperty("correctAnswer")
    private int correctAnswer;
    
    @JsonProperty("message")
    private String message;

    @JsonProperty("outcome")
    private String outcome;
    
    @JsonProperty("algorithmExecutionTimeMs")
    private double algorithmExecutionTimeMs;

    public SubmitTrafficAnswerResponse(boolean isCorrect, int correctAnswer, String message, double algorithmExecutionTimeMs) {
        this.isCorrect = isCorrect;
        this.correctAnswer = correctAnswer;
        this.message = message;
        this.algorithmExecutionTimeMs = algorithmExecutionTimeMs;
        this.outcome = isCorrect ? "WIN" : "LOSE";
    }

    public SubmitTrafficAnswerResponse(boolean isCorrect, int correctAnswer, String message, double algorithmExecutionTimeMs, String outcome) {
        this(isCorrect, correctAnswer, message, algorithmExecutionTimeMs);
        this.outcome = outcome;
    }

    public boolean isCorrect() {
        return isCorrect;
    }

    public void setCorrect(boolean correct) {
        isCorrect = correct;
    }

    public int getCorrectAnswer() {
        return correctAnswer;
    }

    public void setCorrectAnswer(int correctAnswer) {
        this.correctAnswer = correctAnswer;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getOutcome() {
        return outcome;
    }

    public void setOutcome(String outcome) {
        this.outcome = outcome;
    }

    public double getAlgorithmExecutionTimeMs() {
        return algorithmExecutionTimeMs;
    }

    public void setAlgorithmExecutionTimeMs(double algorithmExecutionTimeMs) {
        this.algorithmExecutionTimeMs = algorithmExecutionTimeMs;
    }
}
