package market.guess.ui.console.io;

import java.util.Scanner;

public final class InputProcessor {
  private final Scanner scanner = new Scanner(System.in);

  public void print(Object object) {
    IO.print(object);
  }

  public void println(Object object) {
    IO.println(object);
  }

  public void newLine() {
    IO.println("");
  }

  public void splashScreen() {
    IO.println("<<-- GUESS MARKET -->>");
  }

  public String readLine(String prompt) {
    print(prompt);
    var line = nextLine();

    return line.trim();
  }

  public int readInt(String prompt, int min, int max) {
    while (true) {
      var raw = nextLine();
      if (raw.isBlank()) {
        println("Please enter a number between %d and %d.".formatted(min, max));
        continue;
      }
      try {
        var value = Integer.parseInt(raw);

        if (value > max || value < min) {
          println(
              "%d is out of range, please enter a number between %d and %d."
                  .formatted(value, min, max));
          continue;
        }
        return value;
      } catch (NumberFormatException e) {
        println(
            "%s in not a number, please enter a number between %d and %d."
                .formatted(raw, min, max));
        continue;
      }
    }
  }

  public String readPath(String prompt) {
    while (true) {
      var raw = readLine(prompt);

      if (raw.isBlank()) {
        println("Please enter a file path.");
        continue;
      }

      return raw;
    }
  }

  private String nextLine() {
    return scanner.hasNextLine() ? scanner.nextLine() : null;
  }
}
