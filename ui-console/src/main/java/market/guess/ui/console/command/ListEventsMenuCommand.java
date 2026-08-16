package market.guess.ui.console.command;

import market.guess.api.CatalogContext;
import market.guess.api.CommissionTiming;
import market.guess.ui.console.io.InputProcessor;

public final class ListEventsMenuCommand implements MenuCommand {
  private final CatalogContext catalog;
  private final InputProcessor io;

  public ListEventsMenuCommand(CatalogContext catalog, InputProcessor io) {
    super();
    this.catalog = catalog;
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
  public void execute() {
    var result = catalog.getAllEvents();

    if (!result.isSuccess()) {
      io.println("Failed to list events due to %s.".formatted(result.getMessage()));
      return;
    }
    var events = result.getData();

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
