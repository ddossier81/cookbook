package cookbook;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.VBox;
import javafx.scene.layout.HBox;
import javafx.application.Platform;
import javafx.animation.TranslateTransition;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.util.Duration;

import java.sql.SQLException;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.Arrays;


import cookbook.backend.User;

public class AdminController {
  private ArrayList<String[]> users = new ArrayList<String[]>();

  @FXML private AnchorPane textFieldContent;
  @FXML private VBox addMenu;
  @FXML private VBox deleteMenu;
  @FXML private VBox userFieldContainer;
  @FXML private TextField addFname;
  @FXML private TextField addLname;
  @FXML private TextField addUname;
  @FXML private TextField addPname;
  
  @FXML private TextField deleteUname;
  @FXML private HBox menuContainer;

  @FXML private VBox infoContent;
  @FXML private VBox modifyContent;

  TranslateTransition moveInAddMenu;
  TranslateTransition moveInDeleteMenu;
  TranslateTransition moveOutAddMenu;
  TranslateTransition moveOutDeleteMenu;

  
  private String selectedUser;
  private String username;
  ButtonEvents events = new ButtonEvents();
  
  public void initialize() {
    this.textFieldContent.setDisable(true);
    this.addMenu.setDisable(true);
    this.deleteMenu.setDisable(true);
    this.addAnimation();
    this.populateUsers();
    this.menuContainer.setPickOnBounds(false);
  }

  public void setUname(String username) {
    this.username = username;
  }
  
  public void addAnimation() {
    moveInAddMenu = new TranslateTransition(Duration.seconds(0.2), addMenu);
    moveInAddMenu.setToX(975);
    
    moveOutAddMenu = new TranslateTransition(Duration.seconds(0.2), addMenu);
    moveOutAddMenu.setToX(1280);

    moveInDeleteMenu = new TranslateTransition(Duration.seconds(0.2), deleteMenu);
    moveInDeleteMenu.setToX(975);
    
    moveOutDeleteMenu = new TranslateTransition(Duration.seconds(0.2), deleteMenu);
    moveOutDeleteMenu.setToX(-220);

  }
  
  public void onDeleteClose(ActionEvent e) {
    this.moveOutDeleteMenu.playFromStart();
    this.textFieldContent.setDisable(true);
    this.deleteMenu.setDisable(true);
  }

  public void onAddClose(ActionEvent e) {
    this.moveOutAddMenu.playFromStart();
    this.textFieldContent.setDisable(true);
    this.addMenu.setDisable(true);
  }
  
  public void deleteUserMenu(ActionEvent e) {
    this.textFieldContent.setDisable(false);
    this.deleteMenu.setDisable(false);
    this.moveInDeleteMenu.playFromStart();
  }

  public void addUserMenu(ActionEvent e) {
    this.textFieldContent.setDisable(false);
    this.addMenu.setDisable(false);
    this.moveInAddMenu.playFromStart();
  }

  public void home(ActionEvent e) {
    events.home(this.username, e);
  }
  
  public Object[] addNotifyAnimation(VBox container) {
    Label notifyLabel = new Label();
    notifyLabel.getStyleClass().add("notify");
    Timeline timeline = new Timeline();
    KeyValue fadeOut = new KeyValue(notifyLabel.opacityProperty(), 0);
    KeyFrame fadeOutFrame = new KeyFrame(Duration.seconds(1.5), fadeOut);
    timeline.getKeyFrames().add(fadeOutFrame);
    container.getChildren().add(notifyLabel);
    Object[] res = {timeline, notifyLabel};
    return res;
  }

