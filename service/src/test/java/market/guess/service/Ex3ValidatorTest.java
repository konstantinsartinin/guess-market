package market.guess.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import jakarta.xml.bind.JAXBContext;
import java.io.StringReader;
import java.util.List;
import market.guess.model.event.CommissionTiming;
import market.guess.model.event.EventStatus;
import market.guess.service.catalog.infrastructure.provider.v3.XMLValidatorV3;
import market.guess.service.catalog.infrastructure.repository.InMemoryEventRepository;
import market.guess.service.catalog.model.v3.GuessMarket;
import market.guess.service.domain.Event;
import market.guess.service.mechanism.LmsrTradingMechanism;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class Ex3ValidatorTest {
  private InMemoryEventRepository eventRepo;
  private XMLValidatorV3 validator;

  @BeforeEach
  void setUp() {
    eventRepo = new InMemoryEventRepository();
    validator = new XMLValidatorV3();
  }

  static String event(String name, String commission, String options, String method) {
    return "<GM-event name=\""
        + name
        + "\"><description>desc</description>"
        + commission
        + "<GM-options>"
        + options
        + "</GM-options><GM-method>"
        + method
        + "</GM-method></GM-event>";
  }

  static String lmsr(String name) {
    return event(
        name,
        "<commission type=\"on-close\">5</commission>",
        "<GM-option>Yes</GM-option><GM-option>No</GM-option>",
        "<GM-LMSR><b>100</b></GM-LMSR>");
  }

  static String market(String... events) {
    return "<Guess-Market><GM-events>" + String.join("", events) + "</GM-events></Guess-Market>";
  }

  private String validate(String xml) throws Exception {
    var seed =
        (GuessMarket)
            JAXBContext.newInstance(GuessMarket.class)
                .createUnmarshaller()
                .unmarshal(new StringReader(xml));
    var res = validator.validate(seed, eventRepo);
    return res.isSuccess() ? "OK" : res.getMessage();
  }

  @Test
  void acceptsLmsrAndOrderBookEvents() throws Exception {
    var ob =
        event(
            "Cup",
            "<commission type=\"on-purchase\">90</commission>",
            "<GM-option>Argentina</GM-option><GM-option>Spain</GM-option>",
            "<GM-order-book allow-mint=\"true\" initial=\"0\" d=\"1\"/>");
    assertEquals("OK", validate(market(lmsr("Rain"), ob)));
  }

  @Test
  void rejectsDuplicateNameWithinFile() throws Exception {
    assertEquals("DUPLICATE_NAME", validate(market(lmsr("Rain"), lmsr(" rain "))));
  }

  @Test
  void rejectsNameAlreadyInMarket() throws Exception {
    eventRepo.add(
        new Event(
            "Rain",
            1,
            "Rain",
            "desc",
            0,
            CommissionTiming.ON_CLOSE,
            new LmsrTradingMechanism(100, 2),
            EventStatus.DRAFT,
            List.of(),
            "alice"));
    assertEquals("NAME_TAKEN", validate(market(lmsr("RAIN"))));
  }

  @Test
  void rejectsNonBinaryEvents() throws Exception {
    var three =
        event(
            "Three",
            "<commission type=\"on-close\">5</commission>",
            "<GM-option>A</GM-option><GM-option>B</GM-option><GM-option>C</GM-option>",
            "<GM-LMSR><b>100</b></GM-LMSR>");
    var one =
        event(
            "One",
            "<commission type=\"on-close\">5</commission>",
            "<GM-option>A</GM-option>",
            "<GM-LMSR><b>100</b></GM-LMSR>");
    assertEquals("INVALID_OPTIONS_COUNT", validate(market(three)));
    assertEquals("INVALID_OPTIONS_COUNT", validate(market(one)));
  }

  @Test
  void rejectsEx1RuleViolations() throws Exception {
    var yesNo = "<GM-option>Yes</GM-option><GM-option>No</GM-option>";
    var lmsrMethod = "<GM-LMSR><b>100</b></GM-LMSR>";
    var onClose5 = "<commission type=\"on-close\">5</commission>";

    assertEquals(
        "COMMISSION_OUT_OF_RANGE",
        validate(
            market(
                event("E", "<commission type=\"on-close\">91</commission>", yesNo, lmsrMethod))));
    assertEquals(
        "COMMISSION_OUT_OF_RANGE",
        validate(
            market(
                event("E", "<commission type=\"on-close\">-1</commission>", yesNo, lmsrMethod))));
    assertEquals(
        "INVALID_COMMISSION_TYPE",
        validate(
            market(event("E", "<commission type=\"later\">5</commission>", yesNo, lmsrMethod))));
    assertEquals(
        "INVALID_LIQUIDITY",
        validate(market(event("E", onClose5, yesNo, "<GM-LMSR><b>0</b></GM-LMSR>"))));
    assertEquals(
        "INVALID_DENOMINATOR",
        validate(
            market(
                event(
                    "E",
                    onClose5,
                    yesNo,
                    "<GM-order-book allow-mint=\"true\" initial=\"0\" d=\"0\"/>"))));
    assertEquals(
        "INVALID_INITIAL",
        validate(
            market(
                event(
                    "E",
                    onClose5,
                    yesNo,
                    "<GM-order-book allow-mint=\"true\" initial=\"-1\" d=\"1\"/>"))));
    assertEquals(
        "DUPLICATE_OPTION",
        validate(
            market(
                event(
                    "E", onClose5, "<GM-option>Yes</GM-option><GM-option>yes</GM-option>", lmsrMethod))));
    assertEquals("INVALID_METHOD", validate(market(event("E", onClose5, yesNo, ""))));
    assertEquals("MISSING_NAME", validate(market(lmsr(" "))));
    assertEquals("EMPTY_EVENTS", validate(market()));
  }

  @Test
  void validationNeverMutatesTheMarket() throws Exception {
    validate(market(lmsr("Rain")));
    assertTrue(eventRepo.getAll().isEmpty());
  }
}
