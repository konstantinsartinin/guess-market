package market.guess.ui.desktop.model;

public record TradeRow(
    int n, String user, String option, boolean yesOption, int shares, String paid) {}
