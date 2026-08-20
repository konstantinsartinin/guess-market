package market.guess.service.catalog.infrastructure.mapper.v1;

import java.util.ArrayList;
import java.util.List;
import market.guess.model.event.CommissionTiming;
import market.guess.model.event.EventStatus;
import market.guess.service.catalog.infrastructure.mapper.Mapper;
import market.guess.service.catalog.model.v1.GMEvent;
import market.guess.service.domain.Event;
import market.guess.service.domain.Market;
import market.guess.service.mechanism.LmsrTradingMechanism;

public final class EventMapperV1 implements Mapper<GMEvent, Event> {

  @Override
  public Event toDomain(GMEvent source) {
    var options = getOptions(source);

    return new Event(
        getEventKey(source),
        source.getId(),
        joinName(source.getName()).trim(),
        source.getDescription() != null ? source.getDescription().trim() : "",
        source.getComision().getValue(),
        getTiming(source.getComision().getType()),
        new LmsrTradingMechanism(source.getGMMethod().getGMLMSR().getB(), options.size()),
        EventStatus.ACTIVE,
        options,
        "Tester");
  }

  private static String getEventKey(GMEvent event) {
    return String.valueOf(event.getId());
  }

  private static String joinName(List<String> tokens) {
    return tokens == null ? "" : String.join(" ", tokens);
  }

  private static CommissionTiming getTiming(String type) throws IllegalArgumentException {
    if (type == null) throw new IllegalArgumentException("Commission type cannot be null");
    return switch (type.toLowerCase().trim()) {
      case "on-close" -> CommissionTiming.ON_CLOSE;
      case "on-purchase" -> CommissionTiming.ON_PURCHASE;
      default -> throw new IllegalArgumentException("Unknown commission type: " + type);
    };
  }

  private static List<Market> getOptions(GMEvent x) {
    var raw = x.getGMOptions().getGMOption();
    var ret = new ArrayList<Market>(raw.size());
    for (var i = 0; i < raw.size(); i++) {
      var opt = raw.get(i);
      ret.add(new Market(getEventKey(x) + ":" + i, opt != null ? opt.trim() : ""));
    }
    return ret;
  }
}
