package market.guess.service.catalog.infrastructure.provider.v1;

import jakarta.xml.bind.JAXBContext;
import jakarta.xml.bind.JAXBException;
import java.nio.file.Files;
import java.nio.file.Path;
import market.guess.api.CatalogContext;
import market.guess.api.LoadResult;
import market.guess.api.Result;
import market.guess.service.catalog.infrastructure.mapper.v1.EventMapperV1;
import market.guess.service.catalog.infrastructure.provider.Loader;
import market.guess.service.catalog.infrastructure.repository.EventRepository;
import market.guess.service.catalog.infrastructure.repository.UserRepository;
import market.guess.service.catalog.model.v1.GuessMarket;
import market.guess.service.domain.User;

public final class XMLLoaderV1 implements Loader {
  private final JAXBContext context;

  private final EventRepository eventRepository;
  private final UserRepository userRepository;
  private final EventMapperV1 mapper;

  public XMLLoaderV1(
      EventRepository eventRepository, UserRepository userRepository, EventMapperV1 mapper) {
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
  public Result<LoadResult> load(Path path) {
    if (path.getFileName() == null
        || !path.getFileName().toString().toLowerCase().endsWith(".xml")) {
      return Result.error("NOT_XML", "The file must be an XML.");
    }

    try (var stream = Files.newInputStream(path)) {
      var doc = (GuessMarket) context.createUnmarshaller().unmarshal(stream);
      for (var event : doc.getGMEvents().getGMEvent()) {
        eventRepository.add(mapper.toDomain(event));
      }

      userRepository.add(new User("Tester", 9_999_999));

      return Result.ok(new LoadResult(path.toString(), eventRepository.getAll().size()));
    } catch (Exception e) {
      return Result.error("UNREADABLE", "The file could not be read.");
    }
  }

  @Override
  public Result<LoadResult> seed(CatalogContext context) {
    // TODO Auto-generated method stub
    throw new UnsupportedOperationException("Unimplemented method 'seed'");
  }
}
