package market.guess.ui.console.io;

public interface OutputProvider {
  void print(Object object);

  void newLine();

  void splashScreen();

  void println(Object object);
}
