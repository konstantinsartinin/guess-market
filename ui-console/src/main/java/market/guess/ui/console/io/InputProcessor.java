package market.guess.ui.console.io;

import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.util.List;
import java.util.Scanner;
import java.util.function.Function;
import market.guess.model.market.MarketStateDTO;
import market.guess.model.market.PurchaseReceiptDTO;
import market.guess.model.market.TradeRowDTO;

public final class InputProcessor {
  private static final int OPTION_WIDTH = 18;
  private static final int VALUE_WIDTH = 10;
  private static final int SHARES_WIDTH = 8;
  private static final int QTY_WIDTH = 6;
  private static final int PAID_WIDTH = 8;
  private static final int AT_WIDTH = 20;

  private final Scanner scanner = new Scanner(System.in);

  public void print(Object object) {
    System.out.print(object);
  }

  public void println(Object object) {
    System.out.println(object);
  }

  public void newLine() {
    System.out.println("");
  }

  public void splashScreen() {
    newLine();
    System.out.println(padLeft("<<- GUESS MARKET ->>", 36));
  }

  public void printState(MarketStateDTO state) {
    newLine();
    println(marketRow("Option", "Value", "Shares"));
    println("-".repeat(OPTION_WIDTH + VALUE_WIDTH + SHARES_WIDTH + 2));

    for (var market : state.markets()) {
      println(marketRow(market.name(), market.price(), market.volume()));
    }
    newLine();

    println("Event ledger balance: %s".formatted(state.accountBalance()));
    println("Commission collected: %s".formatted(state.commissionCollected()));
  }

  private static String marketRow(String option, String value, String shares) {
    return "%s|%s|%s"
        .formatted(
            padRight(option, OPTION_WIDTH),
            padLeft(value, VALUE_WIDTH),
            padLeft(shares, SHARES_WIDTH));
  }

  private static String padRight(String input, int width) {
    return input.length() >= width ? input : input + " ".repeat(width - input.length());
  }

  private static String padLeft(String input, int width) {
    return input.length() >= width ? input : " ".repeat(width - input.length()) + input;
  }

  public String readLine(String prompt) {
    print(prompt);
    var line = nextLine();
    return line != null ? line.trim() : "";
  }

  public int readInt(String prompt, int min, int max) {
    while (true) {
      var raw = readLine(prompt);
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
            "'%s' is not a valid number, please enter a number between %d and %d."
                .formatted(raw, min, max));
      }
    }
  }

  public Path readPath(String prompt) {
    while (true) {
      var raw = readLine(prompt);
      if (raw.isBlank()) {
        println("Please enter a file path.");
        continue;
      }
      try {
        return Path.of(unquote(raw));
      } catch (InvalidPathException e) {
        println("'%s' is not a valid file path.".formatted(raw));
      }
    }
  }

  private static String unquote(String raw) {
    if (raw.length() >= 2
        && ((raw.charAt(0) == '"' && raw.charAt(raw.length() - 1) == '"')
            || (raw.charAt(0) == '\'' && raw.charAt(raw.length() - 1) == '\''))) {
      return raw.substring(1, raw.length() - 1);
    }
    return raw;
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
        default -> println("Please answer y/yes or n/no.");
      }
    }
  }

  public <T> T readSelect(String prompt, List<T> items, Function<T, String> function) {
    for (var i = 0; i < items.size(); i++) {
      println("   [%d]->> %s".formatted(i + 1, function.apply(items.get(i))));
    }

    var pick = readInt(prompt, 1, items.size());

    return items.get(pick - 1);
  }

  private String nextLine() {
    return scanner.hasNextLine() ? scanner.nextLine() : null;
  }

  public void printReceipt(PurchaseReceiptDTO receipt) {
    newLine();
    println("Purchase confirmed:");
    println(tradeRow("Option", "Qty", "Cost", "At"));
    println("-".repeat(OPTION_WIDTH + QTY_WIDTH + PAID_WIDTH + AT_WIDTH + 3));

    for (var trade : receipt.trades()) {
      println(tradeRow(trade.optionName(), trade.quantity(), trade.pricePaid(), trade.at()));
    }
    newLine();
    println("Shares cost:       %s".formatted(receipt.sharesCost()));
    println("Commission paid:   %s".formatted(receipt.commissionPaid()));
    println("Total amount paid: %s".formatted(receipt.totalPaid()));

    printState(receipt.stateAfter());
  }

  public void printHistory(List<TradeRowDTO> history) {
    newLine();
    println("Trade history (newest first):");

    if (history.isEmpty()) {
      println("No trades yet.");
      return;
    }

    println(tradeRow("Option", "Qty", "Cost", "At"));
    println("-".repeat(OPTION_WIDTH + QTY_WIDTH + PAID_WIDTH + AT_WIDTH + 3));

    for (var trade : history) {
      println(tradeRow(trade.optionName(), trade.quantity(), trade.pricePaid(), trade.at()));
    }
  }

  private static String tradeRow(String option, String qty, String paid, String at) {
    return "%s|%s|%s|%s"
        .formatted(
            padRight(option, OPTION_WIDTH),
            padLeft(qty, QTY_WIDTH),
            padLeft(paid, PAID_WIDTH),
            padRight(at, AT_WIDTH));
  }
}
