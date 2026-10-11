package market.guess.ui.desktop.components.graphic;

import javafx.scene.layout.Pane;

/**
 * Custom declarative JavaFX component for the empty-state decorative animated market chart.
 *
 * <p>Can be declared directly in FXML:
 *
 * <pre>{@code
 * <MarketChart fx:id="marketChart" />
 * }</pre>
 */
public class MarketChart extends Pane {
  private final Graphic graphic;

  public MarketChart() {
    this.graphic = MarketChartGraphic.build(this);
  }

  public void setPlaying(boolean playing) {
    graphic.setPlaying(playing);
  }

  public Graphic getGraphic() {
    return graphic;
  }
}
