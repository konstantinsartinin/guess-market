package market.guess.ui.console;

public class ConsoleOutputProviderFactory implements OutputProviderFactory {

  @Override
  public OutputProvider create() {
    return new ConsoleOutputProvider();
  }
}
