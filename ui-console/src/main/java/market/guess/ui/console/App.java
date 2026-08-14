package market.guess.ui.console;

import market.guess.api.GuessMarketContext;
import market.guess.service.LocalGuessMarketContext;
import market.guess.service.TradingOperation;
import market.guess.service.TradingOperationImpl;
import market.guess.service.infrastructure.mapper.v1.EventMapperV1;
import market.guess.service.infrastructure.provider.Loader;
import market.guess.service.infrastructure.provider.v1.XMLLoaderV1;
import market.guess.service.repository.EventRepository;
import market.guess.service.repository.InMemoryEventRepository;
import market.guess.service.repository.InMemoryUserRepository;
import market.guess.service.repository.UserRepository;
import market.guess.ui.console.command.ExitMenuCommand;
import market.guess.ui.console.command.ListEventsMenuCommand;
import market.guess.ui.console.command.LoadFileMenuCommand;
import market.guess.ui.console.io.ConsoleInputProvider;
import market.guess.ui.console.io.ConsoleOutputProvider;
import market.guess.ui.console.io.InputProcessor;
import market.guess.ui.console.io.InputProvider;
import market.guess.ui.console.io.OutputProvider;
import org.picocontainer.DefaultPicoContainer;
import org.picocontainer.behaviors.Caching;

public class App {
  public static void main() {
    var pico = new DefaultPicoContainer(new Caching());

    pico.addComponent(EventRepository.class, InMemoryEventRepository.class);
    pico.addComponent(UserRepository.class, InMemoryUserRepository.class);

    pico.addComponent(TradingOperation.class, TradingOperationImpl.class);
    pico.addComponent(EventMapperV1.class);
    pico.addComponent(Loader.class, XMLLoaderV1.class);
    pico.addComponent(GuessMarketContext.class, LocalGuessMarketContext.class);

    pico.addComponent(LoadFileMenuCommand.class);
    pico.addComponent(ListEventsMenuCommand.class);
    pico.addComponent(ExitMenuCommand.class);

    pico.addComponent(InputProvider.class, ConsoleInputProvider.class);
    pico.addComponent(OutputProvider.class, ConsoleOutputProvider.class);
    pico.addComponent(InputProcessor.class);
    pico.addComponent(Menu.class);

    pico.start();
  }
}
