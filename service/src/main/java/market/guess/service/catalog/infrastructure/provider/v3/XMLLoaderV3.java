package market.guess.service.catalog.infrastructure.provider.v3;

import jakarta.xml.bind.JAXBContext;
import jakarta.xml.bind.JAXBException;
import java.io.InputStream;
import java.util.ArrayList;
import javax.xml.stream.XMLInputFactory;
import javax.xml.stream.XMLStreamException;
import market.guess.api.LoadResult;
import market.guess.api.Result;
import market.guess.service.catalog.infrastructure.mapper.v3.EventMapperV3;
import market.guess.service.catalog.infrastructure.provider.Loader;
import market.guess.service.catalog.infrastructure.repository.EventRepository;
import market.guess.service.catalog.model.v3.GMEvent;
import market.guess.service.catalog.model.v3.GuessMarket;

public final class XMLLoaderV3 implements Loader {
  private final JAXBContext contextV3;
  private final XMLInputFactory xmlInput;
  private final EventRepository eventRepository;
  private final EventMapperV3 mapperV3;
  private final XMLValidatorV3 validatorV3;

  public XMLLoaderV3(
      EventRepository eventRepository, EventMapperV3 mapperV3, XMLValidatorV3 validatorV3) {
    this.eventRepository = eventRepository;
    this.mapperV3 = mapperV3;
    this.validatorV3 = validatorV3;
    try {
      this.contextV3 = JAXBContext.newInstance(GuessMarket.class);
    } catch (JAXBException e) {
      throw new IllegalStateException("Failed to initialize JAXB context: " + e.getMessage(), e);
    }
    this.xmlInput = XMLInputFactory.newFactory();
    xmlInput.setProperty(XMLInputFactory.SUPPORT_DTD, false);
    xmlInput.setProperty(XMLInputFactory.IS_SUPPORTING_EXTERNAL_ENTITIES, false);
  }

  @Override
  public synchronized Result<LoadResult> load(InputStream in, String source, String uploader) {
    if (in == null) {
      return Result.error("INVALID_INPUT", "No file content was provided.");
    }
    if (uploader == null || uploader.isBlank()) {
      return Result.error("INVALID_UPLOADER", "An upload must come from a logged-in user.");
    }

    GuessMarket seed;
    try {
      var reader = xmlInput.createXMLStreamReader(in);
      try {
        seed = (GuessMarket) contextV3.createUnmarshaller().unmarshal(reader);
      } finally {
        reader.close();
      }
    } catch (JAXBException e) {
      var cause =
          e.getLinkedException() != null ? e.getLinkedException().getMessage() : e.getMessage();
      return Result.error(
          "XML_PARSE_ERROR",
          "The XML file is malformed or invalid: " + (cause != null ? cause : e.getMessage()));
    } catch (XMLStreamException e) {
      return Result.error("XML_PARSE_ERROR", "The XML file is malformed: " + e.getMessage());
    }

    var validation = validatorV3.validate(seed, eventRepository);
    if (!validation.isSuccess()) {
      return Result.error(validation.getMessage(), validation.getDetails());
    }

    var nextId = eventRepository.getAll().size() + 1;
    var mapped = new ArrayList<market.guess.service.domain.Event>();
    for (GMEvent e : seed.getGMEvents().getGMEvent()) {
      mapped.add(mapperV3.toDomain(e, nextId++, uploader.trim()));
    }
    mapped.forEach(eventRepository::add);

    return Result.ok(new LoadResult(source, mapped.size()));
  }
}
