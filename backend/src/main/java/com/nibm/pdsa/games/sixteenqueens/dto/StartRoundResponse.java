package com.nibm.pdsa.games.sixteenqueens.dto;

public class StartRoundResponse {

    private long gameRoundId;
    private int boardSize;
    private int queenCount;
    private String message;

    public long getGameRoundId() {
        return gameRoundId;
    }

    public void setGameRoundId(long gameRoundId) {
        this.gameRoundId = gameRoundId;
    }

    public int getBoardSize() {
        return boardSize;
    }

    public void setBoardSize(int boardSize) {
        this.boardSize = boardSize;
    }

    public int getQueenCount() {
        return queenCount;
    }

    public void setQueenCount(int queenCount) {
        this.queenCount = queenCount;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
