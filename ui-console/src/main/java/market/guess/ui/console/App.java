package market.guess.ui.console;

import market.guess.api.GuessMarketContext;
import market.guess.service.LocalGuessMarketContext;
import market.guess.service.TradingOperation;
import market.guess.service.TradingOperationImpl;
import market.guess.service.infrastructure.MarketContext;
import market.guess.service.infrastructure.mapper.v1.EventMapperV1;
import market.guess.service.infrastructure.provider.Loader;
import market.guess.service.infrastructure.provider.v1.XMLLoaderV1;
import market.guess.service.infrastructure.repository.EventRepository;
import market.guess.service.infrastructure.repository.InMemoryEventRepository;
import market.guess.service.infrastructure.repository.InMemoryUserRepository;
import market.guess.service.infrastructure.repository.UserRepository;
import market.guess.ui.console.command.BuyMenuCommand;
import market.guess.ui.console.command.EventDetailsMenuCommand;
import market.guess.ui.console.command.ExitMenuCommand;
import market.guess.ui.console.command.ListEventsMenuCommand;
import market.guess.ui.console.command.LoadFileMenuCommand;
import market.guess.ui.console.command.LoadMarketStateMenuCommand;
import market.guess.ui.console.command.SaveMarketStateMenuCommand;
import market.guess.ui.console.command.SettleEventMenuCommand;
import market.guess.ui.console.io.InputProcessor;
import org.picocontainer.DefaultPicoContainer;
import org.picocontainer.behaviors.Caching;

public class App {
  public static void main() {
    var pico = new DefaultPicoContainer(new Caching());

    pico.addComponent(EventRepository.class, InMemoryEventRepository.class);
    pico.addComponent(UserRepository.class, InMemoryUserRepository.class);
    pico.addComponent(MarketContext.class);
    pico.addComponent(TradingOperation.class, TradingOperationImpl.class);
    pico.addComponent(EventMapperV1.class);
    pico.addComponent(Loader.class, XMLLoaderV1.class);
    pico.addComponent(GuessMarketContext.class, LocalGuessMarketContext.class);

    pico.addComponent(LoadFileMenuCommand.class);
    pico.addComponent(ListEventsMenuCommand.class);
    pico.addComponent(ExitMenuCommand.class);
    pico.addComponent(BuyMenuCommand.class);
    pico.addComponent(SettleEventMenuCommand.class);
    pico.addComponent(EventDetailsMenuCommand.class);
    pico.addComponent(LoadMarketStateMenuCommand.class);
    pico.addComponent(SaveMarketStateMenuCommand.class);

    pico.addComponent(InputProcessor.class);
    pico.addComponent(Menu.class);

    pico.start();
  }
}
