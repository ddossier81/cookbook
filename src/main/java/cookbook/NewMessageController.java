package cookbook;

import cookbook.backend.Recipe;
import cookbook.backend.Sending;
import java.net.URL;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.ResourceBundle;
import java.util.stream.Collectors;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;

/**
 * Controller for the page where a recipe is shared with another user.
 */
public class NewMessageController implements Initializable {

  public Button sendButton;
  @FXML
  private ComboBox<String> comboBox;
  @FXML
  private TextArea messageTextArea;
  @FXML private Label errorLabel;
  private ButtonEvents buttonEv = new ButtonEvents();
  private String username;
  private String recipeId;
  private Recipe tools = new Recipe();
  private AnimationButton animation = new AnimationButton();
  @FXML private Button backButton;

  

  /**
   * Method adds users to checkbox and omits the current user's username from the choices.
   *
   */
  public void setUname(String username) {
    try {
      this.username = username;
      animation.setAnimation(backButton);
      Sending sender = new Sending();
      String[] users = sender.retrieveUsers(this.username);
      comboBox.getItems().addAll(users);
    } catch (SQLException e) {
      System.err.println("Something went wrong when"
                       + "retrieving users for the checkbox:\n" + e.getMessage());
    }
  }

  /**
   * Method that goes back.

   * @param event is the action event.
   */
  @FXML
  public void back(ActionEvent event) {
    String recipeName = null;
    ResultSet res = tools.searchById(this.recipeId);
    
    try {
      while (res.next()) {
        recipeName = res.getString("name");
      }
    } catch (SQLException e) {
      System.err.println("Something went wrong when going back to the"
                       + "recipe page from the messages:\n" + e.getMessage());
    }

    if (recipeName != null) {
      buttonEv.recipe(username, recipeName, event);
    }
  }

  public void setRecipeId(String id) {
    this.recipeId = id;
  }

  /**
   * Method to send the message when butto is clicked.

   * @param event is the action event
   * @throws SQLException is the exception
   */
  @FXML
  public void sendButtonClicked(ActionEvent event) throws SQLException {
    Recipe tools = new Recipe();
    String recipientUsername = comboBox.getEditor().getText();
    String message = messageTextArea.getText().strip();
    Sending backend = new Sending();
    int result = backend.addMessage(this.username, recipientUsername, message, this.recipeId);
    if (result == 1) {
      String recipeName = null;
      ResultSet recipe = tools.searchById(recipeId);

      while (recipe.next()) {
        recipeName = recipe.getString("name");
      }
      
      if (recipeName != null) {
        buttonEv.recipe(this.username, recipeName, event);
        return;
      }
      errorLabel.setText("Error");
    } else {
      errorLabel.setText("Error");
    }
  }

  public String getUsername() {
    return this.username;
  }

  @Override
  public void initialize(URL location, ResourceBundle resources) {
    Sending sender = new Sending();
    try {
      String[] users = sender.retrieveUsers(this.username);
      comboBox.getItems().addAll(users);
    } catch (SQLException e) {
      throw new RuntimeException(e);
    }
  }

  /**
   * Method that handles the messages.

   * @param keyEvent is the key event
   * @throws SQLException is the exception
   */
  public void handler(javafx.scene.input.KeyEvent keyEvent) throws SQLException {
    Sending sender = new Sending();
    String searchText = comboBox.getEditor().getText();
    if (!searchText.isEmpty()) {
      List<String> filteredList = comboBox.getItems().stream()
              .filter(item -> item.toLowerCase().contains(searchText.toLowerCase()))
              .collect(Collectors.toList());
      comboBox.getItems().setAll(filteredList);
      return;
    } 

    String[] users = sender.retrieveUsers(this.username);
    comboBox.getItems().setAll(users);
    comboBox.show();
  }
}
