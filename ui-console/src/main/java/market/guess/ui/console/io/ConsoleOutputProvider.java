package market.guess.ui.console.io;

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

  @Override
  public void splashScreen() {
    IO.println("<<-- GUESS MARKET -->>");
  }
}