  public void add(ActionEvent e) {
    try {
      String uName = this.addUname.getText();
      String fName = this.addFname.getText();
      String lName = this.addLname.getText();
      String pWord = this.addPname.getText();

      VBox container = (VBox) addMenu.lookup(".notifyContainer");
      Object[] res = this.addNotifyAnimation(container);
      Label notifyLabel = ((Label) res[1]);
      Timeline timeline = ((Timeline) res[0]);
      Button addButton = ((Button) e.getSource());
      addButton.setStyle("-fx-translate-y: 9px");

      timeline.setOnFinished(event -> {
        container.getChildren().remove(notifyLabel);
        addButton.setDisable(false);
        addButton.setStyle("-fx-translate-y: 26px");
      });

      if (uName.isEmpty() || fName.isEmpty() || lName.isEmpty() || pWord.isEmpty()) {
            notifyLabel.setText("Fill in all fields!");
            notifyLabel.setStyle("-fx-text-fill: rgb(144, 42, 42)");
            addButton.setDisable(true);
            Platform.runLater(() -> {
              notifyLabel.setTranslateX((this.addMenu.getWidth() - notifyLabel.getWidth()) / 2);
            });
            timeline.play();
            return;
          }

      User userTools = new User();
      boolean added = userTools.register(uName, fName, lName, pWord);

      if (added) {
        this.populateUsers();
        this.setPlaceholders();
        this.selectedUser = null;
        notifyLabel.setText("User added!");

        Platform.runLater(() -> {
          notifyLabel.setTranslateX((this.addMenu.getWidth() - notifyLabel.getWidth()) / 2);
        });
    
        notifyLabel.setStyle("-fx-text-fill: green;");
        (addButton).setDisable(true);
        timeline.play();
      } else {
        notifyLabel.setText("Unable to add user!");
        notifyLabel.setStyle("-fx-text-fill: rgb(144, 42, 42);");
        Platform.runLater(() -> {
          notifyLabel.setTranslateX((this.addMenu.getWidth() - notifyLabel.getWidth()) / 2);
        });

        notifyLabel.setWrapText(true);
        addButton.setDisable(true);
        timeline.play();
      }
    } catch (Exception err) {
      System.err.println("Something went wrong when registering a new user:\n" + err.getMessage());
    }
  }

  public void delete(ActionEvent e) {
    try {
      String uName = this.deleteUname.getText();
      VBox container = (VBox) deleteMenu.lookup(".notifyContainer");
      Object[] res = this.addNotifyAnimation(container);
      Label notifyLabel = ((Label) res[1]);
      Timeline timeline = ((Timeline) res[0]);
      Button deleteButton = ((Button) e.getSource());
      deleteButton.setStyle("-fx-translate-y:15px");
      deleteButton.setDisable(true);

      timeline.setOnFinished(event -> {
        container.getChildren().remove(notifyLabel);
        deleteButton.setDisable(false);
        deleteButton.setStyle("-fx-translate-y:30px");
      });

      Platform.runLater(() -> {
        notifyLabel.setTranslateX((this.deleteMenu.getWidth() - notifyLabel.getWidth()) / 2);
      });

      if (uName.isEmpty()) {
        notifyLabel.setText("Pass in uName!");
        notifyLabel.setStyle("-fx-text-fill: rgb(144, 42, 42)");
        Platform.runLater(() -> {
          notifyLabel.setTranslateX((this.deleteMenu.getWidth() - notifyLabel.getWidth()) / 2);
        });
        timeline.play();
        return;
      }

      User uTools = new User();
      Boolean deleted = uTools.deleteUser(uName);

      if (deleted) {
        this.setPlaceholders();
        this.populateUsers();
        this.selectedUser = null;
        notifyLabel.setText("User deleted!");
        notifyLabel.setStyle("-fx-text-fill: green");
        Platform.runLater(() -> {
          notifyLabel.setTranslateX((this.deleteMenu.getWidth() - notifyLabel.getWidth()) / 2);
        });
        timeline.play();
        return;
      }
      notifyLabel.setText("Deletion failed!");
      notifyLabel.setStyle("-fx-text-fill: green");
      Platform.runLater(() -> {
        notifyLabel.setTranslateX((this.deleteMenu.getWidth() - notifyLabel.getWidth()) / 2);
      });
      timeline.play();
      return;
    } catch (Exception err) {
      System.err.println("Something went wrong when deleting a user:\n" + 
      err.getMessage());
    }
  }

