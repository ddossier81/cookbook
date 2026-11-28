package cookbook;

import cookbook.backend.Recipe;
import java.io.IOException;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;


/**
 * Controller for a recipe's comment page.
 */
public class CommentsController {
  private Stage stage;
  private Scene scene;
  private Parent root;
  private String username;
  private String recipeId;
  private String selectedRecipe;
  private Recipe recipe = new Recipe();

  Map<String, String> commentMap = new HashMap<>();
  private AnimationButton animation = new AnimationButton();
  @FXML private Button backButton;
  @FXML private TextField commentField;
  @FXML private ListView<String> commentsListView;
  @FXML private Button saveButton;
  private Button editButton = new Button();
  private Button deleteButton = new Button(); 
  private ImageView imageViewEdit = new ImageView();
  private ImageView imageViewDelete = new ImageView();
  private int itemAlreadySelected = 0;
  private Comment com = new Comment();

  /**
   * Method that initializes the methods.
   */
  public void initialize() {
        
    commentsListView.getItems().clear();
    commentsListView.setCellFactory(lv -> {
      ListCell<String> cell = new ListCell<String>() {
        @Override
          protected void updateItem(String comment, boolean empty) {
            super.updateItem(comment, empty);
            if (empty || comment == null) {
              setText(null);
            } else {
              setText(comment);
            }
          }
        };
      cell.hoverProperty().addListener((obs, wasHovered, isNowHovered) -> {
        if (isNowHovered) {
          String selectedComment = cell.getText();
          String[] user = selectedComment.split(":");
          if (username.equals(user[0])) {
            try {
              itemAlreadySelected = 1;
              Image imageEdit = Images.bundled("EditButton.png");
              Image imageDelete = Images.bundled("DeleteButton.png");

              imageViewDelete.setImage(imageDelete);
              imageViewEdit.setImage(imageEdit);

              imageViewDelete.setFitHeight(30);
              imageViewDelete.setFitWidth(30);

              imageViewEdit.setFitHeight(30);
              imageViewEdit.setFitWidth(30);

              //creating a hbox to display the buttons
              HBox buttonsBox = new HBox(editButton, deleteButton);
              VBox vbox = new VBox(buttonsBox);
              vbox.setAlignment(Pos.CENTER_RIGHT);
              editButton.setOnAction(event -> handleEdit(selectedComment));
              deleteButton.setOnAction(event -> handleDelete(selectedComment));

              editButton.setGraphic(imageViewEdit);
              deleteButton.setGraphic(imageViewDelete);
              cell.setGraphic(vbox);
            } catch (IllegalArgumentException e) {
              e.printStackTrace();
            }
          }
        }
      });
      return cell;
    });
  } 

  /**
   * Method to handle the comments edits.

   * @param comment is the comment.
   */
  public void handleEdit(String comment) {
    handleDelete(comment);
    String[] user = comment.split(":");
    commentField.setText(user[1]);
    saveButton.setOnAction(event -> saveComment(event));
  }

  public void handleDelete(String comment) {
    com.deleteComment(comment.trim());
    commentsListView.getItems().remove(comment);
  }

    
  public void setUname(String uname) {
    this.username = uname;
    animation.setAnimation(backButton);
  }

  /**
   * Method sets the comment.

   * @param id is the id
   * @param selectedRecipe is the selected recipe
   */
  public void setComment(String id, String selectedRecipe) {
    this.selectedRecipe = selectedRecipe;
    recipeId = id;
    loadComments(recipeId);
  }

  /**
   * Method that goes back to the recipe page.

   * @param e is the action event
   */
  public void back(ActionEvent e) {
    FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("RecipePage.fxml"));
    Parent root = null;
    try {
      root = (Parent) fxmlLoader.load();
    } catch (IOException ex) {
      ex.printStackTrace();
    }
    RecipePageController recipeController = fxmlLoader.getController();
    recipeController.setRecipe(selectedRecipe, username);
    Scene scene = new Scene(root);
    Stage stage = (Stage) ((Node) e.getSource()).getScene().getWindow();
    stage.setScene(scene);
    stage.show();
  }

  /**
   * Method that loads the comments.

   * @param recipeId is the recipe id
   */
  public void loadComments(String recipeId) {
    try {
      ResultSet rs = recipe.getComments(recipeId);
      ObservableList<String> comments = FXCollections.observableArrayList();
      while (rs.next()) {
        commentMap.put(rs.getString("username"), rs.getString("comment_contents"));
        String name = rs.getString("username");
        String comment = rs.getString("comment_contents");
        comments.add(name + ": " + comment);
      }
      commentField.setOnKeyPressed(event -> {
        if (event.getCode() == KeyCode.ENTER) {
          saveButton.fire();
        }
      });
      // populate the comments list
      commentsListView.setItems(comments);
    } catch (SQLException e) {
      System.err.println("Error loading comments: " + e.getMessage());
    }
  }

  /**
   * Method that saves the comment.

   * @param events is the action event.
   */
  public void saveComment(ActionEvent events) {
    if (!(commentField.getText().trim().isEmpty())) {
      Recipe recipe = new Recipe();
      String comment = commentField.getText().strip();
      recipe.addComment(this.username, recipeId, comment);
      loadComments(recipeId);
      commentField.clear();
      commentField.setStyle("-fx-prompt-text-fill: green;");
      commentField.setPromptText("Comment successfully added!");
    } else {
      commentField.setStyle("-fx-prompt-text-fill: red;");
      commentField.setPromptText("Invalid comment, try again!");
    }
  }


  /**
   * Method that shows the scene.

   * @param e is the action event
   * @param loader is the loader.
   */
  public void showScene(ActionEvent e, FXMLLoader loader) {

    try {
      root = loader.load();
      stage = (Stage) ((Node) e.getSource()).getScene().getWindow();
      scene = new Scene(root);
      stage.setScene(scene);
      stage.show();
    } catch (IOException exc) {
      System.err.println("Something went wrong when loading the next stage: \n");
      exc.printStackTrace();
    }
  }

  public FXMLLoader load(String pathToFile) {
    return new FXMLLoader(getClass().getResource(pathToFile));
  }
}
