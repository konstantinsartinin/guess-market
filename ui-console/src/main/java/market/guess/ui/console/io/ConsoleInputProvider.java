package market.guess.ui.console.io;

import java.util.Scanner;

public class ConsoleInputProvider implements InputProvider {
  private final Scanner scanner = new Scanner(System.in);

  @Override
  public void close() throws Exception {
    scanner.close();
  }

  @Override
  public String nextLine() {
    return scanner.hasNextLine() ? scanner.nextLine() : null;
  }
}
