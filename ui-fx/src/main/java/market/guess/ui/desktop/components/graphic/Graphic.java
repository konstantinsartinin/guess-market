package market.guess.ui.desktop.components.graphic;

import java.util.function.DoubleConsumer;
import javafx.animation.Animation;
import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.beans.property.DoubleProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.scene.layout.Pane;
import javafx.util.Duration;

/**
 * Runtime wrapper for an animated decorative graphic driven by a periodic timeline.
 */
public class Graphic {
  public static final Duration CYCLE = Duration.seconds(3.6);

  public final Pane node;

  public Pane getNode() {
    return node;
  }

  private final DoubleConsumer render;
  private final DoubleProperty progress = new SimpleDoubleProperty(1);
  private final Timeline timeline;

  public Graphic(Pane node, DoubleConsumer render) {
    this(node, render, CYCLE);
  }

  public Graphic(Pane node, DoubleConsumer render, Duration cycle) {
    this.node = node;
    this.render = render;
    progress.addListener((obs, old, val) -> render.accept(val.doubleValue()));
    timeline =
        new Timeline(
            new KeyFrame(Duration.ZERO, new KeyValue(progress, 0.0, Interpolator.LINEAR)),
            new KeyFrame(cycle, new KeyValue(progress, 1.0, Interpolator.LINEAR)));
    timeline.setCycleCount(Animation.INDEFINITE);
    render.accept(1);
  }

  public void setPlaying(boolean playing) {
    if (playing == (timeline.getStatus() == Animation.Status.RUNNING)) {
      return;
    }
    timeline.stop();
    if (playing) {
      timeline.playFromStart();
    } else {
      render.accept(1);
    }
  }

  public Timeline getTimeline() {
    return timeline;
  }

  public DoubleProperty progressProperty() {
    return progress;
  }
}
