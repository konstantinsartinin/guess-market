package market.guess.ui.console;

import org.picocontainer.DefaultPicoContainer;
import org.picocontainer.behaviors.Caching;

public class App {
  public static void main() {
    var pico = new DefaultPicoContainer(new Caching());

    pico.addComponent(ConsoleInputProviderFactory.class);
    pico.addComponent(ConsoleOutputProviderFactory.class);
    pico.addComponent(Menu.class);

    pico.start();
    // var context = new LocalGuessMarketContext();
    // var factory = new ConsoleInputProviderFactory();
    // var oFactory = new ConsoleOutputProviderFactory();
    //
    // context.LoadAsync();
    // printMenu(oFactory.create());
    //
    // try (var provider = factory.create()) {
    //   var input = provider.nextInt();
    //   while (input != 0) {
    //     input = provider.nextInt();
    //   }
    // } catch (Exception ex) {
    //   ex.printStackTrace();
    //
  }
}
