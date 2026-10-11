package market.guess.server;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import market.guess.api.Result;
import market.guess.service.catalog.infrastructure.repository.UserRepository;
import market.guess.service.domain.User;

public final class Sessions {
  private static final String USER = "user";

  private final UserRepository users;
  private final Map<String, String> active = new ConcurrentHashMap<>();

  public Sessions(UserRepository users) {
    this.users = users;
  }

  public Result<String> login(HttpSession session, String username) {
    if (username == null || username.isBlank()) {
      return Result.error("INVALID_USERNAME", "Please enter a user name.");
    }
    var name = username.trim();

    var current = (String) session.getAttribute(USER);
    if (name.equalsIgnoreCase(current)) {
      return Result.ok(current);
    }
    if (current != null) {
      release(session);
    }

    var holder = active.putIfAbsent(name.toLowerCase(), session.getId());
    if (holder != null && !holder.equals(session.getId())) {
      return Result.error("NAME_TAKEN", "The user name '" + name + "' is already in use.");
    }

    User user;
    synchronized (users) {
      user = users.get(name).orElseGet(() -> users.add(new User(name, 0)));
    }
    session.setAttribute(USER, user.getName());
    return Result.ok(user.getName());
  }

  public void release(HttpSession session) {
    var name = (String) session.getAttribute(USER);
    if (name != null) {
      active.remove(name.toLowerCase(), session.getId());
      session.removeAttribute(USER);
    }
  }

  public boolean isOnline(String name) {
    return active.containsKey(name.toLowerCase());
  }

  public static String requireUser(HttpServletRequest req, HttpServletResponse res)
      throws IOException {
    var user = currentUser(req);
    if (user == null) {
      Json.error(res, HttpServletResponse.SC_UNAUTHORIZED, "NOT_LOGGED_IN", "Please log in first.");
    }
    return user;
  }

  public static String currentUser(HttpServletRequest req) {
    var session = req.getSession(false);
    return session == null ? null : (String) session.getAttribute(USER);
  }
}
