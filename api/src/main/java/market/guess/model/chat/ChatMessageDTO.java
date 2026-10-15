package market.guess.model.chat;

/** One line of the server-wide chat. Ids grow by one, so a client asks for "everything after id". */
public record ChatMessageDTO(long id, String at, String sender, String text) {}
