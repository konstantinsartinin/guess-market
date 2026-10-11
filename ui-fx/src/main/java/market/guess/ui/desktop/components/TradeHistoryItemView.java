package market.guess.ui.desktop.components;

import javafx.css.PseudoClass;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import market.guess.ui.desktop.model.TradeRow;
import market.guess.ui.desktop.util.Views;

public class TradeHistoryItemView extends HBox {
  private static final PseudoClass YES_STATE = PseudoClass.getPseudoClass("yes");
  private static final PseudoClass NO_STATE = PseudoClass.getPseudoClass("no");

  @FXML private Label numLabel;
  @FXML private Label userLabel;
  @FXML private Label optionLabel;
  @FXML private Label sharesLabel;
  @FXML private Label paidLabel;

  public TradeHistoryItemView() {
    Views.loadRoot(this, "trade_history_item.fxml");
  }

  public TradeHistoryItemView(TradeRow t) {
    this();
    update(t);
  }

  public void update(TradeRow t) {
    numLabel.setText("#" + t.n());
    userLabel.setText(t.user());
    optionLabel.setText(t.option());
    optionLabel.pseudoClassStateChanged(YES_STATE, t.yesOption());
    optionLabel.pseudoClassStateChanged(NO_STATE, !t.yesOption());
    sharesLabel.setText(t.shares() + " shares");
    paidLabel.setText(t.paid());
  }
}
