package cookbook;

import cookbook.backend.Recipe;
import cookbook.backend.Sending;
import cookbook.backend.User;
import java.net.URL;
import java.sql.ResultSet;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ResourceBundle; 
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Text;
import javafx.scene.text.TextFlow;
import javafx.stage.Stage;
import javafx.stage.Window;


/**
 * Controller class for the thread page.
 */
public class ThreadController implements Initializable {
  private String username;
  private String correspondent;
  private String recipeId;
  private String recipeName;
  private String message;
  private User user = new User();
  private Recipe recipe = new Recipe();
  private ButtonEvents events = new ButtonEvents();
  private Window baseWindow;
  


  

  @FXML
  private AnchorPane messageContainer;

  @FXML
  public TextField messageField;

  @FXML
  private Button sendButton;

  @FXML
  private VBox vboxMain;

  @FXML
  private Label chatLabel;

  @FXML
  private ScrollPane spSub;

  @FXML
  private ScrollPane scrollMain;

  @Override
  public void initialize(URL location, ResourceBundle resources) {
    // Nothing to set up until setParams() provides the conversation.
  }

  /**
   * Sets the contructor.

   * @param w Window.
   * @param message Message.
   * @param username Username.
   * @param correspondent Correspondent.
   * @param recipeId RecipeId.
   */
  public void setParams(Window w, String message,
      String username, String correspondent, Integer recipeId) {
    this.username = username;
    this.recipeId = String.valueOf(recipeId);
    this.message = message;
    this.correspondent = correspondent;
    this.baseWindow = w;
    ResultSet rs = recipe.searchById(String.valueOf(recipeId));
    try {
      while (rs.next()) {
        recipeName = rs.getString("name");
      }
    } catch (Exception e) {
      System.err.println("Something went wrong when fetching the recipe by id:\n" + e.getMessage());
    }
    chatLabel.setText("Chat with " + correspondent + " about " + recipeName);
    populateMessages();
    spSub.applyCss();
    spSub.layout();
    spSub.setVvalue(spSub.getVmax());
  }

  /**
   * Populates the database with the messages.
   */
  public void populateMessages() {
    ResultSet rs = user.getMessagesFrom(username, correspondent, Integer.parseInt(recipeId));
    try {
      while (rs.next()) {
        String recipient = rs.getString("recipient");
        if (recipient.equals(username)) {
          HBox box = new HBox();
          box.setAlignment(Pos.CENTER_LEFT);
          box.setPadding(new Insets(5, 5, 5, 10));
          
          // Get the date of the message
          String dateTimeString = rs.getString("datetime_sent");
          // Parse the input string as LocalDateTime
          DateTimeFormatter inputFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
          LocalDateTime dateTime = LocalDateTime.parse(dateTimeString, inputFormatter);

          // Format the LocalDateTime as 'MMM d HH:mm'
          DateTimeFormatter outputFormatter = DateTimeFormatter.ofPattern("MMM d HH:mm");
          String formattedDateTime = dateTime.format(outputFormatter);

          // Create and style the timeSent Label
          Label timeSent = new Label(formattedDateTime);
          timeSent.setStyle("-fx-text-fill: gray;");
          timeSent.setAlignment(Pos.CENTER_LEFT);
          timeSent.setPadding(new Insets(10, 0, 0, 10));

          timeSent.setStyle("-fx-text-fill: gray;");
          timeSent.setAlignment(Pos.CENTER_LEFT);
          Text text = new Text(rs.getString("message"));
          TextFlow textFlow = new TextFlow(text);
          textFlow.setStyle(
              "-fx-text-fill: rgb(239, 242, 255);"
              + "-fx-background-color: rgb(15, 125, 242); -fx-background-radius: 20px;");
          textFlow.setPadding(new Insets(5, 10, 5, 10));
          text.setFill(Color.color(0.934, 0.945, 0.996));
          box.getChildren().addAll(textFlow, timeSent);
          vboxMain.getChildren().add(box);
        } else {
          HBox box = new HBox();
          box.setAlignment(Pos.CENTER_RIGHT);
          box.setPadding(new Insets(5, 5, 5, 10));

          // Get the date of the message
          String dateTimeString = rs.getString("datetime_sent");
          // Parse the input string as LocalDateTime
          DateTimeFormatter inputFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
          LocalDateTime dateTime = LocalDateTime.parse(dateTimeString, inputFormatter);

          // Format the LocalDateTime as 'MMM d HH:mm'
          DateTimeFormatter outputFormatter = DateTimeFormatter.ofPattern("MMM d HH:mm");
          String formattedDateTime = dateTime.format(outputFormatter);

          // Create and style the timeSent Label
          Label timeSent = new Label(formattedDateTime);
          timeSent.setStyle("-fx-text-fill: gray;");
          timeSent.setAlignment(Pos.CENTER_LEFT);
          timeSent.setPadding(new Insets(10, 10, 0, 0));

          timeSent.setStyle("-fx-text-fill: gray;");
          timeSent.setAlignment(Pos.CENTER_LEFT);
          Text text = new Text(rs.getString("message"));
          TextFlow textFlow = new TextFlow(text);
          textFlow.setStyle("-fx-text-fill: rgb(255, 255, 255);"
              + "-fx-background-color: rgb(45, 194, 72); -fx-background-radius: 20px;");
          textFlow.setPadding(new Insets(5, 10, 5, 10));
          text.setFill(Color.color(0.934, 0.945, 0.996));
          box.getChildren().addAll(timeSent, textFlow);
          vboxMain.getChildren().add(box);
        }
      }
    } catch (Exception e) {
      System.err.println("Something went wrong when populating messages:\n" + e.getMessage());
    }
  }

