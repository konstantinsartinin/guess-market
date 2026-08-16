package market.guess.ui.console.command;

import java.nio.file.Path;
import market.guess.api.CatalogContext;
import market.guess.ui.console.io.InputProcessor;

public final class LoadMarketStateMenuCommand implements MenuCommand {
  private final CatalogContext catalog;
  private final InputProcessor io;

  public LoadMarketStateMenuCommand(CatalogContext catalog, InputProcessor io) {
    super();
    this.catalog = catalog;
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
    var result = catalog.restoreState(Path.of(path));

    if (result.isSuccess()) {
      io.println("Restored %d event(s) from %s.".formatted(result.getData().eventsLoaded(), path));
    }
  }
}
