package market.guess.ui.console;

import market.guess.OutputProvider;

public class ConsoleOutputProvider implements OutputProvider {

  @Override
  public void print(Object object) {
    IO.print(object);
  }

  @Override
  public void println(Object object) {
    IO.println(object);
  }
}
