package market.guess.service.infrastructure.provider.v1;

import jakarta.xml.bind.JAXBContext;
import jakarta.xml.bind.JAXBException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import market.guess.api.LoadResultDTO;
import market.guess.service.domain.BigDecimalOptions;
import market.guess.service.domain.Event;
import market.guess.service.infrastructure.mapper.Mapper;
import market.guess.service.infrastructure.provider.Loader;
import market.guess.service.model.v1.GMEvent;
import market.guess.service.model.v1.GuessMarket;
import market.guess.service.repository.EventRepository;
import market.guess.service.repository.UserRepository;

public final class XMLLoader implements Loader {
  private final JAXBContext context;

  private final EventRepository eventRepository;
  private final UserRepository userRepository;
  private final Mapper<GMEvent, Event> mapper;

  public XMLLoader(
      EventRepository eventRepository,
      UserRepository userRepository,
      Mapper<GMEvent, Event> mapper) {
    super();
    this.eventRepository = eventRepository;
    this.userRepository = userRepository;
    this.mapper = mapper;
    try {
      context = JAXBContext.newInstance(GuessMarket.class);
    } catch (JAXBException e) {
      throw new IllegalStateException();
    }
  }

  @Override
  public LoadResultDTO load(Path path) {

    try (var stream = Files.newInputStream(path)) {

      var doc = (GuessMarket) context.createUnmarshaller().unmarshal(stream);

      for (var event : doc.getGMEvents().getGMEvent()) {
        eventRepository.addEvent(mapper.toDomain(event));
      }

      userRepository.addUser("Tester", BigDecimalOptions.toMoney(9_999_999));

      return LoadResultDTO.success("udk", 1);
    } catch (Exception e) {

    }

    return LoadResultDTO.failure(path.toFile().getName(), List.of());
  }
}
