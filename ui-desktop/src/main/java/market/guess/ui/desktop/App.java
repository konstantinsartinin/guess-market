package market.guess.ui.desktop;

import javafx.application.Application;
import javafx.stage.Stage;

public final class App extends Application {
  @Override
  public void start(Stage stage) {
    new AppView(stage);
    stage.show();
  }
}
