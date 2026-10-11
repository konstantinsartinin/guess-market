package market.guess.ui.desktop.components.graphic;

import static market.guess.ui.desktop.components.graphic.GraphicHelper.at;
import static market.guess.ui.desktop.components.graphic.GraphicHelper.box;
import static market.guess.ui.desktop.components.graphic.GraphicHelper.dot;
import static market.guess.ui.desktop.components.graphic.GraphicHelper.eased;
import static market.guess.ui.desktop.components.graphic.GraphicHelper.place;
import static market.guess.ui.desktop.components.graphic.GraphicHelper.span;
import static market.guess.ui.desktop.components.graphic.GraphicHelper.styled;

import java.util.function.DoubleConsumer;
import javafx.scene.Group;
import javafx.scene.shape.Polyline;
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.shape.StrokeLineJoin;

/**
 * Users tab balance sparkline graphic.
 */
public final class SparklineGraphic {
  public static final double[] SPARK = {2, 20, 14, 16, 26, 22, 38, 11, 50, 14, 62, 5};

  private SparklineGraphic() {}

  public static Graphic create() {
    var line = new Polyline(SPARK);
    line.setFill(null);
    line.setStrokeWidth(2);
    line.setStrokeLineCap(StrokeLineCap.ROUND);
    line.setStrokeLineJoin(StrokeLineJoin.ROUND);
    line.getStrokeDashArray().setAll(120.0, 120.0);
    styled(line, "gm-anim-spark");

    var dot = dot(2.8, "gm-anim-spark-dot");

    DoubleConsumer render =
        p -> {
          double draw = eased(span(p, 0, .70));
          line.setStrokeDashOffset(120 * (1 - draw));
          dot.setOpacity(at(p, 0, 0, .07, 1));
          place(dot, ridePolyline(SPARK, draw));
        };
    return new Graphic(box(new Group(line, dot), 64, 28, "gm-anim-sparkline"), render);
  }

  /** The polyline's {x, y} at arc-length fraction {@code t}, so the dot sits on the drawn tip. */
  public static double[] ridePolyline(double[] pts, double t) {
    double total = 0;
    for (int i = 2; i < pts.length; i += 2) {
      total += Math.hypot(pts[i] - pts[i - 2], pts[i + 1] - pts[i - 1]);
    }
    double target = total * t;
    for (int i = 2; i < pts.length; i += 2) {
      double seg = Math.hypot(pts[i] - pts[i - 2], pts[i + 1] - pts[i - 1]);
      if (target <= seg || i == pts.length - 2) {
        double f = seg <= 0 ? 1 : Math.min(target / seg, 1);
        return new double[] {
          pts[i - 2] + f * (pts[i] - pts[i - 2]), pts[i - 1] + f * (pts[i + 1] - pts[i - 1])
        };
      }
      target -= seg;
    }
    return new double[] {pts[0], pts[1]};
  }
}
