package market.guess.ui.console.command;

import java.nio.file.Path;
import market.guess.api.GuessMarketContext;
import market.guess.ui.console.io.InputProcessor;

public final class LoadMarketStateMenuCommand implements MenuCommand {
  private final GuessMarketContext context;
  private final InputProcessor io;

  public LoadMarketStateMenuCommand(GuessMarketContext context, InputProcessor io) {
    super();
    this.context = context;
    this.io = io;
  }

  @Override
  public int getIndex() {
    return 8;
  }

  @Override
  public String getName() {
    return "Load market state";
  }

  @Override
  public void execute() {
    var path = io.readPath("Which state file to load? ");
    var result = context.restoreState(Path.of(path));

    if (result.isSuccess()) {
      io.println("Restored %d event(s) from %s.".formatted(result.getData().eventsLoaded(), path));
    }
  }
}
