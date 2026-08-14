package market.guess.ui.console;

import java.util.List;
import market.guess.ui.console.command.MenuCommand;
import org.picocontainer.Startable;

public final class Menu implements Startable {
  private final OutputProvider out;
  private final InputProvider in;
  private final List<MenuCommand> commands;

  public Menu(
      List<MenuCommand> commands, OutputProvider outputProvider, InputProvider inputProvider) {
    this.commands = commands;
    this.out = outputProvider;
    this.in = inputProvider;
  }

  @Override
  public void start() {
    printMenu();
  }

  @Override
  public void stop() {
    // Do nothing.
  }

  private void printMenu() {
    out.newLine();
    for (var command : commands) {
      out.println("    %d -- %s".formatted(command.getIndex(), command.getName()));
    }
  }
}
