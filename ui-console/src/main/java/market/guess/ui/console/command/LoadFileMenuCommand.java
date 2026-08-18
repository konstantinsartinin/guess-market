package market.guess.ui.console.command;

import java.nio.file.Path;
import market.guess.api.CatalogContext;
import market.guess.ui.console.io.InputProcessor;

public final class LoadFileMenuCommand implements MenuCommand {
  private final CatalogContext catalog;
  private final InputProcessor io;

  public LoadFileMenuCommand(CatalogContext catalog, InputProcessor io) {
    this.catalog = catalog;
    this.io = io;
  }

  @Override
  public int getIndex() {
    return 1;
  }

  @Override
  public String getName() {
    return "Load events from file";
  }

  @Override
  public void execute() {
    var path = io.readPath("Pleae enter the full file path to the XML file: ");
    var result = catalog.loadEvents(Path.of(path));

    if (result.isSuccess()) {
      io.println(
          "Loaded %d event(s) from %s."
              .formatted(result.getData().eventsLoaded(), result.getData().source()));
      return;
    }

    io.println("The file was not loaded, %s ".formatted(result.getDetails()));
  }
}
