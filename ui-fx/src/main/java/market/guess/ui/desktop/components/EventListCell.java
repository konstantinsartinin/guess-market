package market.guess.ui.desktop.components;

import javafx.scene.control.ContentDisplay;
import javafx.scene.control.ListCell;
import market.guess.ui.desktop.model.EventData;

public class EventListCell extends ListCell<EventData> {
  private final EventListItemView view = new EventListItemView();

  public EventListCell() {
    setContentDisplay(ContentDisplay.GRAPHIC_ONLY);
    selectedProperty().addListener((obs, wasSelected, isNowSelected) -> {
      if (getItem() != null) {
        view.update(getItem(), isNowSelected);
      }
    });
  }

  @Override
  protected void updateItem(EventData item, boolean empty) {
    super.updateItem(item, empty);
    if (empty || item == null) {
      setGraphic(null);
    } else {
      view.update(item, isSelected());
      setGraphic(view);
    }
  }
}
