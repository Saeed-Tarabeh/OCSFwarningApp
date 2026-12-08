package il.cshaifasweng.OCSFMediatorExample.entities;

import java.io.Serializable;

public final class GameState implements Serializable {
    private static final long serialVersionUID = 1L;

    private final char[][] board;
    private final char currentTurn;
    private final boolean gameOver;
    private final char winner;

    public GameState(char[][] board, char currentTurn, boolean gameOver, char winner) {
        this.board = copyBoard(board);
        this.currentTurn = currentTurn;
        this.gameOver = gameOver;
        this.winner = winner;
    }

    public char[][] board() {
        return copyBoard(board);
    }

    public char currentTurn() {
        return currentTurn;
    }

    public boolean gameOver() {
        return gameOver;
    }

    public char winner() {
        return winner;
    }

    private static char[][] copyBoard(char[][] source) {
        char[][] copy = new char[source.length][];
        for (int row = 0; row < source.length; row++) {
            copy[row] = source[row].clone();
        }
        return copy;
    }
}
