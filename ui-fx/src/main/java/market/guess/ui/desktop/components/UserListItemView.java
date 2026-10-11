package market.guess.ui.desktop.components;

import javafx.css.PseudoClass;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import market.guess.ui.desktop.model.UserData;
import market.guess.ui.desktop.util.Format;
import market.guess.ui.desktop.util.Views;

public class UserListItemView extends HBox {
  private static final PseudoClass NEGATIVE = PseudoClass.getPseudoClass("negative");

  @FXML private Label nameLabel;
  @FXML private Label roleLabel;
  @FXML private Label balanceLabel;

  public UserListItemView() {
    Views.loadRoot(this, "user_list_item.fxml");
  }

  public UserListItemView(UserData u, boolean selected) {
    this();
    update(u, selected);
  }

  public void update(UserData u, boolean selected) {
    nameLabel.setText(u.name);
    roleLabel.setText(u.role);
    balanceLabel.setText(Format.money(u.balance));
    balanceLabel.pseudoClassStateChanged(NEGATIVE, u.balance.signum() < 0);
    Views.setSelected(this, selected);
  }
}
