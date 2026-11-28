package cookbook;

import javafx.animation.ScaleTransition;
import javafx.scene.control.Button;
import javafx.util.Duration;

/**
 * Adds a grow-on-hover animation to buttons.
 */
public class AnimationButton {
  

  /**
   * Method responsible for setting the predefined animation to a button.
   *
   * @params b - the node of class Button to set the animation to.
   */
  public void setAnimation(Button b) {

    ScaleTransition scaleIn = new ScaleTransition(Duration.seconds(0.2), b);
    scaleIn.setToX(1.2);
    scaleIn.setToY(1.2);
    
    ScaleTransition scaleOut = new ScaleTransition(Duration.seconds(0.2), b);
    scaleOut.setToX(1.0);
    scaleOut.setToY(1.0);
    
    b.setOnMouseEntered(event -> {
      scaleIn.playFromStart();
    });
    
    b.setOnMouseExited(event -> {
      scaleOut.playFromStart();
    });
  }
}
