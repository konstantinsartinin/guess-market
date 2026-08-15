package market.guess.ui.console.command;

import java.nio.file.Path;
import market.guess.api.GuessMarketContext;
import market.guess.ui.console.io.InputProcessor;

public final class SaveMarketStateMenuCommand implements MenuCommand {
  private final GuessMarketContext context;
  private final InputProcessor io;

  public SaveMarketStateMenuCommand(GuessMarketContext context, InputProcessor io) {
    super();
    this.context = context;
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
  public boolean allowed() {
    // TODO Auto-generated method stub
    throw new UnsupportedOperationException("Unimplemented method 'allowed'");
  }

  @Override
  public void execute() {
    var path = io.readPath("Save to: ");

    try {
      context.saveState(Path.of(path));
      io.println("Saved current state to %s.".formatted(path));
    } catch (Exception e) {
      io.println("Failed to save: %s".formatted(e.getMessage()));
    }
  }
}
