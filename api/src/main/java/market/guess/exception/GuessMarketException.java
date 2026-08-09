package market.guess.exception;

public class GuessMarketException extends Exception {
  public GuessMarketException() {}

  public GuessMarketException(String message) {
    super(message);
  }

  public GuessMarketException(String message, Throwable cause) {
    super(message, cause);
  }
}
