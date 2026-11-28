package cookbook;

import java.io.IOException;
import java.io.UncheckedIOException;
import javafx.animation.FadeTransition;
import javafx.animation.ParallelTransition;
import javafx.animation.RotateTransition;
import javafx.fxml.FXMLLoader;
import javafx.scene.Group;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.text.Font;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import javafx.util.Duration;

/**
 * Animated start screen that leads to the login page. Pressing Enter skips the animation.
 */
public class SplashScreen {

  private static final double WIDTH = 1280;
  private static final double HEIGHT = 720;

  private final Stage stage;
  private boolean loginShown;

  public SplashScreen(Stage stage) {
    this.stage = stage;
  }

  /**
   * Shows the splash screen and switches to the login page when the animation ends.
   */
  public void show() {
    ImageView logo = new ImageView(Images.bundled("Logo2.png"));
    logo.setX(470);
    logo.setY(100);
    logo.setFitWidth(300);
    logo.setPreserveRatio(true);

    Text welcome = new Text(400, 500, "Welcome to the cookbook app!");
    welcome.setFont(new Font(30));

    FadeTransition logoFade = new FadeTransition(Duration.seconds(3), logo);
    logoFade.setFromValue(0);
    logoFade.setToValue(1);

    RotateTransition logoSpin = new RotateTransition(Duration.seconds(2), logo);
    logoSpin.setByAngle(720);
    logoSpin.setCycleCount(2);

    FadeTransition textFade = new FadeTransition(Duration.seconds(2), welcome);
    textFade.setFromValue(0);
    textFade.setToValue(1);
    textFade.setCycleCount(2);
    textFade.setAutoReverse(true);

    ParallelTransition intro = new ParallelTransition(logoFade, logoSpin, textFade);
    intro.setOnFinished(event -> showLogin());

    Scene scene = new Scene(new Group(logo, welcome), WIDTH, HEIGHT);
    scene.setOnKeyPressed(key -> {
      if (key.getCode() == KeyCode.ENTER) {
        intro.stop();
        showLogin();
      }
    });

    stage.getIcons().add(Images.bundled("HomeButton.png"));
    stage.setTitle("CookBook");
    stage.setResizable(false);
    stage.setScene(scene);
    stage.show();
    intro.play();
  }

  private void showLogin() {
    if (loginShown) {
      return;
    }
    loginShown = true;

    try {
      Parent root = FXMLLoader.load(getClass().getResource("Login.fxml"));
      stage.setScene(new Scene(root, WIDTH, HEIGHT));
    } catch (IOException e) {
      throw new UncheckedIOException("Could not load the login page", e);
    }
  }
}
