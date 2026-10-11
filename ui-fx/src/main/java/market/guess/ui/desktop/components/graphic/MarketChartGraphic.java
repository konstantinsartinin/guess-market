package market.guess.ui.desktop.components.graphic;

import static market.guess.ui.desktop.components.graphic.GraphicHelper.at;
import static market.guess.ui.desktop.components.graphic.GraphicHelper.dot;
import static market.guess.ui.desktop.components.graphic.GraphicHelper.eased;
import static market.guess.ui.desktop.components.graphic.GraphicHelper.initBox;
import static market.guess.ui.desktop.components.graphic.GraphicHelper.place;
import static market.guess.ui.desktop.components.graphic.GraphicHelper.span;
import static market.guess.ui.desktop.components.graphic.GraphicHelper.styled;
import static market.guess.ui.desktop.components.graphic.GraphicHelper.wrap;

import java.util.function.DoubleConsumer;
import javafx.scene.Group;
import javafx.scene.layout.Pane;
import javafx.scene.shape.CubicCurveTo;
import javafx.scene.shape.Line;
import javafx.scene.shape.MoveTo;
import javafx.scene.shape.Path;
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.text.Text;
import javafx.scene.transform.Scale;

/**
 * Empty-state market chart decorative graphic.
 * Authored in 240x130 viewBox, then scaled to 300x162 display size.
 */
public final class MarketChartGraphic {
  public static final double VIEW_SCALE = 1.25;

  /** Cubic control net: p0, c1, c2, p3. Both curves leave the 0.50 midline together. */
  public static final double[] YES_CURVE = {22, 66, 96, 64, 150, 22, 224, 22};
  public static final double[] NO_CURVE = {22, 66, 96, 68, 150, 110, 224, 110};

  private MarketChartGraphic() {}

  public static Graphic create() {
    return build(new Pane());
  }

  public static Graphic build(Pane pane) {
    var yes = curve(YES_CURVE, "gm-anim-curve-yes");
    var no = curve(NO_CURVE, "gm-anim-curve-no");
    var yesDot = dot(4, "gm-anim-dot-yes");
    var noDot = dot(4, "gm-anim-dot-no");
    var tickHi = tickLabel("1.0", 24);
    var tickLo = tickLabel("0.0", 114);

    var art =
        new Group(
            rule(20, false),
            rule(65, true),
            rule(110, false),
            styled(new Line(18, 14, 18, 116), "gm-anim-rule"),
            tickHi,
            tickLo,
            yes,
            no,
            yesDot,
            noDot);
    art.getTransforms().add(new Scale(VIEW_SCALE, VIEW_SCALE));

    DoubleConsumer render =
        p -> {
          double draw = eased(span(p, 0, .55));
          yes.setStrokeDashOffset(300 * (1 - draw));
          no.setStrokeDashOffset(300 * (1 - draw));
          place(yesDot, rideCurve(YES_CURVE, draw));
          place(noDot, rideCurve(NO_CURVE, draw));
          double dotFade = at(p, 0, 0, .08, 1);
          yesDot.setOpacity(dotFade);
          noDot.setOpacity(dotFade);
          tickHi.setOpacity(tickOpacity(p));
          tickLo.setOpacity(tickOpacity(wrap(p - .11)));
        };
    initBox(pane, art, 300, 162, "gm-anim-market-chart");
    return new Graphic(pane, render);
  }

  private static Path curve(double[] c, String styleClass) {
    var path =
        new Path(new MoveTo(c[0], c[1]), new CubicCurveTo(c[2], c[3], c[4], c[5], c[6], c[7]));
    path.setFill(null);
    path.setStrokeWidth(2.5);
    path.setStrokeLineCap(StrokeLineCap.ROUND);
    // Curve length is ~210, so a 300 dash covers the whole path with room to spare.
    path.getStrokeDashArray().setAll(300.0, 300.0);
    return styled(path, styleClass);
  }

  /**
   * The cubic's {x, y} at parameter {@code t}.
   */
  public static double[] rideCurve(double[] c, double t) {
    double u = 1 - t;
    double b0 = u * u * u;
    double b1 = 3 * u * u * t;
    double b2 = 3 * u * t * t;
    double b3 = t * t * t;
    return new double[] {
      b0 * c[0] + b1 * c[2] + b2 * c[4] + b3 * c[6], b0 * c[1] + b1 * c[3] + b2 * c[5] + b3 * c[7]
    };
  }

  private static Line rule(double y, boolean dashed) {
    var line = new Line(18, y, 228, y);
    if (dashed) {
      line.getStrokeDashArray().setAll(3.0, 4.0);
    }
    return styled(line, "gm-anim-rule");
  }

  private static Text tickLabel(String s, double baseline) {
    var text = new Text(0, baseline, s);
    return styled(text, "gm-anim-tick");
  }

  /** Axis labels breathe between 25% and 70% opacity. */
  private static double tickOpacity(double p) {
    return .25 + .45 * (1 - Math.abs(2 * p - 1));
  }
}
