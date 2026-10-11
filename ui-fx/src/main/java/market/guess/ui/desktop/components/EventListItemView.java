package market.guess.ui.desktop.components;

import javafx.css.PseudoClass;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import market.guess.model.event.EventStatus;
import market.guess.model.event.MechanismType;
import market.guess.ui.desktop.model.EventData;
import market.guess.ui.desktop.util.Format;
import market.guess.ui.desktop.util.Views;

public class EventListItemView extends VBox {
  private static final PseudoClass ACTIVE = PseudoClass.getPseudoClass("active");
  private static final PseudoClass CLOSED = PseudoClass.getPseudoClass("closed");
  private static final PseudoClass IDLE = PseudoClass.getPseudoClass("idle");

  @FXML private Label numLabel;
  @FXML private Label titleLabel;
  @FXML private Label typeLabel;
  @FXML private Label statusLabel;
  @FXML private Label feeLabel;
  @FXML private Label contractLabel;

  public EventListItemView() {
    Views.loadRoot(this, "event_list_item.fxml");
  }

  public EventListItemView(EventData e, boolean selected) {
    this();
    update(e, selected);
  }

  public void update(EventData e, boolean selected) {
    numLabel.setText("#" + e.num);
    titleLabel.setText(e.name);
    typeLabel.setText(e.type == MechanismType.LMSR ? "LMSR" : "Order Book");

    statusLabel.setText(
        e.status == EventStatus.ACTIVE
            ? "ACTIVE"
            : e.status == EventStatus.SETTLED ? "CLOSED" : "IDLE");
    statusLabel.pseudoClassStateChanged(ACTIVE, e.status == EventStatus.ACTIVE);
    statusLabel.pseudoClassStateChanged(CLOSED, e.status == EventStatus.SETTLED);
    statusLabel.pseudoClassStateChanged(IDLE, e.status == EventStatus.DRAFT);

    feeLabel.setText(e.feeText());
    contractLabel.setText(Format.money(e.contract));
    Views.setSelected(this, selected);
  }
}
