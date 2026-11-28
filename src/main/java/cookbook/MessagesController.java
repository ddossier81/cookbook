package cookbook;

import cookbook.backend.Recipe;
import cookbook.backend.User;
import java.io.IOException;
import java.sql.ResultSet;
import java.util.HashMap;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.paint.Color;
import javafx.scene.text.Text;
import javafx.stage.Stage;

/**
 * Controller for the inbox page.
 */
public class MessagesController {

  private String username;
  private ButtonEvents events = new ButtonEvents();
  private User user = new User();
  private Recipe recipe = new Recipe();
  private ObservableList<String> msg = FXCollections.observableArrayList();
  private HashMap<String, Integer> seenMap = new HashMap<String, Integer>();
  private HashMap<String, Integer> messageInfo = new HashMap<String, Integer>();
  private HashMap<Integer, Integer> messageIdrecipeId = new HashMap<Integer, Integer>();
  private AnimationButton animation = new AnimationButton();

  @FXML private Button browseButton;
  @FXML private Button homeButton;
  @FXML private Button favesButton;
  @FXML private Button addButton;
  @FXML private Button helpButton;
  @FXML private Button dinnerButton;


  @FXML
  private Text messageText;

  @FXML
  private ListView<String> messages = new ListView<String>(msg);


  /**
   * Method to display messages for a specific user.
   */
  public void displayMessages(String username) {
    ResultSet rs = user.getNewMessages(username);
    try {
      while (rs.next()) {
        String message = rs.getString("sender") + " sent you the recipe: '" 
              + recipe.searchByIdString(rs.getString("recipe_id"))
              + "' with message: '" + rs.getString("message") + "'";
        int seen = rs.getInt("seen");
        Integer messageId = rs.getInt("messageID");
        Integer recipeId = rs.getInt("recipe_id");
        messageInfo.put(message, messageId);
        messageIdrecipeId.put(messageId, recipeId);
        if (seen == 0) {
          seenMap.put(message, 0);
        } else {
          seenMap.put(message, 1);
        }
        messages.getItems().addAll(message);
      }
      messages.setCellFactory(lv -> new ListCell<String>() {
        {
          setWrapText(true);
        }

        @Override
        protected void updateItem(String item, boolean empty) {
          super.updateItem(item, empty);
          if (item == null || empty) {
            setText(null);
            setStyle(null);
          } else {
            setText(item);
            int seen = seenMap.get(item);

            if (seen == 0) {
              setStyle("-fx-background-color: #f0fff0; "
                  + "-fx-background-insets: 0; -fx-background-radius: 0; -fx-padding: 5px;");
              Text newText = new Text("New!");
              newText.setFill(Color.RED);
              setText(item + " ");
              setGraphic(newText);
            } else {
              setStyle(null);
              setEffect(null);
              setText(item);
              setGraphic(null);
            }
            setOnMouseClicked(event -> {
              promptRecipe();
              setStyle(null);
              setEffect(null);
              setText(item);
              setGraphic(null);
              seenMap.replace(item, 0, 1);
              readMessage(item);
            });
          }
        }
      });
    } catch (Exception e) {
      e.printStackTrace();
    }
  }

  /**
   * Method gives the user a prompt about what to do with the message.
   */
  public void promptRecipe() {
    String message = messages.getSelectionModel().getSelectedItem();
    ButtonType button1 = new ButtonType("Yes!");
    ButtonType button2 = new ButtonType("Reply to message");
    ButtonType button3 = new ButtonType("No");
    ButtonType button4 = new ButtonType("Delete message");
    Alert albert = new Alert(AlertType.NONE, "Would you like to go to the recipe?\n\n", 
        button1, button2, button3, button4);
    // Handle button click events
    albert.showAndWait().ifPresent(response -> {
      if (response == button1) {
        goToRecipe();
      } else if (response == button2) {
        Integer messageId = messageInfo.get(message);
        openThread(message, messageIdrecipeId.get(messageId));
      } else if (response == button3) {
        //if the user clicks no, nothing will happen and the pop-up will go away
      } else if (response == button4) {
        deleteMessage();
      }
    });
  }

  /**
   * Method to handle the deletion of a message if user clicks button4.
   */
  public void deleteMessage() {
    String message = messages.getSelectionModel().getSelectedItem();
    messages.getItems().remove(messages.getSelectionModel().getSelectedItem());
    int messageId = messageInfo.get(message);
    user.deleteMessage(messageId);
  }

  /**
   * Method takes user to the recipe page.
   */
  public void goToRecipe() {
    String output = messages.getSelectionModel()
        .getSelectedItem().replaceAll("^.*?'(.*?)'.*?$", "$1");
    events.recipeNoEvent(this.username, output, messages.getScene().getWindow());
  }


  /**
   * Method that opens a thread with the selected message.
   *
   * @param message the message from which to open the thread
   * @param recipeId the recipeid which the message is related to
   */
  public void openThread(String message, Integer recipeId) {
    // Create a new stage for the messaging page
    String[] msgInfo = message.split(" ");
    Stage messagingStage = new Stage();
    messagingStage.setTitle("Conversation with " + msgInfo[0]);

    try {
      // Load the messaging page FXML file
      FXMLLoader loader = new FXMLLoader(getClass().getResource("Thread.fxml"));
      Parent root = loader.load();

      // Get the controller for the messaging page
      ThreadController controller = loader.getController();
      controller.setParams(messages.getScene().getWindow(), 
          message, username, msgInfo[0], recipeId);


      // Create a new scene and set it on the stage
      Scene scene = new Scene(root);
      messagingStage.setScene(scene);

      // Show the messaging page
      messagingStage.show();
    } catch (IOException e) {
      e.printStackTrace();
    }
  }


  /**
   * Method to 'read a message'.
   *
   * @param item String of the whole message
   */
  public void readMessage(String item) {

    try {
      user.readMessage(messageInfo.get(item));
    } catch (Exception e) {
      System.err.println("Something went wrong when changing the message's 'seen' status:\n" 
          + e.getMessage());
    }

  }


  /**
   * Method to animate all the buttons, set the username and display the user messages.
   *
   * @param username the current user
   */
  public void setUname(String username) {
    animation.setAnimation(homeButton);
    animation.setAnimation(favesButton);
    animation.setAnimation(addButton);
    animation.setAnimation(browseButton);
    animation.setAnimation(helpButton);
    animation.setAnimation(dinnerButton);
    this.username = username;
    displayMessages(username);
  }

  public void newMessage(ActionEvent e) {
    events.newMessage(this.username, e);
  }

  public void browse(ActionEvent e) {
    events.browse(this.username, e);
  }

  public void dinner(ActionEvent e) {
    events.dinner(this.username, e);
  }

  public void home(ActionEvent e) {
    events.home(this.username, e);
  }

  public void faves(ActionEvent e) {
    events.faves(this.username, e);
  }

  public void add(ActionEvent e) {
    events.add(this.username, e);
  }

  public void help(ActionEvent e) { 
    events.help(this.username, e); 
  }
}
