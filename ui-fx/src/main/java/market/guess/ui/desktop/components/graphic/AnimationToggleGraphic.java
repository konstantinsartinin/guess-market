package market.guess.ui.desktop.components.graphic;

import static market.guess.ui.desktop.components.graphic.GraphicHelper.box;
import static market.guess.ui.desktop.components.graphic.GraphicHelper.styled;

import java.util.function.DoubleConsumer;
import javafx.scene.Group;
import javafx.scene.shape.Circle;
import javafx.scene.shape.SVGPath;
import javafx.util.Duration;

/**
 * Spinny graphic for the animation toggle button.
 * Renders a kinetic 4-blade turbine / pinwheel that spins continuously when active,
 * and rests stationary at 0 degrees when inactive.
 */
public final class AnimationToggleGraphic {
  private static final Duration CYCLE = Duration.seconds(2.4);

  private static final String BLADES_PATH =
      "M 10 10 L 10 2 A 8 8 0 0 1 15.65 4.35 Q 12 8 10 10 Z "
          + "M 10 10 L 18 10 A 8 8 0 0 1 15.65 15.65 Q 12 12 10 10 Z "
          + "M 10 10 L 10 18 A 8 8 0 0 1 4.35 15.65 Q 8 12 10 10 Z "
          + "M 10 10 L 2 10 A 8 8 0 0 1 4.35 4.35 Q 8 8 10 10 Z";

  private AnimationToggleGraphic() {}

  public static Graphic create() {
    var blades = styled(new SVGPath(), "gm-anim-spinner");
    blades.setContent(BLADES_PATH);

    var hub = styled(new Circle(10, 10, 2.2), "gm-anim-spinner-hub");

    var art = new Group(blades, hub);

    DoubleConsumer render =
        p -> {
          // Seamless continuous 360-degree rotation when active; rests at 0 when stopped
          art.setRotate(p >= 1.0 ? 0.0 : p * 360.0);
        };

    return new Graphic(box(art, 20, 20, "gm-anim-toggle-graphic"), render, CYCLE);
  }
}
