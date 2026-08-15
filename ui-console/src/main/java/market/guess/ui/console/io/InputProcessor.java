package market.guess.ui.console.io;

import java.util.List;
import java.util.Scanner;
import java.util.function.Function;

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
    newLine();
    IO.println("<<- GUESS MARKET ->>");
  }

  public void printState() {
    nextLine();
    println("    Option   |         Value | Shares ");

    newLine();
  }

  public String readLine(String prompt) {
    print(prompt);
    return nextLine().trim();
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

  public boolean readYesNo(String prompt) {
    while (true) {
      var raw = readLine("%s [Y/N]: ".formatted(prompt)).toLowerCase();

      switch (raw) {
        case "y", "yes" -> {
          return true;
        }
        case "n", "no" -> {
          return false;
        }
        default -> IO.println("Please answer y/yes or n/no.");
      }
    }
  }

  public <T> T readSelect(String prompt, List<T> items, Function<T, String> function) {

    for (var i = 0; i < items.size(); i++) {
      IO.println("   [%d]->> %s".formatted(i + 1, function.apply(items.get(i))));
    }

    var pick = readInt(prompt, 1, items.size());

    return items.get(pick - 1);
  }

  private String nextLine() {
    return scanner.hasNextLine() ? scanner.nextLine() : null;
  }
}
