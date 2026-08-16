package market.guess.api;

import java.time.Instant;

public final class Result<T> {
  private final boolean success;
  private final String message;
  private final T data;
  private final Instant timeStamp;

  private Result(boolean success, String message, T data) {
    this.success = success;
    this.message = message;
    this.data = data;
    this.timeStamp = Instant.now();
  }

  public static <T> Result<T> ok() {
    return new Result<T>(true, "Operation successful", null);
  }

  public static <T> Result<T> ok(T data) {
    return new Result<>(true, "Operation successful", data);
  }

  public static <T> Result<T> error(String message, T data) {
    return new Result<>(false, message, data);
  }

  public static <T> Result<T> error(String message) {
    return new Result<>(false, message, null);
  }

  public boolean isSuccess() {
    return success;
  }

  public String getMessage() {
    return message;
  }

  public T getData() {
    return data;
  }

  public Instant getTimestamp() {
    return timeStamp;
  }
}
