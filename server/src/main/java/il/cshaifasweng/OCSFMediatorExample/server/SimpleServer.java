package il.cshaifasweng.OCSFMediatorExample.server;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.concurrent.ThreadLocalRandom;

import il.cshaifasweng.OCSFMediatorExample.entities.GameStarted;
import il.cshaifasweng.OCSFMediatorExample.entities.GameState;
import il.cshaifasweng.OCSFMediatorExample.entities.MoveRequest;
import il.cshaifasweng.OCSFMediatorExample.entities.Warning;
import il.cshaifasweng.OCSFMediatorExample.server.ocsf.AbstractServer;
import il.cshaifasweng.OCSFMediatorExample.server.ocsf.ConnectionToClient;
import il.cshaifasweng.OCSFMediatorExample.server.ocsf.SubscribedClient;

public class SimpleServer extends AbstractServer {
    private static final char EMPTY = ' ';
    private static final int SIZE = 3;

    private final char[][] board = new char[SIZE][SIZE];
    private ConnectionToClient firstPlayer;
    private ConnectionToClient secondPlayer;
    private char firstPlayerMark;
    private char secondPlayerMark;
    private char currentTurn;
    private boolean gameOver;
    private int movesPlayed;

    private static final ArrayList<SubscribedClient> SubscribersList = new ArrayList<>();

    public SimpleServer(int port) {
        super(port);
        for (char[] row : board) {
            Arrays.fill(row, EMPTY);
        }
    }

    @Override
    protected synchronized void clientConnected(ConnectionToClient client) {
        if (firstPlayer == null) {
            firstPlayer = client;
            System.out.println("Player 1 connected. Waiting for Player 2.");
        } else if (secondPlayer == null) {
            secondPlayer = client;
            System.out.println("Player 2 connected.");

            firstPlayerMark = ThreadLocalRandom.current().nextBoolean() ? 'X' : 'O';
            secondPlayerMark = firstPlayerMark == 'X' ? 'O' : 'X';
            currentTurn = ThreadLocalRandom.current().nextBoolean() ? 'X' : 'O';

            System.out.printf("Player 1 is %c, Player 2 is %c. %c starts.%n",
                    firstPlayerMark, secondPlayerMark, currentTurn);

            send(firstPlayer, new GameStarted(firstPlayerMark, currentTurn));
            send(secondPlayer, new GameStarted(secondPlayerMark, currentTurn));
        }
    }

    @Override
    protected void handleMessageFromClient(Object msg, ConnectionToClient client) {
        if (msg instanceof MoveRequest) {
            handleMove((MoveRequest) msg, client);
            return;
        }

        String message = msg.toString();
        if (message.startsWith("#warning")) {
            send(client, new Warning("Warning from server!"));
        } else if (message.startsWith("add client")) {
            SubscribersList.add(new SubscribedClient(client));
            send(client, "client added successfully");
        } else if (message.startsWith("remove client")) {
            SubscribersList.removeIf(subscriber -> subscriber.getClient().equals(client));
        }
    }

    private synchronized void handleMove(MoveRequest move, ConnectionToClient client) {
        if (firstPlayer == null || secondPlayer == null || gameOver) {
            return;
        }

        char mark;
        if (client == firstPlayer) {
            mark = firstPlayerMark;
        } else if (client == secondPlayer) {
            mark = secondPlayerMark;
        } else {
            return;
        }

        int row = move.row();
        int column = move.column();

        if (mark != currentTurn || row < 0 || row >= SIZE || column < 0 || column >= SIZE) {
            return;
        }

        if (board[row][column] != EMPTY) {
            return;
        }

        board[row][column] = mark;
        movesPlayed++;

        char winner = hasWon(mark) ? mark : EMPTY;
        gameOver = winner != EMPTY || movesPlayed == SIZE * SIZE;
        if (!gameOver) {
            currentTurn = mark == 'X' ? 'O' : 'X';
        }

        GameState state = new GameState(board, currentTurn, gameOver, winner);
        send(firstPlayer, state);
        send(secondPlayer, state);
    }

    private boolean hasWon(char mark) {
        for (int index = 0; index < SIZE; index++) {
            boolean rowMatches = board[index][0] == mark
                    && board[index][1] == mark && board[index][2] == mark;
            boolean columnMatches = board[0][index] == mark
                    && board[1][index] == mark && board[2][index] == mark;

            if (rowMatches || columnMatches) {
                return true;
            }
        }

        boolean mainDiagonalMatches = board[0][0] == mark
                && board[1][1] == mark && board[2][2] == mark;
        boolean otherDiagonalMatches = board[0][2] == mark
                && board[1][1] == mark && board[2][0] == mark;
        return mainDiagonalMatches || otherDiagonalMatches;
    }

    private void send(ConnectionToClient client, Object message) {
        try {
            client.sendToClient(message);
        } catch (IOException e) {
            System.err.println("Could not send " + message.getClass().getSimpleName()
                    + ": " + e.getMessage());
        }
    }

    public void sendToAllClients(String message) {
        for (SubscribedClient subscriber : SubscribersList) {
            send(subscriber.getClient(), message);
        }
    }
}