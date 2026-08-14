package market.guess.ui.console.command;

import market.guess.api.GuessMarketContext;
import market.guess.ui.console.OutputProvider;

public final class LoadFileMenuCommand implements MenuCommand {
  private final GuessMarketContext context;
  private final OutputProvider out;

  public LoadFileMenuCommand(GuessMarketContext context, OutputProvider out) {
    this.context = context;
    this.out = out;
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
    // TODO Auto-generated method stub
    throw new UnsupportedOperationException("Unimplemented method 'execute'");
  }
}
