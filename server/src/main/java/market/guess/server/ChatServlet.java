package market.guess.server;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet("/api/chat")
public final class ChatServlet extends HttpServlet {
  static final int MAX_LENGTH = 500;

  @Override
  protected void doGet(HttpServletRequest req, HttpServletResponse res) throws IOException {
    if (Sessions.requireUser(req, res) == null) {
      return;
    }
    long since;
    try {
      since = req.getParameter("since") == null ? 0 : Long.parseLong(req.getParameter("since"));
    } catch (NumberFormatException e) {
      Json.error(res, HttpServletResponse.SC_BAD_REQUEST, "INVALID_SINCE", "since must be a number.");
      return;
    }
    Json.send(
        res, HttpServletResponse.SC_OK, ServerEngine.from(getServletContext()).chat().since(since));
  }

  @Override
  protected void doPost(HttpServletRequest req, HttpServletResponse res) throws IOException {
    var user = Sessions.requireUser(req, res);
    if (user == null) {
      return;
    }
    var text = req.getParameter("text");
    if (text == null || text.isBlank()) {
      Json.error(res, HttpServletResponse.SC_BAD_REQUEST, "EMPTY_MESSAGE", "Type a message first.");
      return;
    }
    if (text.length() > MAX_LENGTH) {
      Json.error(
          res,
          HttpServletResponse.SC_BAD_REQUEST,
          "MESSAGE_TOO_LONG",
          "A message can be at most " + MAX_LENGTH + " characters.");
      return;
    }
    Json.send(
        res,
        HttpServletResponse.SC_OK,
        ServerEngine.from(getServletContext()).chat().say(user, text.trim()));
  }
}
