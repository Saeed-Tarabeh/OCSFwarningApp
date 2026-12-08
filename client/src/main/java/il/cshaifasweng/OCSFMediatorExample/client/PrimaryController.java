package il.cshaifasweng.OCSFMediatorExample.client;

import java.io.IOException;

import il.cshaifasweng.OCSFMediatorExample.entities.GameStarted;
import il.cshaifasweng.OCSFMediatorExample.entities.GameState;
import il.cshaifasweng.OCSFMediatorExample.entities.MoveRequest;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;

public class PrimaryController {
    @FXML
    private TextField hostField;

    @FXML
    private TextField portField;

    @FXML
    private Label connectionStatus;

    @FXML
    private GridPane boardGrid;

    private char myMark;

    @FXML
    private void connectToServer() {
        SimpleClient client = SimpleClient.getClient();
        if (client.isConnected()) {
            return;
        }

        String host = hostField.getText().trim();
        if (host.isEmpty()) {
            connectionStatus.setText("Enter a server address.");
            return;
        }

        int port;
        try {
            port = Integer.parseInt(portField.getText().trim());
        } catch (NumberFormatException e) {
            connectionStatus.setText("Enter a port from 1 to 65535.");
            return;
        }

        if (port < 1 || port > 65535) {
            connectionStatus.setText("Enter a port from 1 to 65535.");
            return;
        }

        client.setHost(host);
        client.setPort(port);

        try {
            client.openConnection();
            connectionStatus.setText("Connected to " + host + ":" + port
                    + ". Waiting for the game to start.");
        } catch (IOException e) {
            connectionStatus.setText("Connection failed. Check the address and port.");
        }
    }

    void showGameStarted(GameStarted event) {
        myMark = event.yourMark();
        boolean myTurn = myMark == event.startingMark();

        for (Node child : boardGrid.getChildren()) {
            Button square = (Button) child;
            square.setText("");
            square.setDisable(!myTurn);
        }

        showTurn(myTurn);
    }

    void showGameState(GameState event) {
        char[][] board = event.board();
        boolean myTurn = !event.gameOver() && myMark == event.currentTurn();

        for (Node child : boardGrid.getChildren()) {
            Button square = (Button) child;
            int row = GridPane.getRowIndex(square);
            int column = GridPane.getColumnIndex(square);
            char mark = board[row][column];

            square.setText(mark == ' ' ? "" : String.valueOf(mark));
            square.setDisable(!myTurn || mark != ' ');
        }

        if (event.gameOver()) {
            if (event.winner() == ' ') {
                connectionStatus.setText("Draw.");
            } else if (event.winner() == myMark) {
                connectionStatus.setText("You are " + myMark + ". You won!");
            } else {
                connectionStatus.setText("You are " + myMark + ". " + event.winner() + " won.");
            }
        } else {
            showTurn(myTurn);
        }
    }

    private void showTurn(boolean myTurn) {
        connectionStatus.setText("You are " + myMark
                + (myTurn ? ". Your turn." : ". Waiting for the other player's move."));
    }

    @FXML
    private void playSquare(ActionEvent event) {
        Button square = (Button) event.getSource();
        int row = GridPane.getRowIndex(square);
        int column = GridPane.getColumnIndex(square);

        try {
            SimpleClient.getClient().sendToServer(new MoveRequest(row, column));
        } catch (IOException e) {
            connectionStatus.setText("Could not send move.");
        }
    }
}