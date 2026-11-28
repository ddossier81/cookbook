package cookbook;

import cookbook.backend.CreateRecipe;
import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.nio.file.Path;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

/**
 * Controller for the page where a new recipe is created.
 */
public class NewRecipeController implements Initializable {

  private String username;
  private ButtonEvents events = new ButtonEvents();
  private AnimationButton animation = new AnimationButton();
  @FXML private VBox boxIngredient;
  @FXML private TextField ingredientField;
  @FXML private Button ingredientButton;
  @FXML private VBox boxValue;
  @FXML private Label imageStatus;
  @FXML private ChoiceBox<String> choice;
  @FXML private  VBox boxChoice;
  @FXML private ChoiceBox<String> tagsBox;
  @FXML private VBox tagsVbox;
  @FXML private TextArea recipeName;
  @FXML private TextArea shortDescription;
  @FXML private TextArea instructions;
  @FXML private TextField absNewTagField;
  @FXML private TextField cookingTime;
  @FXML private Button homeButton;
  @FXML private Button favesButton;
  @FXML private Button browseButton;
  @FXML private Button addButton;
  @FXML private Button dinnerButton;
  @FXML private Button messageButton;
  @FXML private Label errorLabel;

  private String link;
  private Stage stage;

  /**
   * Method to set the username.

   * @param username is the username.
   */
  public void setUname(String username) {
    this.username = username;
    animation.setAnimation(homeButton);
    animation.setAnimation(favesButton);
    animation.setAnimation(addButton);
    animation.setAnimation(browseButton);
    animation.setAnimation(messageButton);
    animation.setAnimation(dinnerButton);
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

  public void faves(ActionEvent e) {
    events.faves(this.username, e);
  }

  public void message(ActionEvent e) {
    events.message(this.username, e);
  }

  public void add(ActionEvent e) {
    events.add(this.username, e);
  }

  public void home(ActionEvent e) {
    events.home(this.username, e);
  }

  /**
   * Method to handle the ingredients button.

   * @param e is the action event
   * @throws SQLException is the exception
   */
  public void handleIngredientButton(ActionEvent e) throws SQLException {
    CreateRecipe backend = new CreateRecipe();
    String[] measures = backend.returnArray();
    TextField ingrd = new TextField();
    TextField vlue = new TextField();
    ChoiceBox<String> box = new ChoiceBox<>();
    box.getItems().addAll(measures);
    vlue.setPromptText("Value");
    ingrd.setPromptText("Name");
    boxIngredient.getChildren().addAll(ingrd);
    boxValue.getChildren().addAll(vlue);
    boxChoice.getChildren().addAll(box);

  }

  /**
   * Method for savig the image.

   * @param e is the action event
   */
  public void addLink(ActionEvent e) {
    // create a file chooser dialog
    FileChooser fileChooser = new FileChooser();
    fileChooser.setTitle("Save Image");
    fileChooser.getExtensionFilters().addAll(
        new FileChooser.ExtensionFilter("Image Files", "*.png", "*.jpg", "*.gif"));
    File selectedFile = fileChooser.showOpenDialog(stage);
    if (selectedFile == null) {
      // The user closed the dialog without choosing a file.
      return;
    }
    link = selectedFile.getAbsolutePath();
    imageStatus.setTextFill(Color.web("#00FF00"));
    imageStatus.setText("Image successfully added");
  }

  private List<String> saveIngredients() {
    ObservableList<javafx.scene.Node> children = boxIngredient.getChildren();
    List<String> ingredients = new ArrayList<>();
    for (Node a : children) {
      if (a instanceof TextField) {
        TextField textField = (TextField) a;
        ingredients.add(textField.getText());
      }
    }
    return ingredients;
  }

  private List<String> readAmounts() {
    List<String> amounts = new ArrayList<>();
    for (Node a : boxValue.getChildren()) {
      if (a instanceof TextField) {
        amounts.add(((TextField) a).getText());
      }
    }
    return amounts;
  }

  private List<String> saveMeasurements() {
    ObservableList<javafx.scene.Node> children = this.boxChoice.getChildren();
    List<String> measureName = new ArrayList<>();
    for (Node a : children) {
      if (a instanceof ChoiceBox) {
        ChoiceBox<String> choiceBox = (ChoiceBox<String>) a;
        String text = choiceBox.getValue();
        measureName.add(text);
      }
    }
    return measureName;
  }

  private List<String> getTags() throws SQLException {
    CreateRecipe backend = new CreateRecipe();
    List<String> tags = new ArrayList<>();
    ResultSet resultSet = backend.selectAllTags();
    while (resultSet.next()) {
      tags.add(resultSet.getString("tag_name"));
    }
    return tags;
  }

  /**
   * Method to add tags.
   */
  public void addTag(ActionEvent event) {
    String tagName = tagsBox.getSelectionModel().getSelectedItem();
    List<Node> children = tagsVbox.getChildren().stream().toList();
    List<String> tag = new ArrayList<>();
    for (Node node : children) {
      if (node instanceof Label) {
        Label label = (Label) node;
        tag.add(label.getText());
      }
    }
    if (!tag.contains(tagName) || tag.isEmpty()) {
      Label name = new Label();
      name.setPrefWidth(199);
      name.setPrefHeight(17);
      name.setText(tagName);
      name.setAlignment(Pos.CENTER);
      name.getStyleClass().add("Label");
      tagsVbox.getChildren().addAll(name);
    }
  }

  public String getRecipeName() {
    return recipeName.getText();
  }

  public String getShortDescription() {
    return shortDescription.getText();
  }

  public String getInstructions() {
    return instructions.getText();
  }

  private List<String> saveTags() {
    List<Node> children = tagsVbox.getChildren().stream().toList();
    List<String> tag = new ArrayList<>();
    for (Node node : children) {
      if (node instanceof Label) {
        Label label = (Label) node;
        tag.add(label.getText());
      }
    }
    return tag;
  }

  /**
   * Method that saves the recipe.

   * @param event is the action event
   */
  public void saveRecipe(ActionEvent event) {
    String name = getRecipeName().strip();
    String shortDescription = getShortDescription().strip();
    String recipeDescription = getInstructions().strip();

    if (name.isEmpty() || recipeDescription.isEmpty()) {
      showError("Title or instructions missing");
      return;
    }

    int cookTime;
    try {
      cookTime = Integer.parseInt(cookingTime.getText().strip());
    } catch (NumberFormatException e) {
      cookTime = -1;
    }
    if (cookTime <= 0) {
      showError("Invalid cooking time");
      return;
    }

    // The three ingredient columns are separate lists that share row indexes.
    List<String> names = saveIngredients();
    List<String> amountTexts = readAmounts();
    List<String> units = saveMeasurements();
    List<String> ingredients = new ArrayList<>();
    List<Float> amounts = new ArrayList<>();
    List<String> measurements = new ArrayList<>();

    int rows = Math.min(names.size(), Math.min(amountTexts.size(), units.size()));
    for (int i = 0; i < rows; i++) {
      String ingredient = names.get(i) == null ? "" : names.get(i).strip();
      String amountText = amountTexts.get(i) == null ? "" : amountTexts.get(i).strip();

      if (ingredient.isEmpty() && amountText.isEmpty()) {
        // Untouched row.
        continue;
      }
      try {
        float amount = Float.parseFloat(amountText.replace(',', '.'));
        if (ingredient.isEmpty() || units.get(i) == null || amount <= 0) {
          throw new NumberFormatException();
        }
        ingredients.add(ingredient);
        amounts.add(amount);
        measurements.add(units.get(i));
      } catch (NumberFormatException e) {
        showError("Incomplete ingredient row");
        return;
      }
    }

    CreateRecipe backend = new CreateRecipe();
    List<String> tags = saveTags();

    String imagePath = "images/noImgFound.png";
    if (this.link != null) {
      try {
        imagePath = Images.storeUpload(Path.of(this.link));
      } catch (IOException e) {
        System.err.println("Something went wrong when saving the recipe image:\n" + e.getMessage());
      }
    }
    backend.createNewRecipe(name, shortDescription,
        recipeDescription, cookTime, tags, ingredients, amounts, measurements, imagePath);
    this.link = null;
    events.home(this.username, event);
  }

  private void showError(String message) {
    this.errorLabel.setText(message);
    this.errorLabel.setStyle("-fx-text-fill: red");
  }

  /**
   * Method that creates a new tag.
   */
  public void createaNewTag(ActionEvent e) throws SQLException {
    CreateRecipe backend = new CreateRecipe();
    String newTagName = this.absNewTagField.getText();
    String tag = newTagName.replaceAll(" ", "").trim();
    if (tag.equals("")) {
      this.errorLabel.setText("You should name your tag");
      this.errorLabel.setStyle("-fx-text-fill: red");
      return;
    }
    int result = backend.createNewTag(tag);
    if (result == 0) {
      this.errorLabel.setText("This tag already exists");
      this.errorLabel.setStyle("-fx-text-fill: red");
    } else {
      String[] tagArray = backend.returnTags();
      tagsBox.getItems().removeAll();
      tagsBox.getItems().addAll(tagArray);
      this.errorLabel.setText("Tag successfully added!");
      this.errorLabel.setStyle("-fx-text-fill: green");
    }
  }


  @Override
  public void initialize(URL location, ResourceBundle resources) {
    CreateRecipe backend = new CreateRecipe();
    String[] measures;
    try {
      measures = backend.returnArray();
    } catch (SQLException e) {
      throw new RuntimeException(e);
    }
    choice.getItems().addAll(measures);
    try {
      List<String> tagsList = getTags();
      String[] array = new String[tagsList.size()];
      for (int i = 0; i < tagsList.size(); i++) {
        array[i] = tagsList.get(i);
      }
      tagsBox.getItems().addAll(array);
    } catch (SQLException e) {
      throw new RuntimeException(e);
    }
    tagsBox.getItems().addAll();
  }
}
