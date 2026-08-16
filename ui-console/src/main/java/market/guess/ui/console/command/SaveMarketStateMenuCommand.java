package market.guess.ui.console.command;

import java.nio.file.Path;
import market.guess.api.CatalogContext;
import market.guess.ui.console.io.InputProcessor;

public final class SaveMarketStateMenuCommand implements MenuCommand {
  private final CatalogContext catalog;
  private final InputProcessor io;

  public SaveMarketStateMenuCommand(CatalogContext catalog, InputProcessor io) {
    super();
    this.catalog = catalog;
    this.io = io;
  }

  @Override
  public int getIndex() {
    return 7;
  }

  @Override
  public String getName() {
    return "Save current state";
  }

  @Override
  public void execute() {
    var path = io.readPath("Save to: ");

    try {
      catalog.saveState(Path.of(path));
      io.println("Saved current state to %s.".formatted(path));
    } catch (Exception e) {
      io.println("Failed to save: %s".formatted(e.getMessage()));
    }
  }
}
