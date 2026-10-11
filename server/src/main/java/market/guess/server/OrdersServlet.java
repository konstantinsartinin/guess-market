package market.guess.server;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;

/**
 * POST /api/orders, form fields {@code event} (name), {@code option} (key), {@code side} (BUY or
 * SELL), {@code price}, {@code quantity}. Always trades as the logged-in user.
 */
@WebServlet("/api/orders")
public final class OrdersServlet extends HttpServlet {
  @Override
  protected void doPost(HttpServletRequest req, HttpServletResponse res) throws IOException {
    var user = Sessions.requireUser(req, res);
    if (user == null) {
      return;
    }

    var side = req.getParameter("side");
    if (!"BUY".equalsIgnoreCase(side) && !"SELL".equalsIgnoreCase(side)) {
      badRequest(res, "INVALID_SIDE", "Side must be BUY or SELL.");
      return;
    }
    BigDecimal price;
    long quantity;
    try {
      price = new BigDecimal(req.getParameter("price").trim());
      quantity = Long.parseLong(req.getParameter("quantity").trim());
    } catch (NullPointerException | NumberFormatException e) {
      badRequest(res, "INVALID_ORDER", "Price must be a number and quantity a whole number.");
      return;
    }
    if (quantity <= 0) {
      badRequest(res, "INVALID_QUANTITY", "Quantity must be at least 1.");
      return;
    }

    var engine = ServerEngine.from(getServletContext());
    var event = engine.events().get(String.valueOf(req.getParameter("event")));
    if (event.isEmpty()) {
      Json.error(
          res, HttpServletResponse.SC_NOT_FOUND, "EVENT_NOT_FOUND", "No such event.");
      return;
    }
    if (!EventsServlet.hasOption(event.get(), req.getParameter("option"))) {
      badRequest(res, "UNKNOWN_OPTION", "No such option in this event.");
      return;
    }

    var result =
        engine
            .market()
            .placeOrder(
                user,
                event.get().getEventKey(),
                req.getParameter("option"),
                side.toUpperCase(),
                price,
                quantity);
    if (!result.isSuccess()) {
      badRequest(res, "ORDER_REJECTED", result.getMessage());
      return;
    }
    Json.send(res, HttpServletResponse.SC_OK, result.getData());
  }

  private static void badRequest(HttpServletResponse res, String code, String message)
      throws IOException {
    Json.error(res, HttpServletResponse.SC_BAD_REQUEST, code, message);
  }
}
