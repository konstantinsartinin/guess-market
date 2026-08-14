package market.guess.ui.console.command;

import java.nio.file.Path;
import market.guess.api.GuessMarketContext;
import market.guess.ui.console.io.InputProcessor;

public final class LoadFileMenuCommand implements MenuCommand {
  private final GuessMarketContext context;
  private final InputProcessor io;

  public LoadFileMenuCommand(GuessMarketContext context, InputProcessor io) {
    this.context = context;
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
  public boolean allowed() {
    return true;
  }

  @Override
  public void execute() {
    var path = io.readPath("Pleae enter the full file path to the XML file: ");
    var result = context.loadEvents(Path.of(path));

    if (result.success()) {
      io.println("Loaded %d event(s) from %s.".formatted(result.eventsLoaded(), result.source()));
      return;
    }

    io.println(
        "The file was not loaded. %d problem(s) were found: ".formatted(result.issues().size()));
    for (var issue : result.issues()) {
      io.println("    - %s: %s".formatted(issue.location(), issue.humanizedMessage()));
    }
  }
}
