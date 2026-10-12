package market.guess.server;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import market.guess.model.event.EventSummaryDTO;
import market.guess.model.ledger.LedgerDTO;
import market.guess.model.ledger.UserSummaryDTO;

/**
 * GET /api/sync?since={version}: what a polling client needs to refresh. If nothing changed since
 * {@code version} it gets {@code {"changed": false}}; otherwise a snapshot of event summaries, the
 * user directory and its own account, with the version to send next time. Details of the event a
 * client is looking at are fetched from /api/events/{name} only when the version moves.
 */
@WebServlet("/api/sync")
public final class SyncServlet extends HttpServlet {
  record Snapshot(
      boolean changed,
      long version,
      List<EventSummaryDTO> events,
      List<UserSummaryDTO> users,
      LedgerDTO account) {}

  @Override
  protected void doGet(HttpServletRequest req, HttpServletResponse res) throws IOException {
    var user = Sessions.requireUser(req, res);
    if (user == null) {
      return;
    }
    var engine = ServerEngine.from(getServletContext());
    var version = engine.version();
    if (String.valueOf(version).equals(req.getParameter("since"))) {
      Json.send(res, HttpServletResponse.SC_OK, Map.of("changed", false, "version", version));
      return;
    }
    Json.send(
        res,
        HttpServletResponse.SC_OK,
        new Snapshot(
            true,
            version,
            engine.catalog().getAllEvents().getData(),
            UsersServlet.rows(engine),
            engine.accounts().getAccount(user).getData()));
  }
}
