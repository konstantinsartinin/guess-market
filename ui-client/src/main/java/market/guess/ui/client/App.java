package market.guess.ui.client;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.concurrent.CompletableFuture;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import market.guess.model.chat.ChatMessageDTO;
import market.guess.ui.desktop.AppView;

public final class App extends Application {
  private ServerClient client;

  @Override
  public void start(Stage loginStage) {
    var args = getParameters().getNamed();
    var loader = new FXMLLoader(App.class.getResource("login.fxml"));
    try {
      var scene = new Scene(loader.load());
      scene.getStylesheets().add(AppView.class.getResource("theme.css").toExternalForm());
      loginStage.setScene(scene);
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
    loader
        .<LoginController>getController()
        .init(
            args.getOrDefault("server", "http://localhost:8080/guess-market"),
            args.getOrDefault("user", ""),
            (loggedIn, user) -> {
              client = loggedIn;
              openMarket(user);
              loginStage.close();
            });
    loginStage.setTitle("Guess Market");
    loginStage.setResizable(false);
    loginStage.show();
  }

  private void openMarket(String user) {
    var stage = new Stage();
    var view =
        new AppView(
            stage,
            new RemoteCatalogContext(client),
            new RemoteGuessMarketContext(client),
            new RemoteAccountContext(client),
            user);
    var state = view.getState();
    state.setChatSender(
        text ->
            CompletableFuture.runAsync(
                () -> {
                  var sent = client.say(text);
                  if (!sent.isSuccess()) {
                    var note = new ChatMessageDTO(0, "", "Not sent", sent.getMessage());
                    Platform.runLater(() -> state.getChat().add(note));
                  }
                }));
    client.startPolling(
        () -> Platform.runLater(state::refreshData),
        said -> Platform.runLater(() -> state.getChat().addAll(said)));
    stage.show();
  }

  @Override
  public void stop() {
    if (client != null) {
      client.logout();
      client.close();
    }
  }
}
