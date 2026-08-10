package market.guess;

public interface InputProvider extends AutoCloseable {
  int nextInt();
}
