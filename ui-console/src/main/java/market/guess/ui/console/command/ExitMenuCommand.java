package market.guess.ui.console.command;

import market.guess.ui.console.io.InputProcessor;

public final class ExitMenuCommand implements MenuCommand {
  private final InputProcessor io;

  public ExitMenuCommand(InputProcessor io) {
    super();
    this.io = io;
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
    io.println("Goodbye.");
  }
}