  /**
   * Handles replies.

   * @param event Event handler.
   */
  @FXML
  public void sendReply(ActionEvent event) {
    String messageSent = messageField.getText().strip();
    Sending sender = new Sending();
    if (messageSent.equals("")) {
      messageField.setPromptText("Message must not be empty!");
      return;
    } else {
      try {
        sender.addMessage(username, correspondent, messageSent, recipeId);
        messageField.clear();
        messageField.setPromptText("Message successfully sent!");
        HBox box = new HBox();
        Text text = new Text(messageSent);
        box.setAlignment(Pos.CENTER_RIGHT);
        box.setPadding(new Insets(5, 5, 5, 10));
        TextFlow textFlow = new TextFlow(text);
        textFlow.setPadding(new Insets(5, 10, 5, 10));
        text.setFill(Color.color(0.934, 0.945, 0.996));
        LocalDateTime currentDateTime = LocalDateTime.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MMM d HH:mm");
        String formattedDateTime = currentDateTime.format(formatter);

        // Create and style the timeSent Label
        Label timeSent = new Label(formattedDateTime);

        timeSent.setStyle("-fx-text-fill: gray;");
        timeSent.setAlignment(Pos.CENTER_LEFT);
        timeSent.setPadding(new Insets(10, 10, 0, 0));

        timeSent.setStyle("-fx-text-fill: gray;");
        timeSent.setAlignment(Pos.CENTER_LEFT);
        textFlow.setStyle("-fx-text-fill: rgb(255, 255, 255);"
            + "-fx-background-color: rgb(45, 194, 72); -fx-background-radius: 20px;");
        textFlow.setPadding(new Insets(5, 10, 5, 10));
        text.setFill(Color.color(0.934, 0.945, 0.996));
        box.getChildren().addAll(timeSent, textFlow);
        vboxMain.getChildren().add(box);
        // Scroll down to the bottom
        // Scroll to the bottom
        spSub.applyCss();
        spSub.layout();
        spSub.setVvalue(spSub.getVmax());
      } catch (Exception e) {
        System.err.println("Something went wrong when " 
                        + "sending a reply for a message:\n" + e.getMessage());
      }
    }
  }


  /**
   * Goes to recipe.

   * @param event Event handler.
   */
  @FXML
  public void goToRecipe(ActionEvent event) {
    // Get the stage from the root node
    Stage popupStage = (Stage) messageContainer.getScene().getWindow();
    popupStage.close();
    events.recipeNoEvent(this.username, recipeName, baseWindow);
  }


  public void setUsername(String username) {
    this.username = username;
  }

  public void setCorrespondent(String correspondent) {
    this.correspondent = correspondent;
  }
}


