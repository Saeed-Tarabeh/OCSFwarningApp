package il.cshaifasweng.OCSFMediatorExample.server;

import java.io.IOException;
import java.util.ArrayList;
import java.util.concurrent.ThreadLocalRandom;

import il.cshaifasweng.OCSFMediatorExample.entities.GameStarted;
import il.cshaifasweng.OCSFMediatorExample.entities.MoveRequest;
import il.cshaifasweng.OCSFMediatorExample.entities.Warning;
import il.cshaifasweng.OCSFMediatorExample.server.ocsf.AbstractServer;
import il.cshaifasweng.OCSFMediatorExample.server.ocsf.ConnectionToClient;
import il.cshaifasweng.OCSFMediatorExample.server.ocsf.SubscribedClient;

public class SimpleServer extends AbstractServer {
	private ConnectionToClient firstPlayer;
	private ConnectionToClient secondPlayer;
	private char firstPlayerMark;
	private char secondPlayerMark;
	private char currentTurn;
	private static ArrayList<SubscribedClient> SubscribersList = new ArrayList<>();

	public SimpleServer(int port) {
		super(port);
		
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
			try {
				firstPlayer.sendToClient(new GameStarted(firstPlayerMark, currentTurn));
				secondPlayer.sendToClient(new GameStarted(secondPlayerMark, currentTurn));
			} catch (IOException e) {
				System.err.println("Could not send GameStarted: " + e.getMessage());
			}
		}
		
	}

	@Override
	protected void handleMessageFromClient(Object msg, ConnectionToClient client) {
		if (msg instanceof MoveRequest) {
			MoveRequest move = (MoveRequest) msg;
			System.out.printf("Received move at row %d, column %d%n",
					move.row(), move.column());
			return;
		}
		String msgString = msg.toString();
		if (msgString.startsWith("#warning")) {
			Warning warning = new Warning("Warning from server!");
			try {
				client.sendToClient(warning);
				System.out.format("Sent warning to client %s\n", client.getInetAddress().getHostAddress());
			} catch (IOException e) {
				e.printStackTrace();
			}
		}
		else if(msgString.startsWith("add client")){
			SubscribedClient connection = new SubscribedClient(client);
			SubscribersList.add(connection);
			try {
				client.sendToClient("client added successfully");
			} catch (IOException e) {
				throw new RuntimeException(e);
			}
		}
		else if(msgString.startsWith("remove client")){
			if(!SubscribersList.isEmpty()){
				for(SubscribedClient subscribedClient: SubscribersList){
					if(subscribedClient.getClient().equals(client)){
						SubscribersList.remove(subscribedClient);
						break;
					}
				}
			}
		}
	}
	public void sendToAllClients(String message) {
		try {
			for (SubscribedClient subscribedClient : SubscribersList) {
				subscribedClient.getClient().sendToClient(message);
			}
		} catch (IOException e1) {
			e1.printStackTrace();
		}
	}

}
