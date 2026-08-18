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
  private final XMLValidatorV1 validator;

  public XMLLoaderV1(
      EventRepository eventRepository,
      UserRepository userRepository,
      EventMapperV1 mapper,
      XMLValidatorV1 validator) {
    super();
    this.eventRepository = eventRepository;
    this.userRepository = userRepository;
    this.mapper = mapper;
    this.validator = validator;
    try {
      context = JAXBContext.newInstance(GuessMarket.class);
    } catch (JAXBException e) {
      throw new IllegalStateException();
    }
  }

  @Override
  public Result<LoadResult> load(Path path) {
    if (!Files.isRegularFile(path)) {
      return Result.error("FILE_NOT_FOUND", "No such file.");
    }

    if (path.getFileName() == null
        || !path.getFileName().toString().toLowerCase().endsWith(".xml")) {
      return Result.error("NOT_XML", "The file must be an XML.");
    }

    try (var stream = Files.newInputStream(path)) {
      var seed = (GuessMarket) context.createUnmarshaller().unmarshal(stream);

      var validation = validator.validate(seed);

      if (!validation.isSuccess()) {
        return Result.error(validation.getMessage(), validation.getDetails());
      }

      for (var event : seed.getGMEvents().getGMEvent()) {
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
