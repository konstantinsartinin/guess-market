package market.guess.ui.client;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import market.guess.api.CatalogContext;
import market.guess.api.LoadResult;
import market.guess.api.Result;
import market.guess.model.event.EventDetailDTO;
import market.guess.model.event.EventSummaryDTO;
import okhttp3.FormBody;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;

public final class RemoteCatalogContext implements CatalogContext {
  private final ServerClient client;

  public RemoteCatalogContext(ServerClient client) {
    this.client = client;
  }

  @Override
  public Result<LoadResult> loadEvents(Path path) {
    byte[] bytes;
    try {
      bytes = Files.readAllBytes(path);
    } catch (IOException e) {
      var message = "Cannot read " + path + ".";
      return Result.error(message, message);
    }
    var body =
        new MultipartBody.Builder()
            .setType(MultipartBody.FORM)
            .addFormDataPart("file", path.getFileName().toString(), RequestBody.create(bytes))
            .build();
    Result<LoadResult> res = client.post(LoadResult.class, body, "upload");
    client.pull();
    return res;
  }

  @Override
  public Result<List<EventSummaryDTO>> getAllEvents() {
    return Result.ok(client.snapshot().events());
  }

  @Override
  public Result<EventDetailDTO> getEvent(String eventKey) {
    var detail = client.snapshot().details().get(eventKey);
    return detail != null ? Result.ok(detail) : Result.error("Event not found");
  }

  @Override
  public Result<Void> saveState(Path path) {
    return Result.error("The server keeps the market; there is nothing to save here.");
  }

  @Override
  public Result<LoadResult> restoreState(Path path) {
    return Result.error("The server keeps the market; there is nothing to restore here.");
  }

  @Override
  public Result<EventDetailDTO> openEvent(String eventKey) {
    var name = client.eventName(eventKey);
    if (name == null) {
      return Result.error("Event not found");
    }
    Result<EventDetailDTO> res =
        client.post(EventDetailDTO.class, new FormBody.Builder().build(), "events", name, "open");
    client.pull();
    return res;
  }
}
