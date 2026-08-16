package market.guess.ui.console.io;

import java.util.List;
import java.util.Scanner;
import java.util.function.Function;
import market.guess.api.MarketStateDTO;
import market.guess.api.PurchaseReceiptDTO;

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
    IO.println(padLeft("<<- GUESS MARKET ->>", 36));
  }

  public void printState(MarketStateDTO state) {
    newLine();
    println(
        "%s|%s%s|%s"
            .formatted(
                padAround("Option", 18), space(10), padLeft("Value", 8), padRight("Shares", 8)));

    println("-".repeat(46));

    for (var market : state.markets()) {
      println(
          "%s|%s%s|%s"
              .formatted(
                  padAround(market.name(), 18),
                  space(10),
                  padLeft(market.price(), 8),
                  padRight(market.volume(), 8)));
    }
    newLine();

    println("Event ledger balance: ".formatted(state.accountBalance()));
    println("Commission collected: ".formatted(state.commissionCollected()));
  }

  private static String space(int width) {
    return " ".repeat(width);
  }

  private static String padAround(String input, int width) {
    return input.length() >= width ? input : padRight(padLeft(input, width / 2), width / 2);
  }

  private static String padRight(String input, int width) {
    return input.length() >= width ? input : input + " ".repeat(width - input.length());
  }

  private static String padLeft(String input, int width) {
    return input.length() >= width ? input : " ".repeat(width - input.length()) + input;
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

  public void printReceipt(PurchaseReceiptDTO receipt) {
    println(receipt);
  }
}
