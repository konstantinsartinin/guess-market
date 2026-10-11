package market.guess.ui.desktop.components.graphic;

import javafx.animation.Interpolator;
import javafx.scene.Node;
import javafx.scene.layout.Pane;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Shape;

/**
 * Shared utility functions for styling shapes, containers, and interpolation math.
 */
public final class GraphicHelper {
  private GraphicHelper() {}

  public static <T extends Shape> T styled(T shape, String styleClass) {
    shape.getStyleClass().add(styleClass);
    return shape;
  }

  public static Circle dot(double r, String styleClass) {
    return styled(new Circle(r), styleClass);
  }

  public static void place(Circle dot, double[] xy) {
    dot.setCenterX(xy[0]);
    dot.setCenterY(xy[1]);
  }

  public static Pane initBox(Pane pane, Node art, double w, double h, String styleClass) {
    pane.getChildren().setAll(art);
    pane.getStyleClass().add(styleClass);
    pane.setMinSize(w, h);
    pane.setPrefSize(w, h);
    pane.setMaxSize(w, h);
    return pane;
  }

  public static Pane box(Node art, double w, double h, String styleClass) {
    return initBox(new Pane(), art, w, h, styleClass);
  }

  public static double span(double p, double from, double to) {
    return Math.max(0, Math.min(1, (p - from) / (to - from)));
  }

  public static double eased(double t) {
    return Interpolator.EASE_BOTH.interpolate(0.0, 1.0, t);
  }

  public static double wrap(double p) {
    return p < 0 ? p + 1 : p;
  }

  public static double at(double p, double... stops) {
    for (int i = 2; i < stops.length; i += 2) {
      if (p <= stops[i]) {
        double width = stops[i] - stops[i - 2];
        double t = width <= 0 ? 1 : (p - stops[i - 2]) / width;
        return stops[i - 1] + t * (stops[i + 1] - stops[i - 1]);
      }
    }
    return stops[stops.length - 1];
  }
}
