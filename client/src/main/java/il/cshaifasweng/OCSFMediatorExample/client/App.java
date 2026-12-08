package il.cshaifasweng.OCSFMediatorExample.client;

import java.io.IOException;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;

import il.cshaifasweng.OCSFMediatorExample.entities.GameStarted;
import il.cshaifasweng.OCSFMediatorExample.entities.GameState;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.stage.Stage;

public class App extends Application {
    private static Scene scene;
    private SimpleClient client;
    private PrimaryController primaryController;

    @Override
    public void start(Stage stage) throws IOException {
        client = SimpleClient.getClient();

        FXMLLoader loader = new FXMLLoader(App.class.getResource("primary.fxml"));
        scene = new Scene(loader.load(), 640, 480);
        primaryController = loader.getController();

        EventBus.getDefault().register(this);
        stage.setScene(scene);
        stage.show();
    }

    static void setRoot(String fxml) throws IOException {
        scene.setRoot(loadFXML(fxml));
    }

    private static Parent loadFXML(String fxml) throws IOException {
        FXMLLoader loader = new FXMLLoader(App.class.getResource(fxml + ".fxml"));
        return loader.load();
    }

    @Override
    public void stop() throws Exception {
        EventBus.getDefault().unregister(this);

        if (client != null && client.isConnected()) {
            try {
                client.sendToServer("remove client");
            } finally {
                client.closeConnection();
            }
        }

        super.stop();
    }

    @Subscribe
    public void onGameStarted(GameStarted event) {
        Platform.runLater(() -> primaryController.showGameStarted(event));
    }

    @Subscribe
    public void onGameState(GameState event) {
        Platform.runLater(() -> primaryController.showGameState(event));
    }

    @Subscribe
    public void onWarningEvent(WarningEvent event) {
        Platform.runLater(() -> {
            Alert alert = new Alert(
                    AlertType.WARNING,
                    String.format("Message: %s%nTimestamp: %s",
                            event.getWarning().getMessage(),
                            event.getWarning().getTime()));
            alert.show();
        });
    }

    public static void main(String[] args) {
        launch(args);
    }
}