  public void populateUsers() {
    // <Label styleClass="userField" text="Jane Peterson"/>
    User uTools = new User();
    ResultSet users = uTools.getAll();
    userFieldContainer.getChildren().clear();
    this.users.clear();

    try {
      while (users.next()) {
        String username = users.getString("username");
        String fname = users.getString("fname");
        String lname = users.getString("lname");
        Label userLabel = new Label(username);
        userLabel.getStyleClass().add("userField");
        userFieldContainer.getChildren().add(userLabel);
        userLabel.setOnMouseClicked(this::onUserClick);
        String[] info = {username, fname, lname};
        this.users.add(info);
      }
    } catch (SQLException e) {
      System.err.println("Something went wrong when fetching users:\n" + e.getMessage());
      VBox failedNotify = new VBox();
      failedNotify.getStyleClass().add("failedNotify");
      Label failedLabel = new Label("Failed to select users :(");
      Label failedLabelBody = new Label("Check console for details.");
      failedLabelBody.getStyleClass().add("failedLabelBody");
      failedNotify.getChildren().add(failedLabel);
      failedNotify.getChildren().add(failedLabelBody);
      this.userFieldContainer.getChildren().add(failedNotify);
    }
  }
  
  public void setPlaceholders() {
    /*
     <VBox styleClass="noUserModify">
        <Label style="-fx-text-fill: #b1a6a6;;-fx-translate-x: 5px;" wrapText="true" text="Fields for modifying the user will be displayed here once you select a user."/>
      </VBox>
     */
    /*
      <VBox styleClass="noUserInfo">
        <Label style="-fx-text-fill: #b1a6a6;;-fx-translate-x: 12px;" wrapText="true" text="User info fields will be displayed here once you select a user."/>
      </VBox>
    */

    VBox noUserModify = new VBox();
    VBox noUserInfo = new VBox();
    noUserModify.getStyleClass().add("noUserModify");
    noUserInfo.getStyleClass().add("noUserInfo");

    Label modifyLabel = new Label("Fields for modifying the user will be displayed here once you select a user.");
    Label infoLabel = new Label("User info fields will be displayed here once you select a user.");
    modifyLabel.setStyle("-fx-text-fill: #b1a6a6; -fx-translate-x: 5px;");
    infoLabel.setStyle("-fx-text-fill: #b1a6a6; -fx-translate-x: 12px;");
    
    modifyLabel.setWrapText(true);
    infoLabel.setWrapText(true);

    noUserModify.getChildren().add(modifyLabel);
    noUserInfo.getChildren().add(infoLabel);

    this.modifyContent.getChildren().clear();
    this.infoContent.getChildren().clear();

    this.modifyContent.getChildren().add(noUserModify);
    this.infoContent.getChildren().add(noUserInfo);
    
  }

  public void populateInfoContainer(String[] userData) {
    /* 
    <HBox styleClass="userModifyRow">
      <Label styleClass="modifyFieldLabel" text="Current first name:"/>
      <Label styleClass="userInfoField" text="First Name"/>
    </HBox>
    <HBox styleClass="userModifyRow">
      <Label styleClass="modifyFieldLabel" text="Current last name:"/>
      <Label styleClass="userInfoField" text="Last Name"/>
    </HBox>
    <HBox styleClass="userModifyRow">
      <Label styleClass="modifyFieldLabel" text="Current username:"/>
      <Label styleClass="userInfoField" text="Username"/>
    </HBox>
    */
    
    this.infoContent.getChildren().clear();
    HBox[] containers = {new HBox(), new HBox()};

    for(HBox h : containers) {
      h.getStyleClass().add("userModifyRow");
      Label nameLabel = new Label();
      Label infoLabel = new Label();
      nameLabel.getStyleClass().add("modifyFieldLabel");
      infoLabel.getStyleClass().add("userInfoField");
      int i = Arrays.asList(containers).indexOf(h);

      if (i == 0) {
        nameLabel.setText("Current first name:");
        infoLabel.setText(userData[1]);
      } else {
        nameLabel.setText("Current last name:");
        infoLabel.setText(userData[2]);
      }

      h.getChildren().add(nameLabel);
      h.getChildren().add(infoLabel);
      this.infoContent.getChildren().add(h);

    }

  }

