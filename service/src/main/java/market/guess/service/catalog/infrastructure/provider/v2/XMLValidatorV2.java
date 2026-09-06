package market.guess.service.catalog.infrastructure.provider.v2;

import java.util.HashMap;
import java.util.HashSet;
import market.guess.api.Result;
import market.guess.service.catalog.model.v2.Event;
import market.guess.service.catalog.model.v2.GMEvent;
import market.guess.service.catalog.model.v2.GMLMSR;
import market.guess.service.catalog.model.v2.GMOrderBook;
import market.guess.service.catalog.model.v2.GMUser;
import market.guess.service.catalog.model.v2.GuessMarket;

public final class XMLValidatorV2 {
  private static final int MIN_COMMISSION = 0;
  private static final int MAX_COMMISSION = 90;

  public Result<Void> validate(GuessMarket seed) {
    if (seed == null) {
      return Result.error("INVALID_XML", "The XML file contains no data.");
    }

    if (seed.getGMEvents() == null || seed.getGMEvents().getGMEvent() == null) {
      return Result.error("INVALID_XML", "The XML file contains no GM-events element.");
    }

    var events = seed.getGMEvents().getGMEvent();
    if (events.isEmpty()) {
      return Result.error("EMPTY_EVENTS", "The XML file does not contain any events.");
    }

    var seenEventIds = new HashSet<Integer>();

    for (GMEvent e : events) {
      // 1. Event ID must be positive integer (> 0)
      if (e.getId() <= 0) {
        return Result.error(
            "INVALID_ID", "Event ID must be a positive integer (> 0), found: " + e.getId());
      }
      if (!seenEventIds.add(e.getId())) {
        return Result.error(
            "DUPLICATE_ID",
            "Event ID " + e.getId() + " appears more than once. Every event ID must be unique.");
      }

      // 2. Event name must not be empty
      if (e.getName() == null || e.getName().isBlank()) {
        return Result.error("MISSING_NAME", "Event ID " + e.getId() + " has an empty name.");
      }

      // 3. Event description must not be empty
      if (e.getDescription() == null || e.getDescription().isBlank()) {
        return Result.error(
            "MISSING_DESCRIPTION", "Event ID " + e.getId() + " has an empty description.");
      }

      // 4. Commission validation
      if (e.getCommission() == null) {
        return Result.error(
            "MISSING_COMMISSION", "Event ID " + e.getId() + " is missing commission.");
      }
      var pct = e.getCommission().getValue();
      if (pct < MIN_COMMISSION || pct > MAX_COMMISSION) {
        return Result.error(
            "COMMISSION_OUT_OF_RANGE",
            "Event ID "
                + e.getId()
                + " commission is "
                + pct
                + "%. It must be between "
                + MIN_COMMISSION
                + "% and "
                + MAX_COMMISSION
                + "%.");
      }

      var type = e.getCommission().getType();
      if (type == null
          || (!type.equalsIgnoreCase("on-close") && !type.equalsIgnoreCase("on-purchase"))) {
        return Result.error(
            "INVALID_COMMISSION_TYPE",
            "Event ID "
                + e.getId()
                + " has invalid commission type '"
                + type
                + "'. Must be 'on-close' or 'on-purchase'.");
      }

      // 5. GM-options validation (at least 2 options)
      if (e.getGMOptions() == null || e.getGMOptions().getGMOption() == null) {
        return Result.error("MISSING_OPTIONS", "Event ID " + e.getId() + " is missing GM-options.");
      }
      var options = e.getGMOptions().getGMOption();
      if (options.size() < 2) {
        return Result.error(
            "INVALID_OPTIONS_COUNT",
            "Event ID "
                + e.getId()
                + " must have at least 2 options, but found "
                + options.size()
                + ".");
      }
      var seenOptions = new HashSet<String>();
      for (String opt : options) {
        if (opt == null || opt.trim().isEmpty()) {
          return Result.error(
              "EMPTY_OPTION", "Event ID " + e.getId() + " has an empty option name.");
        }
        if (!seenOptions.add(opt.trim().toLowerCase())) {
          return Result.error(
              "DUPLICATE_OPTION",
              "Event ID " + e.getId() + " has duplicate option names: '" + opt.trim() + "'.");
        }
      }

      // 6. GM-method validation (LMSR or Order Book)
      if (e.getGMMethod() == null) {
        return Result.error("MISSING_METHOD", "Event ID " + e.getId() + " is missing GM-method.");
      }
      if (e.getGMMethod().getGMLMSR() instanceof GMLMSR lmsr) {
        if (lmsr.getB() <= 0) {
          return Result.error(
              "INVALID_LIQUIDITY",
              "Event ID "
                  + e.getId()
                  + " has invalid liquidity b="
                  + lmsr.getB()
                  + ". b must be a positive integer (> 0).");
        }
      } else if (e.getGMMethod().getGMOrderBook() instanceof GMOrderBook ob) {
        if (ob.getD() <= 0) {
          return Result.error(
              "INVALID_DENOMINATOR",
              "Event ID "
                  + e.getId()
                  + " has invalid denominator d="
                  + ob.getD()
                  + ". d must be a positive integer (> 0).");
        }
        if (ob.getInitial() < 0) {
          return Result.error(
              "INVALID_INITIAL",
              "Event ID "
                  + e.getId()
                  + " has invalid initial inventory: "
                  + ob.getInitial()
                  + ". Must be >= 0.");
        }
      } else {
        return Result.error(
            "INVALID_METHOD",
            "Event ID " + e.getId() + " has unknown or missing trading method.");
      }
    }

    // 7. Users validation
    if (seed.getGMUsers() == null || seed.getGMUsers().getGMUser() == null) {
      return Result.error("MISSING_USERS", "The XML file contains no GM-users element.");
    }
    var users = seed.getGMUsers().getGMUser();
    if (users.isEmpty()) {
      return Result.error("EMPTY_USERS", "The XML file does not contain any users.");
    }

    var seenUserNames = new HashSet<String>();
    var mmByEventId = new HashMap<Integer, String>();
    for (GMUser u : users) {
      if (u.getName() == null || u.getName().isBlank()) {
        return Result.error("MISSING_USER_NAME", "A user has an empty name.");
      }
      if (!seenUserNames.add(u.getName().trim().toLowerCase())) {
        return Result.error(
            "DUPLICATE_USER", "Duplicate user name found: '" + u.getName().trim() + "'.");
      }
      if (u.getInitialCash() <= 0) {
        return Result.error(
            "INVALID_INITIAL_CASH",
            "User '"
                + u.getName()
                + "' initial cash must be greater than 0, found: "
                + u.getInitialCash());
      }
      if (u.getGMMarketMaker() != null && u.getGMMarketMaker().getEvent() != null) {
        for (Event mmEvent : u.getGMMarketMaker().getEvent()) {
          if (!seenEventIds.contains(mmEvent.getId())) {
            return Result.error(
                "UNKNOWN_MM_EVENT",
                "Market maker '"
                    + u.getName()
                    + "' references non-existent event ID "
                    + mmEvent.getId());
          }
          var previous = mmByEventId.putIfAbsent(mmEvent.getId(), u.getName());
          if (previous != null) {
            return Result.error(
                "DUPLICATE_MM",
                "Event ID "
                    + mmEvent.getId()
                    + " has more than one market maker: '"
                    + previous
                    + "' and '"
                    + u.getName()
                    + "'. Every event needs exactly one.");
          }
        }
      }
    }

    // 8. Every event has exactly one market maker (duplicates were rejected above)
    for (GMEvent e : events) {
      if (!mmByEventId.containsKey(e.getId())) {
        return Result.error(
            "MISSING_MM",
            "Event ID " + e.getId() + " has no market maker. Every event needs exactly one.");
      }
    }

    return Result.ok();
  }
}
