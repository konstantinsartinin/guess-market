package market.guess.ui.console.command;

import market.guess.api.CommissionTiming;
import market.guess.api.GuessMarketContext;
import market.guess.ui.console.io.OutputProvider;

public final class ListEventsMenuCommand implements MenuCommand {
  private final GuessMarketContext context;
  private final OutputProvider out;

  public ListEventsMenuCommand(GuessMarketContext context, OutputProvider out) {
    super();
    this.context = context;
    this.out = out;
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
      out.newLine();
      out.println("    %s".formatted(event.name()));
      out.println("        %s".formatted(event.description()));
      out.println(
          "        Commission: %d%% (%s)"
              .formatted(event.commissionPercent(), timing(event.commissionTiming())));
      out.println("        Options:    " + String.join(" | ", event.optionNames()));
      out.println("        Status:     " + event.status());
    }
  }

  private static String timing(CommissionTiming timing) {
    return timing == CommissionTiming.ON_CLOSE ? "charged on close" : "charged on purchase";
  }
}
