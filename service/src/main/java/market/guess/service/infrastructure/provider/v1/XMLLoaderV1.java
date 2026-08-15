package market.guess.service.infrastructure.provider.v1;

import jakarta.xml.bind.JAXBContext;
import jakarta.xml.bind.JAXBException;
import java.nio.file.Files;
import java.nio.file.Path;
import market.guess.api.LoadResultDTO;
import market.guess.service.domain.User;
import market.guess.service.infrastructure.mapper.v1.EventMapperV1;
import market.guess.service.infrastructure.provider.LoadValidator;
import market.guess.service.infrastructure.provider.Loader;
import market.guess.service.infrastructure.repository.EventRepository;
import market.guess.service.infrastructure.repository.UserRepository;
import market.guess.service.model.v1.GuessMarket;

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
  public LoadResultDTO load(Path path) {
    var validator = new LoadValidator();
    if (path.getFileName() == null
        || !path.getFileName().toString().toLowerCase().endsWith(".xml")) {
      validator.append("NOT_XML", "The file must be an XML.", path.toString());
    }

    try (var stream = Files.newInputStream(path)) {

      var doc = (GuessMarket) context.createUnmarshaller().unmarshal(stream);

      for (var event : doc.getGMEvents().getGMEvent()) {
        eventRepository.add(mapper.toDomain(event));
      }

      userRepository.add(new User("Tester", 9_999_999));

      return LoadResultDTO.success(path.toString(), eventRepository.getAll().size());
    } catch (Exception e) {
      validator.append("UNREADABLE", "The file could not be read.", path.toString());
    }

    return LoadResultDTO.failure(path.toString(), validator.getIssues());
  }
}
