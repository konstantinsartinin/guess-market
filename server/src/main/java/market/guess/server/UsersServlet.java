package market.guess.server;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import market.guess.model.ledger.UserSummaryDTO;

/**
 * GET /api/users: every account on the server with the facts the spec asks to show about other
 * users (name, balance, whether they are a Market Maker), plus whether they are logged in now.
 */
@WebServlet("/api/users")
public final class UsersServlet extends HttpServlet {
  @Override
  protected void doGet(HttpServletRequest req, HttpServletResponse res) throws IOException {
    if (Sessions.requireUser(req, res) == null) {
      return;
    }
    Json.send(res, HttpServletResponse.SC_OK, rows(ServerEngine.from(getServletContext())));
  }

  static List<UserSummaryDTO> rows(ServerEngine engine) {
    return engine.users().getAll().stream()
            .map(
                u ->
                    new UserSummaryDTO(
                        u.getName(),
                        u.getLedger().getBalance().toPlainString(),
                        engine.events().getAll().stream()
                            .anyMatch(e -> u.getName().equalsIgnoreCase(e.getMarketMaker())),
                        engine.sessions().isOnline(u.getName())))
        .toList();
  }
}
