package market.guess.ui.console;

import java.util.List;
import market.guess.ui.console.command.MenuCommand;
import market.guess.ui.console.io.InputProcessor;
import market.guess.ui.console.io.OutputProvider;
import org.picocontainer.Startable;

public final class Menu implements Startable {
  private final OutputProvider out;
  private final InputProcessor in;
  private final List<MenuCommand> commands;

  public Menu(List<MenuCommand> commands, OutputProvider out, InputProcessor in) {
    this.commands = commands;
    this.out = out;
    this.in = in;
  }

  @Override
  public void start() {
    var max = commands.stream().mapToInt(MenuCommand::getIndex).max().orElse(0);
    out.splashScreen();
    while (true) {
      printMenu();

      var selection = in.readInt("Choose a command: ", 1, max);
      var commandOptional = commands.stream().filter(c -> c.getIndex() == selection).findFirst();

      if (commandOptional.isEmpty()) {
        out.println("There is no command %d.".formatted(selection));
        continue;
      }
      var command = commandOptional.get();

      command.execute();

      if (command.isExit()) return;
    }
  }

  @Override
  public void stop() {
    // Do nothing.
  }

  private void printMenu() {
    out.newLine();
    for (var command : commands) {
      out.println("    [%d]->> %s".formatted(command.getIndex(), command.getName()));
    }
  }
}
