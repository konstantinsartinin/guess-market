package market.guess.ui.console;

import market.guess.InputProvider;
import market.guess.InputProviderFactory;

public class ConsoleInputProviderFactory implements InputProviderFactory {

  @Override
  public InputProvider create() {
    return new ConsoleInputProvider();
  }
}
