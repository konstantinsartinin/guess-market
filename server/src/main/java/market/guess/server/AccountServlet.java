package market.guess.server;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/** GET /api/user/account: the logged-in user's balance, blocked flag and every ledger row. */
@WebServlet("/api/user/account")
public final class AccountServlet extends HttpServlet {
  @Override
  protected void doGet(HttpServletRequest req, HttpServletResponse res) throws IOException {
    var user = Sessions.requireUser(req, res);
    if (user == null) {
      return;
    }
    var result = ServerEngine.from(getServletContext()).accounts().getAccount(user);
    if (!result.isSuccess()) {
      Json.error(res, HttpServletResponse.SC_NOT_FOUND, "ACCOUNT_NOT_FOUND", result.getMessage());
      return;
    }
    Json.send(res, HttpServletResponse.SC_OK, result.getData());
  }
}
