package market.guess.service;

import static market.guess.service.Ex3ValidatorTest.lmsr;
import static market.guess.service.Ex3ValidatorTest.market;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import market.guess.model.event.EventStatus;
import market.guess.service.catalog.LocalCatalogContext;
import market.guess.service.catalog.infrastructure.MarketContext;
import market.guess.service.catalog.infrastructure.mapper.v3.EventMapperV3;
import market.guess.service.catalog.infrastructure.provider.v3.XMLLoaderV3;
import market.guess.service.catalog.infrastructure.provider.v3.XMLValidatorV3;
import market.guess.service.catalog.infrastructure.repository.InMemoryEventRepository;
import market.guess.service.catalog.infrastructure.repository.InMemoryUserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class Ex3LoaderTest {
  private InMemoryEventRepository eventRepo;
  private InMemoryUserRepository userRepo;
  private XMLLoaderV3 loader;

  @BeforeEach
  void setUp() {
    eventRepo = new InMemoryEventRepository();
    userRepo = new InMemoryUserRepository();
    loader = new XMLLoaderV3(eventRepo, new EventMapperV3(), new XMLValidatorV3());
  }

  private static InputStream stream(String xml) {
    return new ByteArrayInputStream(xml.getBytes(StandardCharsets.UTF_8));
  }

  @Test
  void uploadsAccumulateAndUploaderBecomesMarketMaker() {
    var first = loader.load(stream(market(lmsr("Rain"), lmsr("Snow"))), "a.xml", "alice");
    assertTrue(first.isSuccess(), first.getDetails());
    assertEquals(2, first.getData().eventsLoaded());

    var second = loader.load(stream(market(lmsr("Hail"))), "b.xml", "bob");
    assertTrue(second.isSuccess(), second.getDetails());
    assertEquals(3, eventRepo.getAll().size());

    var rain = eventRepo.get("rain").orElseThrow();
    assertEquals("Rain", rain.getName());
    assertEquals("alice", rain.getMarketMaker());
    assertEquals(EventStatus.DRAFT, rain.getState());
    assertEquals("bob", eventRepo.get("Hail").orElseThrow().getMarketMaker());
  }

  @Test
  void loadsCourseSampleFilesCumulatively() throws Exception {
    try (var small = Files.newInputStream(Path.of("test-data/ex-3/small.xml"));
        var multiple = Files.newInputStream(Path.of("test-data/ex-3/multiple.xml"))) {
      var first = loader.load(small, "small.xml", "alice");
      assertTrue(first.isSuccess(), first.getDetails());
      var second = loader.load(multiple, "multiple.xml", "bob");
      assertTrue(second.isSuccess(), second.getDetails());
      assertEquals(3, second.getData().eventsLoaded());
    }
    assertEquals(4, eventRepo.getAll().size());
    assertEquals("alice", eventRepo.get("Mujtaba is Dead").orElseThrow().getMarketMaker());
    assertEquals("bob", eventRepo.get("World Cap Winner").orElseThrow().getMarketMaker());

    try (var again = Files.newInputStream(Path.of("test-data/ex-3/small.xml"))) {
      assertEquals("NAME_TAKEN", loader.load(again, "small.xml", "carol").getMessage());
    }
    assertEquals(4, eventRepo.getAll().size());
  }

  @Test
  void pathLoadsThroughTheCatalogHaveNoUploaderAndAreRefused() {
    var catalog =
        new LocalCatalogContext(loader, new MarketContext(eventRepo, userRepo), eventRepo);
    var res = catalog.loadEvents(Path.of("test-data/ex-3/small.xml"));
    assertEquals("INVALID_UPLOADER", res.getMessage());
    assertTrue(eventRepo.getAll().isEmpty());
  }

  @Test
  void collisionRejectsWholeFileAndKeepsMarket() {
    loader.load(stream(market(lmsr("Rain"))), "a.xml", "alice");

    var res = loader.load(stream(market(lmsr("Fog"), lmsr("rain"))), "b.xml", "bob");
    assertFalse(res.isSuccess());
    assertEquals("NAME_TAKEN", res.getMessage());
    assertEquals(1, eventRepo.getAll().size());
    assertTrue(eventRepo.get("Fog").isEmpty());
  }

  @Test
  void rejectsMalformedXmlAndMissingUploader() {
    assertEquals(
        "XML_PARSE_ERROR", loader.load(stream("<Guess-Market>"), "x.xml", "alice").getMessage());
    assertEquals(
        "INVALID_UPLOADER", loader.load(stream(market(lmsr("Rain"))), "x.xml", " ").getMessage());
    assertTrue(eventRepo.getAll().isEmpty());
  }

  @Test
  void refusesDtdsSoExternalEntitiesCannotBeRead() {
    var xxe =
        "<?xml version=\"1.0\"?><!DOCTYPE Guess-Market [<!ENTITY x SYSTEM \"file:///etc/passwd\">]>"
            + market(lmsr("&x;"));
    var res = loader.load(stream(xxe), "x.xml", "alice");
    assertEquals("XML_PARSE_ERROR", res.getMessage());
    assertTrue(eventRepo.getAll().isEmpty());
  }
}
