package market.guess.ui.console;

import java.util.Scanner;
import market.guess.InputProvider;

public class ConsoleInputProvider implements InputProvider {
  private final Scanner scanner = new Scanner(System.in);

  @Override
  public int nextInt() {
    while (!scanner.hasNextInt()) {
      scanner.next();
    }

    return scanner.nextInt();
  }

  @Override
  public void close() throws Exception {
    scanner.close();
  }
}
