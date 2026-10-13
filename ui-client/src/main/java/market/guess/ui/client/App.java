package market.guess.ui.client;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.stage.Stage;
import market.guess.ui.desktop.AppView;

public final class App extends Application {
  private ServerClient client;

  @Override
  public void start(Stage stage) {
    var args = getParameters().getNamed();
    client =
        new ServerClient(
            args.getOrDefault("server", "http://localhost:8080/guess-market") + "/api");
    var login = client.login(args.getOrDefault("user", System.getProperty("user.name")));
    if (!login.isSuccess()) {
      System.err.println(login.getMessage());
      Platform.exit();
      return;
    }
    client.pull();

    var view =
        new AppView(
            stage,
            new RemoteCatalogContext(client),
            new RemoteGuessMarketContext(client),
            new RemoteAccountContext(client));
    // refreshData reselects the event and user by id, so a refresh keeps the selection
    client.startPolling(() -> Platform.runLater(view.getState()::refreshData));
    stage.show();
  }

  @Override
  public void stop() {
    client.logout();
    client.close();
  }
}
