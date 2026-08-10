package market.guess.ui.console;

import market.guess.OutputProvider;
import market.guess.OutputProviderFactory;
import org.picocontainer.Startable;

public class Menu implements Startable {
  private final OutputProvider outputProvider;

  public Menu(OutputProviderFactory factory) {
    this.outputProvider = factory.create();
  }

  @Override
  public void start() {
    printMenu(outputProvider);
  }

  @Override
  public void stop() {
    // TODO Auto-generated method stub
    throw new UnsupportedOperationException("Unimplemented method 'stop'");
  }

  private static void printMenu(OutputProvider provider) {
    provider.println("[1] Load Marketplace");
    provider.println("[2] Save Marketplace");
    provider.println("[3] Show All Events");
    provider.println("[4] Event Info");
    provider.println("[5] Participate In Event");
    provider.println("[6] Close Event");
    provider.println("[7] Exit");
  }
}
