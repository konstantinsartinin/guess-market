package market.guess.engine.provider;

import jakarta.xml.bind.JAXBContext;
import jakarta.xml.bind.Marshaller;
import java.io.File;
import java.util.List;
import market.guess.api.CommissionChargeType;
import market.guess.api.EventDTO;
import market.guess.api.EventStatus;
import market.guess.api.GuessMarketContext;
import market.guess.api.LoadResultDTO;
import market.guess.api.ProblemDTO;
import market.guess.engine.model.GuessMarket;

public class LocalGuessMarketContext implements GuessMarketContext {
  private GuessMarket context;

  @Override
  public LoadResultDTO LoadAsync() {
    var file = new File("test-data/ex-1/multiple.xml");
    try {
      var ctx = JAXBContext.newInstance(GuessMarket.class);
      var unmarshaller = ctx.createUnmarshaller();

      context = (GuessMarket) unmarshaller.unmarshal(file);
      return LoadResultDTO.success(file.getPath(), context.getGMEvents().getGMEvent().size());
    } catch (Exception e) {
      e.printStackTrace();
      return LoadResultDTO.failure(
          file.getPath(), List.of(new ProblemDTO("LOAD_FAILED", e.getMessage(), file.getPath())));
    }
  }

  @Override
  public void SaveChangesAsync() {
    try {

      var ctx = JAXBContext.newInstance(GuessMarket.class);
      var marshaller = ctx.createMarshaller();
      marshaller.setProperty(Marshaller.JAXB_FORMATTED_OUTPUT, Boolean.TRUE);

      var file = new File("test-data/ex-1/output.xml");
      marshaller.marshal(context, file);
    } catch (Exception ex) {
      ex.printStackTrace();
    }
  }

  @Override
  public List<EventDTO> GetAllEventsAsync() {
    var events = context.getGMEvents();
    return events.getGMEvent().stream()
        .map(
            o ->
                new EventDTO(
                    o.getId(),
                    String.join(" ", o.getName()),
                    o.getDescription(),
                    o.getComision().getValue(),
                    CommissionChargeType.ON_CLOSE,
                    EventStatus.ACTIVE))
        .toList();
  }

  @Override
  public void GetEventInfoByIdAsync() {
    // TODO Auto-generated method stub
    throw new UnsupportedOperationException("Unimplemented method 'GetEventInfoByIdAsync'");
  }

  @Override
  public void CreateEventAsync() {
    // TODO Auto-generated method stub
    throw new UnsupportedOperationException("Unimplemented method 'CreateEventAsync'");
  }

  @Override
  public void UpdateEventAsync() {
    // TODO Auto-generated method stub
    throw new UnsupportedOperationException("Unimplemented method 'UpdateEventAsync'");
  }
}
