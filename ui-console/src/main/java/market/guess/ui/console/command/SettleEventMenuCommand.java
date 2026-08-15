package market.guess.ui.console.command;

import market.guess.api.GuessMarketContext;
import market.guess.ui.console.io.InputProcessor;

public final class SettleEventMenuCommand implements MenuCommand {
  private final GuessMarketContext context;
  private final InputProcessor io;

  public SettleEventMenuCommand(GuessMarketContext context, InputProcessor io) {
    this.context = context;
    this.io = io;
  }

  @Override
  public int getIndex() {
    return 5;
  }

  @Override
  public String getName() {
    return "Settle an event";
  }

  @Override
  public boolean allowed() {
    // TODO Auto-generated method stub
    throw new UnsupportedOperationException("Unimplemented method 'allowed'");
  }

  @Override
  public void execute() {
    // TODO Auto-generated method stub
    throw new UnsupportedOperationException("Unimplemented method 'execute'");
  }
}
