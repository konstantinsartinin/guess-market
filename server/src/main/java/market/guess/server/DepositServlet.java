package market.guess.server;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet("/api/user/deposit")
public final class DepositServlet extends HttpServlet {
  @Override
  protected void doPost(HttpServletRequest req, HttpServletResponse res) throws IOException {
    var user = Sessions.requireUser(req, res);
    if (user == null) {
      return;
    }
    var result =
        ServerEngine.from(getServletContext()).accounts().deposit(user, req.getParameter("amount"));
    if (!result.isSuccess()) {
      Json.error(res, HttpServletResponse.SC_BAD_REQUEST, result);
      return;
    }
    Json.send(res, HttpServletResponse.SC_OK, result.getData());
  }
}
