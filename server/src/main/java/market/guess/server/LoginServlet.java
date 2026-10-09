package market.guess.server;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Map;

/** POST /api/login with form field {@code username}. No passwords, by the spec. */
@WebServlet("/api/login")
public final class LoginServlet extends HttpServlet {
  @Override
  protected void doPost(HttpServletRequest req, HttpServletResponse res) throws IOException {
    var sessions = ServerEngine.from(getServletContext()).sessions();
    var result = sessions.login(req.getSession(), req.getParameter("username"));
    if (!result.isSuccess()) {
      var status =
          "NAME_TAKEN".equals(result.getMessage())
              ? HttpServletResponse.SC_CONFLICT
              : HttpServletResponse.SC_BAD_REQUEST;
      Json.error(res, status, result);
      return;
    }
    Json.send(res, HttpServletResponse.SC_OK, Map.of("username", result.getData()));
  }
}
