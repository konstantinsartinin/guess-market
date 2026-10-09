package market.guess.service.catalog.infrastructure.provider.v1;

import jakarta.xml.bind.JAXBContext;
import jakarta.xml.bind.JAXBException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.util.ArrayList;
import market.guess.api.LoadResult;
import market.guess.api.Result;
import market.guess.service.catalog.infrastructure.mapper.v1.EventMapperV1;
import market.guess.service.catalog.infrastructure.provider.Loader;
import market.guess.service.catalog.infrastructure.repository.EventRepository;
import market.guess.service.catalog.infrastructure.repository.UserRepository;
import market.guess.service.catalog.model.v1.GuessMarket;
import market.guess.service.domain.Event;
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
      throw new IllegalStateException("Failed to initialize JAXB context: " + e.getMessage(), e);
    }
  }

  @Override
  public Result<LoadResult> load(InputStream stream, String source, String owner) {
    try {
      var seed = (GuessMarket) context.createUnmarshaller().unmarshal(stream);

      var validation = validator.validate(seed);

      if (!validation.isSuccess()) {
        return Result.error(validation.getMessage(), validation.getDetails());
      }

      var domainEvents = new ArrayList<Event>();
      for (var event : seed.getGMEvents().getGMEvent()) {
        domainEvents.add(mapper.toDomain(event));
      }

      eventRepository.clear();
      userRepository.clear();

      for (var domainEvent : domainEvents) {
        eventRepository.add(domainEvent);
      }

      userRepository.add(new User("Tester", new BigDecimal("500.00")));

      return Result.ok(new LoadResult(source, eventRepository.getAll().size()));
    } catch (JAXBException e) {
      var cause =
          e.getLinkedException() != null ? e.getLinkedException().getMessage() : e.getMessage();
      return Result.error(
          "XML_PARSE_ERROR",
          "The XML file is malformed or invalid: " + (cause != null ? cause : e.getMessage()));
    } catch (Exception e) {
      return Result.error("UNREADABLE", "The file could not be read: " + e.getMessage());
    }
  }
}
