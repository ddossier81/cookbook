package cookbook;

import cookbook.backend.DailySpecial;
import cookbook.backend.Rating;
import cookbook.backend.Recipe;
import cookbook.backend.User;
import java.io.IOException;
import java.sql.ResultSet;
import java.sql.SQLException;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.HBox;
import javafx.util.Duration;

/**
 * Controller class used for the user to login.
 */
public class LoginController {
  @FXML
  private TextField password;
  @FXML
  private TextField username;
  @FXML
  private Label notificationWrapper;
  @FXML
  private Button submitButton;
  @FXML
  private Label specialTitle;
  @FXML
  private Label specialDesc;
  @FXML
  private HBox ratingStars;
  private int dailyId;
  private ButtonEvents events = new ButtonEvents();

  public void initialize() {
    this.dailyId = this.getDailyRecipe();
    this.setDailyData();
  }

  /**
   * Returns the daily recipe.
   *
   * @return the integer ID of the daily recipe.
   */
  public int getDailyRecipe() {
    DailySpecial tools = new DailySpecial();
    int recipeId = tools.selectDailySpecial();
    return recipeId;
  }

  /**
   * Setting the data for the daily recipe.
   */
  public void setDailyData() {
    try {
      Recipe tools = new Recipe();
      ResultSet recipeData = tools.searchById(Integer.toString(dailyId));

      if (recipeData.next()) {
        this.specialTitle.setText(recipeData.getString("name"));
        this.specialDesc.setText("\"" + recipeData.getString("short_desc") + "\"");
      } else {
        throw new SQLException("Searching for recipe by id returned 0 rows. Expected 1.");
      }
      this.setRating();
    } catch (SQLException e) {
      System.err.println("Something went wrong when fetching the"
          + "recipe details:\n" + e.getMessage());
    }
  }

  /**
   * Sets the rating for the daily recipe.
   */
  public void setRating() {
    try {
      Rating tools = new Rating();
      Integer avg = tools.selectAvg(dailyId);

      if (avg == null) {
        throw new IllegalArgumentException(
          "Fetching average rating of a daily recipe returned null.");
      }

      for (Node img : this.ratingStars.getChildren()) {
        if ((this.ratingStars.getChildren().indexOf(img) + 1) <= avg && avg != 0) {
          ((ImageView) img)
              .setImage(new Image(getClass().getResource(
                "/images/FilledRatingButton.png").toString()));
        }
      }
    } catch (IllegalArgumentException e) {
      System.err.println("Something went wrong when selecting"
          + "the ratings of the daily recipe:\n" + e.getMessage());
    }

  }

  public void logIn(ActionEvent e) throws IOException {
    logInMethode(e);
  }

  /**
   * Checks if the key pressed is ENTER.
   *
   * @param e the key pressed
   */
  public void enterPressed(KeyEvent e) {
    if (e.getCode() == KeyCode.ENTER) {
      ActionEvent ae = new ActionEvent(e.getSource(), e.getTarget());
      logInMethode(ae);
    }
  }

  public String getUsername() {
    String user = this.username.getText().strip();
    return user;
  }

  public String getPassword() {
    String user = this.password.getText().strip();
    return user;
  }

  /**
   * Method used for users to login.
   *
   * @param e action event
   */
  public void logInMethode(ActionEvent e) {

    User user = new User();
    try {
      String field1 = getUsername();
      String field2 = getPassword();

      if ((field1 == "" || field1 == null) || (field2 == "" || field2 == null)) {
        this.notifyIncorrect("Please pass in all the credentials!");
      } else {
        String[] data = user.login(field1, field2);
        if (data == null) {
          this.notifyIncorrect("Unexpected error. Try again later.");
        } else {
          if (data[0] == null) {
            this.notifyIncorrect(" Incorrect username or password.  ");
          } else {
            events.home(field1, e);
          }
        }
      }
    } catch (Exception exception) {
      exception.printStackTrace();
    }
  }

  private void notifyIncorrect(String msg) {
    notificationWrapper.setVisible(true);
    this.submitButton.setDisable(true);
    notificationWrapper.setText(msg);

    Timeline timeline = new Timeline();
    KeyValue fadeOut = new KeyValue(notificationWrapper.opacityProperty(), 0);
    KeyFrame fadeOutFrame = new KeyFrame(Duration.seconds(2), fadeOut);
    timeline.getKeyFrames().add(fadeOutFrame);
    timeline.play();
    timeline.setOnFinished(event -> {
      this.submitButton.setDisable(false);
      notificationWrapper.setVisible(false);
      notificationWrapper.setOpacity(1);
    });
  }


}
