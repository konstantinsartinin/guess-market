package market.guess.ui.console.command;

import market.guess.api.CommissionTiming;
import market.guess.api.GuessMarketContext;
import market.guess.ui.console.io.InputProcessor;

public final class ListEventsMenuCommand implements MenuCommand {
  private final GuessMarketContext context;
  private final InputProcessor io;

  public ListEventsMenuCommand(GuessMarketContext context, InputProcessor io) {
    super();
    this.context = context;
    this.io = io;
  }

  @Override
  public int getIndex() {
    return 2;
  }

  @Override
  public String getName() {
    return "List events";
  }

  @Override
  public boolean allowed() {
    return !context.listEvents().isEmpty();
  }

  @Override
  public void execute() {
    var events = context.listEvents();

    for (var event : events) {
      io.newLine();
      io.println("    %s".formatted(event.name()));
      io.println("        %s".formatted(event.description()));
      io.println(
          "        Commission: %d%% (%s)"
              .formatted(event.commissionPercent(), timing(event.commissionTiming())));
      io.println("        Options:    " + String.join(" | ", event.optionNames()));
      io.println("        Status:     " + event.status());
    }
  }

  private static String timing(CommissionTiming timing) {
    return timing == CommissionTiming.ON_CLOSE ? "charged on close" : "charged on purchase";
  }
}
