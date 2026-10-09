package market.guess.server;

import com.google.gson.Gson;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Map;
import market.guess.api.Result;

final class Json {
  static final Gson GSON = new Gson();

  private Json() {}

  static void send(HttpServletResponse res, int status, Object body) throws IOException {
    res.setStatus(status);
    res.setContentType("application/json");
    res.setCharacterEncoding("UTF-8");
    GSON.toJson(body, res.getWriter());
  }

  static void error(HttpServletResponse res, int status, String code, String message)
      throws IOException {
    send(res, status, Map.of("error", code, "message", message));
  }

  static void error(HttpServletResponse res, int status, Result<?> failed) throws IOException {
    var code = failed.getMessage() != null ? failed.getMessage() : "ERROR";
    error(res, status, code, failed.getDetails() != null ? failed.getDetails() : code);
  }
}
