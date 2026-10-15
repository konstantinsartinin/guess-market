package market.guess.ui.desktop.controllers;

import javafx.application.Platform;
import javafx.collections.ListChangeListener;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import market.guess.model.chat.ChatMessageDTO;
import market.guess.ui.desktop.AppState;

public class ChatPanelController {
  private static final int MAX_LENGTH = 500;

  private AppState state;

  @FXML private ScrollPane scroll;
  @FXML private VBox messages;
  @FXML private TextField input;

  public void init(AppState state) {
    this.state = state;
    state
        .getChat()
        .addListener(
            (ListChangeListener<ChatMessageDTO>)
                c -> {
                  while (c.next()) {
                    for (var message : c.getAddedSubList()) {
                      messages.getChildren().add(row(message));
                    }
                  }
                  Platform.runLater(() -> scroll.setVvalue(1.0));
                });
  }

  private Node row(ChatMessageDTO message) {
    var mine = message.sender().equalsIgnoreCase(state.getSessionUser());
    var head = new Label(message.sender() + "  " + message.at());
    head.getStyleClass()
        .addAll("gm-text-xs", "gm-font-semibold", mine ? "gm-text-accent" : "gm-text-ink2");
    var text = new Label(message.text());
    text.setWrapText(true);
    text.getStyleClass().addAll("gm-text-base", "gm-text-ink");
    return new VBox(2, head, text);
  }

  @FXML
  private void handleSend() {
    var text = input.getText().trim();
    if (text.isEmpty()) {
      return;
    }
    state.sendChat(text.length() > MAX_LENGTH ? text.substring(0, MAX_LENGTH) : text);
    input.clear();
  }
}
