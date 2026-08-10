package market.guess.ui.console;

import market.guess.OutputProvider;
import market.guess.OutputProviderFactory;

public class ConsoleOutputProviderFactory implements OutputProviderFactory {

  @Override
  public OutputProvider create() {
    return new ConsoleOutputProvider();
  }
}
