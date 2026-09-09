package market.guess.ui.desktop.components.graphic;

import javafx.scene.layout.Pane;
import javafx.util.Duration;

/**
 * Coordinating entry point and facade for decorative animated graphics.
 */
public final class Motion {
  public static final Duration CYCLE = Graphic.CYCLE;

  public static final double[] YES_CURVE = MarketChartGraphic.YES_CURVE;
  public static final double[] NO_CURVE = MarketChartGraphic.NO_CURVE;
  public static final double[] SPARK = SparklineGraphic.SPARK;

  private Motion() {}

  // ---- Market Chart ------------------------------------------------------

  public static Graphic marketChart() {
    return MarketChartGraphic.create();
  }

  public static Graphic buildMarketChart(Pane pane) {
    return MarketChartGraphic.build(pane);
  }

  public static double[] rideCurve(double[] c, double t) {
    return MarketChartGraphic.rideCurve(c, t);
  }

  // ---- Equalizer ---------------------------------------------------------

  public static Graphic equalizer() {
    return EqualizerGraphic.create();
  }

  // ---- Sparkline ---------------------------------------------------------

  public static Graphic sparkline() {
    return SparklineGraphic.create();
  }

  public static double[] ridePolyline(double[] pts, double t) {
    return SparklineGraphic.ridePolyline(pts, t);
  }

  // ---- Animation Toggle --------------------------------------------------

  public static Graphic animationToggle() {
    return AnimationToggleGraphic.create();
  }

  // ---- Interpolation -----------------------------------------------------

  public static double at(double p, double... stops) {
    return GraphicHelper.at(p, stops);
  }
}