  public void populateModifyContainer() {
    HBox[] modifyContainers = {new HBox(), new HBox(), new HBox()};
    this.modifyContent.getChildren().clear();
    for (HBox h : modifyContainers) {
      h.getStyleClass().add("userModifyRow");
      Label fieldLabel = new Label();
      TextField textField = new TextField();
      fieldLabel.getStyleClass().add("modifyFieldLabel");
      textField.getStyleClass().add("userChangeField");

      int i = Arrays.asList(modifyContainers).indexOf(h);
      
      if (i == 0) {
        fieldLabel.setText("New password:");
        textField.setPromptText("Password...");
        textField.setId("passwordField");
      } else if (i == 1) {
        fieldLabel.setText("New first name:");
        textField.setPromptText("First name...");
        textField.setId("fNameField");
      } else {
        fieldLabel.setText("New last name:");
        textField.setPromptText("Last name...");
        textField.setId("lNameField");
      }
      h.getChildren().add(fieldLabel);
      h.getChildren().add(textField);
      this.modifyContent.getChildren().add(h);
    }
    
    VBox submitContainer = new VBox();
    submitContainer.getStyleClass().add("modifySubmitContainer");
    Button submitButton = new Button("Submit your changes");
    submitButton.getStyleClass().add("submitButton");
    submitContainer.getChildren().add(submitButton);
    submitButton.setOnAction(this::onUserModify);
    this.modifyContent.getChildren().add(submitContainer);
  }
  
  /**
   * Handles admin modifyling user.
   *
   * @param e action event. 
   */
  public void onUserModify(ActionEvent e) {
    boolean success = true;
    User tools = new User();
    String password = ((TextField) this.modifyContent.lookup("#passwordField")).getText();
    String fname = ((TextField) this.modifyContent.lookup("#fNameField")).getText();
    String lname = ((TextField) this.modifyContent.lookup("#lNameField")).getText();
    
    boolean allEmpty = password.isEmpty() && fname.isEmpty() && lname.isEmpty();
    
    if (allEmpty) {
      Object[] notify = this.addNotifyAnimation(this.modifyContent);
      ((Label) notify[1]).setText("Fill in at least one field.");
      ((Timeline) notify[0]).play();
      this.selectedUser = null;
      this.setPlaceholders();
      this.populateUsers();
      return;
    }

    if (!password.isEmpty()) {

      boolean updatedPass = tools.updatePassword(this.selectedUser, password);

      if (!updatedPass) {
        success = false;
      }
    } 

    if (!fname.isEmpty()) {
      boolean updatedFname = tools.updateFname(this.selectedUser, fname);

      if (!updatedFname) {
        success = false;
      }
    }

    if (!lname.isEmpty()) {
      boolean updatedLname = tools.updateLname(this.selectedUser, lname);

      if (!updatedLname) {
        success = false;
      }
    }
    
    if (success) {
      Object[] notify = this.addNotifyAnimation(this.modifyContent);
      ((Label) notify[1]).setText("Successfully modified selected fields.");
      ((Timeline) notify[0]).play();
      this.selectedUser = null;
      this.setPlaceholders();
      this.populateUsers();
      return;
    }
  }

  /**
   * Handle admin clicking on user.
   *
   * @param e mouse event
   */
  public void onUserClick(MouseEvent e) {
    Label userLabel = ((Label) e.getSource());
    for (Node l : this.userFieldContainer.getChildren()) {
      ((Label) l).getStyleClass().remove("selectedUser");
    }
    userLabel.getStyleClass().add("selectedUser");

    for (String[] u : this.users) {
      if (u[0].equals(userLabel.getText())) {
        
        this.selectedUser = u[0];
        this.populateInfoContainer(u);
        this.populateModifyContainer();
        break;
      }
    }
  }

}
