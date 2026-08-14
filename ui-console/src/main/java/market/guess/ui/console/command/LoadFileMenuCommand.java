package market.guess.ui.console.command;

import java.nio.file.Path;
import market.guess.api.GuessMarketContext;
import market.guess.ui.console.io.InputProcessor;
import market.guess.ui.console.io.OutputProvider;

public final class LoadFileMenuCommand implements MenuCommand {
  private final GuessMarketContext context;
  private final OutputProvider out;
  private final InputProcessor in;

  public LoadFileMenuCommand(GuessMarketContext context, InputProcessor in, OutputProvider out) {
    this.context = context;
    this.out = out;
    this.in = in;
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
    var path = in.readPath("Pleae enter the full file path to the XML file: ");
    var result = context.loadEvents(Path.of(path));

    if (result.success()) {
      out.println("Loaded %d event(s) from %s.".formatted(result.eventsLoaded(), result.source()));
      return;
    }

    out.println(
        "The file was not loaded. %d problem(s) were found: ".formatted(result.issues().size()));
    for (var issue : result.issues()) {
      out.println("    - %s: %s".formatted(issue.location(), issue.humanizedMessage()));
    }
  }
}
