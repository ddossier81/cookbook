package cookbook;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.stage.Stage;

/**
 * Controller class for help page.
 */
public class HelpBrowseController {
  private Stage stage;
  private Scene scene;
  private Parent root;
  private String username;
  private ButtonEvents events = new ButtonEvents();
  private AnimationButton animation = new AnimationButton();

  @FXML
  private Button browseButton;

  @FXML
  private Button homeButton;

  @FXML
  private Button favesButton;

  @FXML
  private Button addButton;

  @FXML
  private Button dinnerButton;

  @FXML
  private Button messageButton;

  @FXML
  private Button backButton;


  /**
   * Initializes the page.

   * @param username Passes username to the method.
   */
  public void initialize(String username) {
    animation.setAnimation(homeButton);
    animation.setAnimation(favesButton);
    animation.setAnimation(addButton);
    animation.setAnimation(dinnerButton);
    animation.setAnimation(browseButton);
    animation.setAnimation(messageButton);
    animation.setAnimation(backButton);
  }

  public void setUname(String username) {
    this.username = username;
  }

  /**
   * Loads the scene.

   * @param e Event.
   * @param loader Loads the FXML.
   */
  public void showScene(ActionEvent e, FXMLLoader loader) {
    stage = (Stage) ((Node) e.getSource()).getScene().getWindow();
    scene = new Scene(root);
    stage.setScene(scene);
    stage.show();
  }

  public FXMLLoader load(String pathToFile) {
    return new FXMLLoader(getClass().getResource(pathToFile));
  }

  public void back(ActionEvent e) { 
    events.backHelp(this.username, e);
  }

  public void home(ActionEvent e) { 
    events.home(this.username, e);
  }

  public void browse(ActionEvent e) { 
    events.browse(this.username, e);
  }

  public void faves(ActionEvent e) { 
    events.faves(this.username, e);
  }

  public void add(ActionEvent e) { 
    events.add(this.username, e);
  }

  public void dinner(ActionEvent e) { 
    events.dinner(this.username, e);
  }

  public void message(ActionEvent e) { 
    events.message(this.username, e);
  }
}
