package market.guess.server;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import market.guess.service.domain.Event;

/**
 * Events, addressed by name (URL-encoded):
 *
 * <ul>
 *   <li>GET /api/events: summaries of every event
 *   <li>GET /api/events/{name}: details, order books, trades, participants
 *   <li>POST /api/events/{name}/open: Market Maker opens a not-started event
 *   <li>POST /api/events/{name}/resolve, form {@code option}: Market Maker settles it
 * </ul>
 */
@WebServlet(urlPatterns = {"/api/events", "/api/events/*"})
public final class EventsServlet extends HttpServlet {
  private static final String OPEN = "/open";
  private static final String RESOLVE = "/resolve";

  @Override
  protected void doGet(HttpServletRequest req, HttpServletResponse res) throws IOException {
    if (Sessions.requireUser(req, res) == null) {
      return;
    }
    var engine = ServerEngine.from(getServletContext());
    var path = req.getPathInfo();
    if (path == null || path.equals("/")) {
      Json.send(res, HttpServletResponse.SC_OK, engine.catalog().getAllEvents().getData());
      return;
    }

    var event = engine.events().get(path.substring(1));
    if (event.isEmpty()) {
      notFound(res, path.substring(1));
      return;
    }
    Json.send(
        res,
        HttpServletResponse.SC_OK,
        engine.catalog().getEvent(event.get().getEventKey()).getData());
  }

  @Override
  protected void doPost(HttpServletRequest req, HttpServletResponse res) throws IOException {
    var user = Sessions.requireUser(req, res);
    if (user == null) {
      return;
    }
    var path = req.getPathInfo() == null ? "" : req.getPathInfo();
    var action = path.endsWith(OPEN) ? OPEN : path.endsWith(RESOLVE) ? RESOLVE : null;
    if (action == null || path.length() <= action.length() + 1) {
      Json.error(
          res,
          HttpServletResponse.SC_NOT_FOUND,
          "UNKNOWN_ACTION",
          "Use POST /api/events/{name}/open or /resolve.");
      return;
    }

    var engine = ServerEngine.from(getServletContext());
    var name = path.substring(1, path.length() - action.length());
    var found = engine.events().get(name);
    if (found.isEmpty()) {
      notFound(res, name);
      return;
    }
    var event = found.get();
    if (!user.equalsIgnoreCase(event.getMarketMaker())) {
      Json.error(
          res,
          HttpServletResponse.SC_FORBIDDEN,
          "NOT_MARKET_MAKER",
          "Only " + event.getMarketMaker() + ", the Market Maker, can do that.");
      return;
    }

    if (action.equals(OPEN)) {
      var result = engine.catalog().openEvent(event.getEventKey());
      if (!result.isSuccess()) {
        Json.error(res, HttpServletResponse.SC_CONFLICT, "CANNOT_OPEN", result.getMessage());
        return;
      }
      Json.send(res, HttpServletResponse.SC_OK, result.getData());
      return;
    }

    var option = req.getParameter("option");
    if (!hasOption(event, option)) {
      Json.error(
          res,
          HttpServletResponse.SC_BAD_REQUEST,
          "UNKNOWN_OPTION",
          "Choose the winning option by its key, e.g. " + event.getEventKey() + ":0.");
      return;
    }
    var result = engine.market().settleEvent(user, event.getEventKey(), option);
    if (!result.isSuccess()) {
      Json.error(
          res, HttpServletResponse.SC_CONFLICT, "CANNOT_RESOLVE", "Only an active event can be resolved.");
      return;
    }
    Json.send(res, HttpServletResponse.SC_OK, result.getData());
  }

  static boolean hasOption(Event event, String key) {
    try {
      return key != null && event.getOption(key) != null;
    } catch (IllegalArgumentException e) {
      return false;
    }
  }

  private static void notFound(HttpServletResponse res, String name) throws IOException {
    Json.error(
        res, HttpServletResponse.SC_NOT_FOUND, "EVENT_NOT_FOUND", "No event named '" + name + "'.");
  }
}
