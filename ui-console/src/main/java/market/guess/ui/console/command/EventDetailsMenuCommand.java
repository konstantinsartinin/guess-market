package market.guess.ui.console.command;

import market.guess.api.CatalogContext;
import market.guess.model.event.EventStatus;
import market.guess.ui.console.io.InputProcessor;

public final class EventDetailsMenuCommand implements MenuCommand {
  private final CatalogContext catalog;
  private final InputProcessor io;

  public EventDetailsMenuCommand(CatalogContext catalog, InputProcessor io) {
    super();
    this.catalog = catalog;
    this.io = io;
  }

  @Override
  public int getIndex() {
    return 3;
  }

  @Override
  public String getName() {
    return "Show event details";
  }

  @Override
  public void execute() {
    var result = catalog.getAllEvents();

    if (!result.isSuccess()) {
      io.println("Failed to list events");
      return;
    }

    var events = result.getData();
    var viewable = events.stream().filter(event -> event.status() != EventStatus.DRAFT).toList();

    if (viewable.isEmpty()) {
      io.println("There are currently no events to show.");
      return;
    }

    var pick = io.readSelect("Pick an event: ", viewable, event -> "%s".formatted(event.name()));

    var result2 = catalog.getEvent(pick.key());
    var event = result2.getData();
    if (event == null) {
      io.println("That event is no longer available.");
      return;
    }

    io.printState(event.state());
    io.printHistory(event.history());

    if (!event.settledMarket().isBlank()) {
      io.println("Winning market: %s".formatted(event.settledMarket()));
    }
  }
}
