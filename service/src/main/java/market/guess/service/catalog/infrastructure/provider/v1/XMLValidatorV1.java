package market.guess.service.catalog.infrastructure.provider.v1;

import java.util.HashSet;
import market.guess.api.Result;
import market.guess.service.catalog.model.v1.GuessMarket;

public final class XMLValidatorV1 {
  private static final int MIN_COMMISSION = 0;
  private static final int MAX_COMMISSION = 90;

  public Result<Void> validate(GuessMarket seed) {
    if (seed == null || seed.getGMEvents() == null || seed.getGMEvents().getGMEvent() == null) {
      return Result.error("INVALID_XML", "The XML file contains no GM-events element.");
    }

    var events = seed.getGMEvents().getGMEvent();
    if (events.isEmpty()) {
      return Result.error("EMPTY_EVENTS", "The XML file does not contain any events.");
    }

    var seenIds = new HashSet<Integer>();

    for (var e : events) {
      // 1. Event ID must be positive integer (> 0)
      if (e.getId() <= 0) {
        return Result.error(
            "INVALID_ID",
            "Event ID must be a positive integer (> 0), found: " + e.getId());
      }
      if (!seenIds.add(e.getId())) {
        return Result.error(
            "DUPLICATE_ID",
            "Event ID " + e.getId() + " appears more than once. Every event ID must be unique.");
      }

      // 2. Event name must not be empty
      if (e.getName() == null || e.getName().isEmpty() || String.join(" ", e.getName()).isBlank()) {
        return Result.error("MISSING_NAME", "Event ID " + e.getId() + " has an empty name.");
      }

      // 3. Event description must not be empty
      if (e.getDescription() == null || e.getDescription().isBlank()) {
        return Result.error("MISSING_DESCRIPTION", "Event ID " + e.getId() + " has an empty description.");
      }

      // 4. Commission validation
      if (e.getComision() == null) {
        return Result.error("MISSING_COMMISSION", "Event ID " + e.getId() + " is missing commission.");
      }
      var pct = e.getComision().getValue();
      if (pct < MIN_COMMISSION || pct > MAX_COMMISSION) {
        return Result.error(
            "COMMISSION_OUT_OF_RANGE",
            "Event ID " + e.getId() + " commission is " + pct + "%. It must be between " + MIN_COMMISSION + "% and " + MAX_COMMISSION + "%.");
      }

      var type = e.getComision().getType();
      if (type == null || (!type.equalsIgnoreCase("on-close") && !type.equalsIgnoreCase("on-purchase"))) {
        return Result.error(
            "INVALID_COMMISSION_TYPE",
            "Event ID " + e.getId() + " has invalid commission type '" + type + "'. Must be 'on-close' or 'on-purchase'.");
      }

      // 5. GM-options validation (exactly 2 options for Exercise 1)
      if (e.getGMOptions() == null || e.getGMOptions().getGMOption() == null) {
        return Result.error("MISSING_OPTIONS", "Event ID " + e.getId() + " is missing GM-options.");
      }
      var options = e.getGMOptions().getGMOption();
      if (options.size() != 2) {
        return Result.error(
            "INVALID_OPTIONS_COUNT",
            "Event ID " + e.getId() + " must have exactly 2 options for Exercise 1, but found " + options.size() + ".");
      }
      var opt0 = options.get(0) == null ? "" : options.get(0).trim();
      var opt1 = options.get(1) == null ? "" : options.get(1).trim();
      if (opt0.isEmpty() || opt1.isEmpty()) {
        return Result.error("EMPTY_OPTION", "Event ID " + e.getId() + " has an empty option name.");
      }
      if (opt0.equalsIgnoreCase(opt1)) {
        return Result.error("DUPLICATE_OPTION", "Event ID " + e.getId() + " has duplicate option names: '" + opt0 + "'.");
      }

      // 6. GM-method and LMSR validation
      if (e.getGMMethod() == null) {
        return Result.error("MISSING_METHOD", "Event ID " + e.getId() + " is missing GM-method.");
      }
      if (e.getGMMethod().getGMLMSR() == null) {
        return Result.error("INVALID_METHOD", "Event ID " + e.getId() + " must use LMSR trading method in Exercise 1.");
      }
      var b = e.getGMMethod().getGMLMSR().getB();
      if (b <= 0) {
        return Result.error(
            "INVALID_LIQUIDITY",
            "Event ID " + e.getId() + " has invalid liquidity b=" + b + ". b must be a positive integer (> 0).");
      }
    }

    return Result.ok();
  }
}

