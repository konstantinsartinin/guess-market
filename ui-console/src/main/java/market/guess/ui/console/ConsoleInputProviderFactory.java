package market.guess.ui.console;

public class ConsoleInputProviderFactory implements InputProviderFactory {

  @Override
  public InputProvider create() {
    return new ConsoleInputProvider();
  }
}
