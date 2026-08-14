package market.guess.ui.console.io;

public interface InputProvider extends AutoCloseable {
  String nextLine();
}
