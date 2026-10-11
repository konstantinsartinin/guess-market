package market.guess.ui.desktop.components.graphic;

import static market.guess.ui.desktop.components.graphic.GraphicHelper.at;
import static market.guess.ui.desktop.components.graphic.GraphicHelper.box;
import static market.guess.ui.desktop.components.graphic.GraphicHelper.styled;

import java.util.function.DoubleConsumer;
import javafx.scene.Group;
import javafx.scene.shape.Rectangle;

/**
 * Events tab LIVE pill equalizer graphic.
 */
public final class EqualizerGraphic {
  public static final double BAR_H = 12;

  private EqualizerGraphic() {}

  public static Graphic create() {
    var bars = new Rectangle[3];
    for (int i = 0; i < bars.length; i++) {
      var bar = new Rectangle(i * 6, 0, 4, BAR_H);
      bar.setArcWidth(2);
      bar.setArcHeight(2);
      bars[i] = styled(bar, "gm-anim-bar");
    }
    DoubleConsumer render =
        p -> {
          // Three offset loops: order flow arriving. The final frame leaves all three legible.
          bar(bars[0], at(p, 0, .35, .30, 1, .60, .6, 1, .35));
          bar(bars[1], at(p, 0, .8, .25, .3, .70, 1, 1, .8));
          bar(bars[2], at(p, 0, .55, .45, 1, .80, .4, 1, .55));
        };
    return new Graphic(box(new Group(bars), 16, BAR_H, "gm-anim-equalizer"), render);
  }

  /** Grows the bar from a bottom origin — JavaFX scaleY would pivot at the centre. */
  private static void bar(Rectangle r, double scale) {
    r.setHeight(BAR_H * scale);
    r.setY(BAR_H - BAR_H * scale);
  }
}
