package market.guess.service.catalog.infrastructure.provider.v2;

import jakarta.xml.bind.JAXBContext;
import jakarta.xml.bind.JAXBException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import market.guess.api.LoadResult;
import market.guess.api.Result;
import market.guess.service.catalog.infrastructure.mapper.v2.EventMapperV2;
import market.guess.service.catalog.infrastructure.provider.Loader;
import market.guess.service.catalog.infrastructure.repository.EventRepository;
import market.guess.service.catalog.infrastructure.repository.UserRepository;
import market.guess.service.catalog.model.v2.Event;
import market.guess.service.catalog.model.v2.GMEvent;
import market.guess.service.catalog.model.v2.GMUser;
import market.guess.service.catalog.model.v2.GuessMarket;
import market.guess.service.domain.User;

public final class XMLLoaderV2 implements Loader {
  private final JAXBContext contextV2;
  private final EventRepository eventRepository;
  private final UserRepository userRepository;
  private final EventMapperV2 mapperV2;
  private final XMLValidatorV2 validatorV2;

  public XMLLoaderV2(
      EventRepository eventRepository,
      UserRepository userRepository,
      EventMapperV2 mapperV2,
      XMLValidatorV2 validatorV2) {
    this.eventRepository = eventRepository;
    this.userRepository = userRepository;
    this.mapperV2 = mapperV2;
    this.validatorV2 = validatorV2;
    try {
      this.contextV2 = JAXBContext.newInstance(GuessMarket.class);
    } catch (JAXBException e) {
      throw new IllegalStateException("Failed to initialize JAXB context: " + e.getMessage(), e);
    }
  }

  @Override
  public Result<LoadResult> load(InputStream stream, String source, String owner) {
    try {
      var seed = (GuessMarket) contextV2.createUnmarshaller().unmarshal(stream);

      var validation = validatorV2.validate(seed);
      if (!validation.isSuccess()) {
        return Result.error(validation.getMessage(), validation.getDetails());
      }

      // Map market makers
      Map<Integer, String> mmByEventId = new HashMap<>();
      for (GMUser u : seed.getGMUsers().getGMUser()) {
        if (u.getGMMarketMaker() != null && u.getGMMarketMaker().getEvent() != null) {
          for (Event mmEvent : u.getGMMarketMaker().getEvent()) {
            mmByEventId.put(mmEvent.getId(), u.getName());
          }
        }
      }

      var domainEvents = new ArrayList<market.guess.service.domain.Event>();
      for (GMEvent e : seed.getGMEvents().getGMEvent()) {
        String mm = mmByEventId.getOrDefault(e.getId(), "");
        domainEvents.add(mapperV2.toDomain(e, mm));
      }

      var domainUsers = new ArrayList<User>();
      for (GMUser u : seed.getGMUsers().getGMUser()) {
        domainUsers.add(new User(u.getName(), new BigDecimal(u.getInitialCash())));
      }

      // Ingestion succeeds atomically: update repositories
      eventRepository.clear();
      userRepository.clear();

      for (var u : domainUsers) {
        userRepository.add(u);
      }

      for (var e : domainEvents) {
        eventRepository.add(e);
      }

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
