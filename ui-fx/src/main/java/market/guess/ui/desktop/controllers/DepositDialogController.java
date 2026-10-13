package market.guess.ui.desktop.controllers;

import java.math.BigDecimal;
import java.util.function.Consumer;
import javafx.css.PseudoClass;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;

public class DepositDialogController {
  private static final PseudoClass ERROR = PseudoClass.getPseudoClass("error");

  private Runnable onCancel;
  private Consumer<String> onConfirm;

  @FXML private TextField amountField;
  @FXML private Button confirmBtn;

  @FXML
  private void initialize() {
    amountField
        .textProperty()
        .addListener(
            (obs, o, n) -> {
              confirmBtn.setDisable(!isValid(n));
              amountField.pseudoClassStateChanged(ERROR, !n.isBlank() && !isValid(n));
            });
  }

  static boolean isValid(String amount) {
    try {
      return new BigDecimal(amount.trim()).signum() > 0;
    } catch (NumberFormatException e) {
      return false;
    }
  }

  public void setOnCancel(Runnable onCancel) {
    this.onCancel = onCancel;
  }

  public void setOnConfirm(Consumer<String> onConfirm) {
    this.onConfirm = onConfirm;
  }

  public void reset() {
    amountField.clear();
    amountField.requestFocus();
  }

  @FXML
  private void handleCancel() {
    if (onCancel != null) {
      onCancel.run();
    }
  }

  @FXML
  private void handleConfirm() {
    if (onConfirm != null && isValid(amountField.getText())) {
      onConfirm.accept(amountField.getText().trim());
    }
  }
}
