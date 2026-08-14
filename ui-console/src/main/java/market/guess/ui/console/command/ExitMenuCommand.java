package market.guess.ui.console.command;

import market.guess.ui.console.io.OutputProvider;

public final class ExitMenuCommand implements MenuCommand {
  private final OutputProvider out;

  public ExitMenuCommand(OutputProvider out) {
    super();
    this.out = out;
  }

  @Override
  public int getIndex() {
    return 6;
  }

  @Override
  public String getName() {
    return "Exit";
  }

  @Override
  public boolean allowed() {
    return true;
  }

  @Override
  public boolean isExit() {
    return true;
  }

  @Override
  public void execute() {
    out.println("Goodbye.");
  }
}
