package market.guess.ui.console.command;

public interface MenuCommand {
  int getIndex();

  String getName();

  boolean allowed();

  void execute();

  default boolean isExit() {
    return false;
  }
}
