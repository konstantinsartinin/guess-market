package market.guess.server;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import market.guess.model.chat.ChatMessageDTO;

public final class ChatRoom {
  private static final int KEEP = 500;
  private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm:ss");

  private final Clock clock;
  private final List<ChatMessageDTO> messages = new ArrayList<>();
  private long nextId = 1;

  public ChatRoom(Clock clock) {
    this.clock = clock;
  }

  public synchronized ChatMessageDTO say(String sender, String text) {
    var at = LocalDateTime.now(clock.withZone(ZoneId.systemDefault())).format(TIME);
    var message = new ChatMessageDTO(nextId++, at, sender, text);
    messages.add(message);
    if (messages.size() > KEEP) {
      messages.remove(0);
    }
    return message;
  }

  public synchronized List<ChatMessageDTO> since(long id) {
    return messages.stream().filter(m -> m.id() > id).toList();
  }
}
