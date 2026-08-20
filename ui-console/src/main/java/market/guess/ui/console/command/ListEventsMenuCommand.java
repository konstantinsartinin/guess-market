package market.guess.ui.console.command;

import market.guess.api.CatalogContext;
import market.guess.model.event.CommissionTiming;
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
      io.println("Failed to list events: %s.".formatted(result.getMessage()));
      return;
    }
    var events = result.getData();

    if (events.isEmpty()) {
      io.println("No events are currently loaded. Please load a valid XML file first.");
      return;
    }

    for (var event : events) {
      io.newLine();
      io.println(
          "    [%d] %s (ID: %d)".formatted(event.displayId(), event.name(), event.displayId()));
      io.println("        Description: %s".formatted(event.description()));
      io.println(
          "        Commission:  %d%% (%s)"
              .formatted(event.commissionPercent(), timing(event.commissionTiming())));
      io.println("        Options:     " + String.join(" | ", event.optionNames()));
      io.println("        Status:      " + event.status());
    }
  }

  private static String timing(CommissionTiming timing) {
    return timing == CommissionTiming.ON_CLOSE ? "on-close" : "on-purchase";
  }
}
