package market.guess.api;

public record OptionStateDTO(String optionKey, String name, String price, long sharesOutstanding) {}
