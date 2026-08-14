package market.guess.ui.console.io;

public final class InputProcessor {
  private final OutputProvider out;
  private final InputProvider in;

  public InputProcessor(InputProvider in, OutputProvider out) {
    super();
    this.in = in;
    this.out = out;
  }

  public String readLine(String prompt) {
    out.print(prompt);
    var line = in.nextLine();

    return line.trim();
  }

  public int readInt(String prompt, int min, int max) {
    while (true) {
      var raw = in.nextLine();
      if (raw.isBlank()) {
        out.println("Please enter a number between %d and %d.".formatted(min, max));
        continue;
      }
      try {
        var value = Integer.parseInt(raw);

        if (value > max || value < min) {
          out.println(
              "%d is out of range, please enter a number between %d and %d."
                  .formatted(value, min, max));
          continue;
        }
        return value;
      } catch (NumberFormatException e) {
        out.println(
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
        out.println("Please enter a file path.");
        continue;
      }

      return raw;
    }
  }
}
