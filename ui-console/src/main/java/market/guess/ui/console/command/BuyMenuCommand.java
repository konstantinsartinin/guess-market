package market.guess.ui.console.command;

import market.guess.api.EventStatus;
import market.guess.api.GuessMarketContext;
import market.guess.exception.GuessMarketException;
import market.guess.ui.console.io.InputProcessor;

public final class BuyMenuCommand implements MenuCommand {
  private final GuessMarketContext context;
  private final InputProcessor io;

  public BuyMenuCommand(GuessMarketContext context, InputProcessor io) {
    super();
    this.context = context;
    this.io = io;
  }

  @Override
  public int getIndex() {
    return 4;
  }

  @Override
  public String getName() {
    return "Buy share(s) in an event";
  }

  @Override
  public boolean allowed() {
    // TODO Auto-generated method stub
    throw new UnsupportedOperationException("Unimplemented method 'allowed'");
  }

  @Override
  public void execute() {
    var active =
        context.listEvents().stream()
            .filter(event -> event.status() == EventStatus.ACTIVE)
            .toList();

    if (active.isEmpty()) {
      io.println("There are currently no active events to trade on.");
      return;
    }

    var pick =
        io.readSelect(
            "Pick an event: ",
            active,
            event -> "[%d] %s".formatted(event.displayId(), event.name()));

    var event = context.getEvent(pick.eventKey());

    if (event == null) {
      io.println("That event is no longer available.");
      return;
    }

    // TODO: print state

    var option =
        io.readSelect(
            "Choose an option: ", event.state().options(), o -> "%s [value %d, %d shares helds]");

    var amount = io.readInt("How many shares? ", 1, Integer.MAX_VALUE);

    try {
      var receipt = context.buyShares("", option.optionKey(), option.optionKey(), amount);
    } catch (GuessMarketException e) {
      io.newLine();
      io.println("Purchase declined: %s".formatted(e.getMessage()));
    }
  }
}
