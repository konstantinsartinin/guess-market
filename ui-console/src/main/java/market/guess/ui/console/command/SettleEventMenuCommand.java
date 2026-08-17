package market.guess.ui.console.command;

import market.guess.api.CatalogContext;
import market.guess.api.GuessMarketContext;
import market.guess.model.event.EventStatus;
import market.guess.ui.console.io.InputProcessor;

public final class SettleEventMenuCommand implements MenuCommand {
  private final GuessMarketContext context;
  private final CatalogContext catalog;
  private final InputProcessor io;

  public SettleEventMenuCommand(
      GuessMarketContext context, CatalogContext catalog, InputProcessor io) {
    this.context = context;
    this.catalog = catalog;
    this.io = io;
  }

  @Override
  public int getIndex() {
    return 5;
  }

  @Override
  public String getName() {
    return "Settle an event";
  }

  @Override
  public void execute() {
    var result = catalog.getAllEvents();

    if (!result.isSuccess()) {
      io.println("Failed to list events");
      return;
    }

    var events = result.getData();
    var active = events.stream().filter(event -> event.status() == EventStatus.ACTIVE).toList();

    if (active.isEmpty()) {
      io.println("There are currently no active events to settle.");
      return;
    }

    var pick = io.readSelect("Pick an event: ", active, event -> "%s".formatted(event.name()));

    var result2 = catalog.getEvent(pick.key());
    var event = result2.getData();
    if (event == null) {
      io.println("That event is no longer available.");
      return;
    }

    io.printState(event.state());

    var winner =
        io.readSelect("Which option won? ", event.state().markets(), o -> "%s".formatted(o.name()));

    var settleResult = context.settleEvent("Tester", event.summary().key(), winner.key());
    if (settleResult.isSuccess()) {
      io.newLine();
      io.println("Settled. Winning option: %s".formatted(settleResult.getData().winningOption()));
      return;
    }
    io.newLine();
    io.println("Settlement failed: %s".formatted(settleResult.getMessage()));
  }
}
