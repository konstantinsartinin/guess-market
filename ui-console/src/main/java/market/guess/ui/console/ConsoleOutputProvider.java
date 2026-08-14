package market.guess.ui.console;

public class ConsoleOutputProvider implements OutputProvider {

  @Override
  public void print(Object object) {
    IO.print(object);
  }

  @Override
  public void println(Object object) {
    IO.println(object);
  }

  @Override
  public void newLine() {
    IO.println("");
  }
}
