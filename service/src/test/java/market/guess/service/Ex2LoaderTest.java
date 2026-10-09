package market.guess.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import market.guess.service.catalog.LocalCatalogContext;
import market.guess.service.catalog.infrastructure.MarketContext;
import market.guess.service.catalog.infrastructure.mapper.v2.EventMapperV2;
import market.guess.service.catalog.infrastructure.provider.v2.XMLLoaderV2;
import market.guess.service.catalog.infrastructure.provider.v2.XMLValidatorV2;
import market.guess.service.catalog.infrastructure.repository.InMemoryEventRepository;
import market.guess.service.catalog.infrastructure.repository.InMemoryUserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class Ex2LoaderTest {
  private InMemoryEventRepository eventRepo;
  private InMemoryUserRepository userRepo;
  private LocalCatalogContext catalog;

  @BeforeEach
  void setUp() {
    eventRepo = new InMemoryEventRepository();
    userRepo = new InMemoryUserRepository();
    var loader = new XMLLoaderV2(eventRepo, userRepo, new EventMapperV2(), new XMLValidatorV2());
    catalog = new LocalCatalogContext(loader, new MarketContext(eventRepo, userRepo), eventRepo);
  }

  @Test
  void testLoadSmallXml() {
    var path = Path.of("test-data/ex-2/small.xml");
    var res = catalog.loadEvents(path);
    assertTrue(res.isSuccess(), "Loading small.xml should succeed");
    assertEquals(2, res.getData().eventsLoaded());
    assertEquals(2, eventRepo.getAll().size());
    assertEquals(3, userRepo.getAll().size());

    var ev1 = eventRepo.get("1").orElse(null);
    assertNotNull(ev1);
    assertEquals("Tikva", ev1.getMarketMaker());

    var ev2 = eventRepo.get("2").orElse(null);
    assertNotNull(ev2);
    assertEquals("Avrum", ev2.getMarketMaker());

    var avrum = userRepo.get("Avrum").orElse(null);
    assertNotNull(avrum);
    assertEquals(0, avrum.getLedger().getBalance().compareTo(new java.math.BigDecimal("1000.00")));
  }

  @Test
  void testLoadMultipleXml() {
    var path = Path.of("test-data/ex-2/multiple.xml");
    var res = catalog.loadEvents(path);
    assertTrue(res.isSuccess(), "Loading multiple.xml should succeed");
    assertEquals(4, res.getData().eventsLoaded());
    assertEquals(4, eventRepo.getAll().size());
    assertEquals(3, userRepo.getAll().size());
  }

  @Test
  void testError2XmlFailsOnZeroInitialCash() {
    var path = Path.of("test-data/ex-2/error-2.xml");
    var res = catalog.loadEvents(path);
    assertFalse(res.isSuccess(), "error-2.xml must fail validation");
    assertTrue(
        res.getMessage().contains("initial cash") || res.getDetails().contains("initial cash"),
        "Error message should mention initial cash: " + res.getMessage());
  }

  @Test
  void testError3XmlFailsOnUnknownEventId() {
    var path = Path.of("test-data/ex-2/error-3.xml");
    var res = catalog.loadEvents(path);
    assertFalse(res.isSuccess(), "error-3.xml must fail validation");
    assertTrue(
        res.getMessage().contains("12") || res.getDetails().contains("12"),
        "Error message should mention non-existent event ID 12: " + res.getMessage());
  }

  @Test
  void testEventWithTwoMarketMakersFails(@TempDir Path dir) throws Exception {
    // Avrum now also claims event 1, which Tikva already makes; event 2 is left without one.
    var res = catalog.loadEvents(smallXmlWith(dir, "<event id=\"2\"/>", "<event id=\"1\"/>"));
    assertFalse(res.isSuccess());
    assertTrue(res.getDetails().contains("more than one market maker"), res.getDetails());
  }

  @Test
  void testEventWithoutMarketMakerFails(@TempDir Path dir) throws Exception {
    var res = catalog.loadEvents(smallXmlWith(dir, "<event id=\"2\"/>", ""));
    assertFalse(res.isSuccess());
    assertTrue(res.getDetails().contains("Event ID 2 has no market maker"), res.getDetails());
  }

  private static Path smallXmlWith(Path dir, String from, String to) throws Exception {
    var xml = Files.readString(Path.of("test-data/ex-2/small.xml")).replace(from, to);
    return Files.writeString(dir.resolve("mm.xml"), xml);
  }

  /** One file per spec validation rule (Ex1 + Ex2); each is small.xml with exactly one defect. */
  @Test
  void testEachValidationRuleRejectsItsFile() {
    String[][] cases = {
      {"does-not-exist.xml", "FILE_NOT_FOUND"},
      {"ex1-not-xml.txt", "NOT_XML"},
      {"ex1-duplicate-event-id.xml", "DUPLICATE_ID"},
      {"ex1-commission-above-90.xml", "COMMISSION_OUT_OF_RANGE"},
      {"ex1-commission-below-0.xml", "COMMISSION_OUT_OF_RANGE"},
      {"ex2-duplicate-user.xml", "DUPLICATE_USER"},
      {"ex2-zero-initial-cash.xml", "INVALID_INITIAL_CASH"},
      {"ex2-negative-initial-cash.xml", "INVALID_INITIAL_CASH"},
      {"ex2-mm-unknown-event.xml", "UNKNOWN_MM_EVENT"},
      {"ex2-event-without-mm.xml", "MISSING_MM"},
      {"ex2-event-two-mms.xml", "DUPLICATE_MM"},
    };
    for (var c : cases) {
      assertTrue(catalog.loadEvents(Path.of("test-data/ex-2/small.xml")).isSuccess());
      var res = catalog.loadEvents(Path.of("test-data/ex-2/invalid", c[0]));
      assertFalse(res.isSuccess(), c[0] + " must be rejected");
      assertEquals(c[1], res.getMessage(), c[0] + " rejected for the wrong reason: " + res.getDetails());
      assertEquals(2, eventRepo.getAll().size(), c[0] + " must not replace the loaded file");
      System.out.println(c[0] + " -> " + res.getDetails());
    }
  }

  @Test
  void testEx1MultipleXmlFailsBecauseV1NotSupported() {
    var path = Path.of("test-data/ex-1/multiple.xml");
    var res = catalog.loadEvents(path);
    assertFalse(res.isSuccess(), "ex-1 multiple.xml must fail because V1 schema is not supported");
  }
}
