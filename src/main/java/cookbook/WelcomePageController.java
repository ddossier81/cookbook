package cookbook;

import cookbook.backend.User;
import java.io.IOException;
import java.sql.ResultSet;
import java.sql.SQLException;
import javafx.animation.ScaleTransition;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundImage;
import javafx.scene.layout.BackgroundPosition;
import javafx.scene.layout.BackgroundRepeat;
import javafx.scene.layout.BackgroundSize;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import javafx.util.Duration;


/**
 * Welcome page controller class.
 */
public class WelcomePageController {
  private Scene scene;
  private String name;
  private String username;
  private ButtonEvents events = new ButtonEvents();
  private User user = new User();
  @FXML private Label usernameTab;
  @FXML private Button button1;
  @FXML private AnchorPane welcomeContainer;
  @FXML private Text newMessageCounter; 
  @FXML private StackPane sp1;
  
  /**
   * Initialises the page methods.

   * @param username Passed to method.
   */
  public void initialize(String username) {
    this.displayName(username);
    this.displayFirstName(user.getFirstName(username));
    this.animateButtons();
    this.checkAdmin();
    this.checkMessages(username);
  }
  

  /**
   * Handles the animation of the buttons.
   */
  public void animateButtons() {
    for (Node e : welcomeContainer.getChildren()) {
      if (e instanceof Button) {
        Boolean isAdmin = e.getStyleClass().contains("adminButton");
        if (isAdmin == true) {
          e.setStyle("-fx-cursor: hand");
        } else {
          e.setStyle("-fx-background: none; -fx-cursor: hand");
        }
        e.setFocusTraversable(false);
        this.setAnimation((Button) e);
      }
      if (e instanceof Pane) {
        setAnimationNode(e);
      }
    }
  }
  

  /**
   * Handles logging out of the app.

   * @param e Event.
   */
  @FXML
  public void logout(ActionEvent e) {
    Stage stage;
    FXMLLoader loader = new FXMLLoader(getClass().getResource("Login.fxml"));
    Parent root2;
    try {
      root2 = loader.load();
      stage = (Stage) ((Node) e.getSource()).getScene().getWindow();
      scene = new Scene(root2);
      stage.setScene(scene);
      stage.show();
    } catch (IOException z) {
      z.printStackTrace();
    }
  }


  /**
   * Sets the animations of the buttons.

   * @param b button variable.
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


  /**
   * Sets the nodes of animations.

   * @param node The node passed in.
   */
  public void setAnimationNode(Node node) {

    ScaleTransition scaleIn = new ScaleTransition(Duration.seconds(0.2), node);
    scaleIn.setToX(1.2);
    scaleIn.setToY(1.2);

    ScaleTransition scaleOut = new ScaleTransition(Duration.seconds(0.2), node);
    scaleOut.setToX(1.0);
    scaleOut.setToY(1.0);

    node.setOnMouseEntered(event -> {
      scaleIn.playFromStart();
    });

    node.setOnMouseExited(event -> {
      scaleOut.playFromStart();
    });
  }


  /**
   * Checks if user is an admin.
   */
  public void checkAdmin() {

    User tools = new User();
    Integer isAdmin = null;
    try {
      ResultSet check = tools.checkIfAdmin(this.username);
      while (check.next()) {
        isAdmin = check.getInt("isadmin");
      }
    } catch (SQLException e) {
      System.err.println("Something went wrong:\n" + e.getMessage());
      return;
    }

    if (isAdmin == null) {
      System.err.println("Something went wrong when checking if the user is admin");
      return;
    }

    if (isAdmin == 1) {
      Button admin = new Button();
      // admin.setGraphic
      admin.setStyle("-fx-text-overrun: none");
      admin.setWrapText(true);
      admin.setLayoutX(61.5);
      admin.setLayoutY(190);
      admin.setMnemonicParsing(false);
      admin.setPrefHeight(65);
      admin.setPrefWidth(65);
      admin.setPadding(new Insets(50, 0, 0, 30));
      admin.getStyleClass().add("adminButton");
      admin.setOnAction(this::admin);
      this.setAnimation(admin);

      Image adminImg = new Image(getClass().getResource("/images/admin.png").toString());
      
      BackgroundSize adminSize = new BackgroundSize(65, 65, true, true, true, false);
      BackgroundImage adminBg = new BackgroundImage(
          adminImg, BackgroundRepeat.NO_REPEAT, 
          BackgroundRepeat.NO_REPEAT, BackgroundPosition.DEFAULT, adminSize);
      Background background = new Background(adminBg);
      admin.setBackground(background);
      admin.setPadding(new Insets(50, 20, 0, 0));
      welcomeContainer.getChildren().add(admin);
    }
  }


  /**
   * Checks for messages.

   * @param username User passed in.
   */
  public void checkMessages(String username) {
    int newMessages = 0;
    User user = new User();
    ResultSet rs = user.getNewMessages(username);
    try {
      while (rs.next()) {
        if (rs.getInt("seen") == 0) {
          newMessages++;
        }
      }
      if (newMessages > 0) {
        displayNewMessageCounter(newMessages, sp1);
      }
    } catch (Exception e) {
      System.err.println("Something went wrong when fetching messages for the user:\n" 
          + e.getMessage());
    }
  }


  /**
   * Shows if unread messages.

   * @param count Integer holding value for number of messages.
   * @param pane Sets the pane.
   */
  public void displayNewMessageCounter(int count, StackPane pane) {
    // create a new Circle object
    Circle circle = new Circle(16, Color.web("#25b88eed"));

    // create a new Text object
    Text text = new Text(String.valueOf(count));
    text.setFill(Color.BLACK);

    // add the Circle and Text to the StackPane
    pane.getChildren().addAll(circle, text);

    StackPane.setAlignment(circle, Pos.CENTER);
    StackPane.setAlignment(text, Pos.CENTER);

    // set the position of the Circle and Text
    StackPane.setMargin(circle, new Insets(60, 100, 0, 0));
    StackPane.setMargin(text, new Insets(60, 100, 0, 0));

  }

  public void displayName(String username) {
    this.username = username;
  }

  // added its own method since the displayName method sets the username field, which is then 
  // passed to multiple other methods. This method does NOT update the username field
  // but just sets the text to be the first name.
  public void displayFirstName(String firstName) {
    this.usernameTab.setText("Hello, " + firstName + "!");
  }
  
  public void favs(ActionEvent e) {
    events.faves(username, e);
  }

  public void shopping(ActionEvent e) {
    events.shopping(username, e);
  }

  public void browse(ActionEvent e) {
    events.browse(username, e);
  }

  public void dinner(ActionEvent e) {
    events.dinner(username, e);
  }

  public void add(ActionEvent e) {
    events.add(username, e);
  }

  public void message(ActionEvent e) {
    events.message(username, e);
  }

  public void help(ActionEvent e) {
    events.help(username, e);
  }
  
  public void admin(ActionEvent e) {
    events.admin(username, e);
  }

  public String getName() {
    return this.name;
  }

}
