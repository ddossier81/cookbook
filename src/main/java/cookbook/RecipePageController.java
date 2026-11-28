package cookbook;

import cookbook.backend.CreateRecipe;
import cookbook.backend.Rating;
import cookbook.backend.Recipe;
import java.io.IOException;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import javafx.animation.FadeTransition;
import javafx.animation.ScaleTransition;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;
import javafx.util.Duration;



/**
 * Controller class for the recipe page.
 */
public class RecipePageController {
  private Stage stage;
  private Scene scene;
  private Parent root;
  @FXML private Label number1;
  private String username;
  private ButtonEvents events = new ButtonEvents();
  @FXML private ImageView picture;
  @FXML private ListView<String> recipeList;
  @FXML private HBox starList;
  @FXML private HBox avgRating;
  @FXML private Label recipeNameLabel;
  @FXML private Label recipeDescriptionLabel;
  @FXML private Label ingredients;
  @FXML private Label shortDesc;
  @FXML private ChoiceBox<String> searchMethod;
  @FXML private TextArea popUp;
  @FXML private TextField searchBarTag;
  @FXML private ListView<String> optionAddTags;
  @FXML private Button favorit;
  @FXML private Button share;
  @FXML private Button commentus;
  @FXML private Button backButton;
  @FXML private HBox boxTag;
  private int rating = 0;
  private int time;
  @FXML private Label timeLabel;
  @FXML private ChoiceBox<String> tagBox;

  Rating tools = new Rating();
  private Recipe recipe = new Recipe();
  private int number = 1;
  private String recipeDesc;
  private String name;
  private String recipeShortDesc;
  private String id;
  private String selectedRecipe;
  private ArrayList<String> allTagsArray;
  private ArrayList<String> tagsArray;

  /**
   * Method for initialising.
   */
  @FXML
  public void initialize() {
    optionAddTags.setOnMouseClicked(event -> {
      if (event.getClickCount() == 1) {
        searchBarTag.setText(optionAddTags.getSelectionModel().getSelectedItem());          
      }
    });
    setAnimation(favorit);
    setAnimation(share);
    setAnimation(commentus);
    setAnimation(backButton);
  }
  
  /**
   * Loads the rating.
   */
  public void loadRating() {
    try {
      ResultSet rate = tools.selectByUserRecipe(this.username, Integer.parseInt(this.id));
      while (rate.next()) {
        int rating = rate.getInt("rate");
        this.rating = rating;
      }

      this.updateStars();
    } catch (SQLException e) {
      System.err.println("Something went wrong when fetching the user rating:\n" + e.getMessage());
    }
  }
  
  /**
   * Clears the average.
   */
  public void clearAvg() {
    for (Node e : this.avgRating.getChildren()) {
      ImageView star = (ImageView) e;
      star.setImage(new Image(getClass().getResource(
          "/images/RatingButton.png").toString()));
    }
  }

  /**
   * Loads the average.
   */
  public void loadAvg() {
    int avg = tools.selectAvg(Integer.parseInt(this.id));
    this.clearAvg();

    for (Node e : this.avgRating.getChildren()) {
      ImageView star = (ImageView) e;
      
      if ((this.avgRating.getChildren().indexOf(e) + 1) <= avg && avg != 0) {
        star.setImage(new Image(getClass().getResource(
            "/images/FilledRatingButton.png").toString()));
      }
    }
  }

  /**
   * Updates the stars of the page.
   */
  public void updateStars() {
    for (int i = 0; i < this.rating; i++) {
      ImageView img = (ImageView) this.starList.getChildren().get(i);
      Image filledStar = new Image(getClass().getResource(
          "/images/FilledRatingButton.png").toString());

      img.setImage(filledStar);
    }
  }

  /**
   * Updates the rating on the page.

   * @param rating Rating passed in.
   */
  public void updateRating(int rating) {
    tools.insertRating(this.username, Integer.parseInt(this.id), rating);
    this.loadRating();
    this.loadAvg();
  }

  /**
   * Handles user clicking.

   * @param e Event.
   */
  public void handleStarClicked(MouseEvent e) {
    this.handleStarExited(e);
    Image filledStar = new Image(getClass().getResource(
        "/images/FilledRatingButton.png").toString());
    int index = this.starList.getChildren().indexOf(((ImageView) e.getSource()));

    for (int i = 0; i <= index; i++) {
      ImageView img = (ImageView) this.starList.getChildren().get(i);
      img.setImage(filledStar);
    }
    
    this.handleStarExited(e);
    this.updateRating(index + 1);
  }

  /**
   * Handles the user selection of rating.

   * @param e Event.
   */
  public void handleStarEntered(MouseEvent e) {
    Image filledStar = new Image(getClass().getResource(
        "/images/FilledRatingButton.png").toString());
    int index = this.starList.getChildren().indexOf(((ImageView) e.getSource()));

    for (int i = 0; i <= index; i++) {
      ((ImageView) this.starList.getChildren().get(i)).setImage(filledStar);
    }

  }

  /**
   * Handles star exiting.

   * @param e Event.
   */
  public void handleStarExited(MouseEvent e) {
    Image emptyStar = new Image(getClass().getResource(
          "/images/RatingButton.png").toString());

    for (Node img : this.starList.getChildren()) {
      ((ImageView) img).setImage(emptyStar);
    }
    this.updateStars();
  }

  /*
  * This function set the ingredient list.
  */
  @FXML
  private void funnyIngredient(String id, int ratio) {
    ResultSet ingredientset = recipe.selectDetails(id);
  
    StringBuilder ingredientString = new StringBuilder();
  
    try {
      while (ingredientset.next()) {
        int quantity = ingredientset.getInt("amount") * ratio;
        String ingredientName = ingredientset.getString("ingrd_name");
        String transformedName = transformIngredientName(ingredientName);
  
        ingredientString.append(" ")
            .append(quantity)
            .append(" ")
            .append(ingredientset.getString("msr_name"))
            .append(" ")
            .append(transformedName)
            .append(" \n");
      }
    } catch (SQLException e) {
      e.printStackTrace();
    }
  
    ingredients.setText(ingredientString.toString());
  }


  /**
   * The method increases the portion size.

   * @param e Event.
   */
  @FXML
  public void increase(ActionEvent e) {
    if (number == 1) {
      number = number + 1;
      number1.setText(Integer.toString(number));
      funnyIngredient(id, number);
    } else {
      number = number + 2;
      number1.setText(Integer.toString(number));
      funnyIngredient(id, number);
    }    
  }

  private String transformIngredientName(String ingredientName) {
    // Transform the ingredient name to desired format
    String[] words = ingredientName.split("_");
    for (int i = 0; i < words.length; i++) {
      String word = words[i];
      words[i] = word.substring(0, 1).toUpperCase() + word.substring(1);
    }
    return String.join(" ", words);
  }


  /**
   * The method decreases the portion size.

   * @param e Event.
   */
  @FXML
  public void decrease(ActionEvent e) {
    if (number == 2) {
      number = 1;
      number1.setText(Integer.toString(number));
      funnyIngredient(id, number);
    }    
    if (number != 1) { 
      number -= 2;
      number1.setText(Integer.toString(number));
      funnyIngredient(id, number);
    }
  }


  /**
   * This method allows user to message another user.

   * @param e Event.
   */
  public void share(ActionEvent e) {
    events.share(this.username, e, id);
  }

  /**
   * This method is for search tag.

   * @param e Event.
   */
  @FXML
  public void add(ActionEvent e) {
    String search = searchBarTag.getText();

    search = search + "%";

    optionAddTags.getItems().clear();

    tags(search);


    optionAddTags.setOpacity(1);
  }
  
  /**
   * This method allows user to comment on a recipe.

   * @param e Event.
   * @throws IOException Throws exception if there is an error.
   */
  public void comment(ActionEvent e) throws IOException {
    FXMLLoader loader = load("Comments.fxml");
    root = loader.load();
    CommentsController controller = loader.getController();
    controller.setUname(this.username);
    controller.setComment(this.id, this.selectedRecipe);
    showScene(e, loader);
  }

  /**
   * Shows the scene.

   * @param e Event.
   * @param loader Loads the page.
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

  /**
   * Sets recipe favorite or deteletes it.

   * @param e Event.
   */
  public void favorite(ActionEvent e) {
    FadeTransition ft = new FadeTransition(Duration.millis(2000), popUp);
    ft.setFromValue(0);
    ft.setToValue(1);
    ft.setCycleCount(2);
    ft.setAutoReverse(true);
    ResultSet check = recipe.getSpecificFavoriteRecipes(username, id);
    try {
      if (!check.next()) {
        recipe.addFav(username, id);
        popUp.setText("The recipe has been added\nto the favorite list");
        ft.play();
      } else {
        recipe.deletFav(username, id);
        popUp.setText("The recipe has been deleted\nfrom the favorite list");
        ft.play();
      }
    } catch (SQLException e1) {
      System.err.println("Something went wrong when updating favourites:\n" + e1.getMessage());
    }
  }

  /**
  * Set recipe info to the page
  * The selectedRecipe is the name of the recipe.
  * The uname is the user name.
  */
  @FXML
  public void setRecipe(String selectedRecipe, String uname) {
    this.username = uname;
    this.selectedRecipe = selectedRecipe;
    ResultSet recipeSet = recipe.getRecipForFunnyPage(selectedRecipe);
    try {
      recipeSet.next();
      id = recipeSet.getString("recipe_id");
      recipeDesc = recipeSet.getString("recipe_desc");
      recipeShortDesc = recipeSet.getString("short_desc");
      time = recipeSet.getInt("cook_time");
      timeLabel.setText(String.valueOf(time));
      name = selectedRecipe;
      this.loadRating();
      this.loadAvg();
      addTagsToBox();
      loadTags();
    } catch (SQLException e) {
      e.printStackTrace();
    }


    String space = " ";

    String desc = "";
    int counter = 0;

    for (int i = 0; i < recipeDesc.length(); i++) {
      if (counter > 100) {
        if (recipeDesc.charAt(i) == ' ') {
          desc = desc + "\n";
          counter = 0;
        }
      }
      if (recipeDesc.charAt(i) == '.') {
        desc = desc + recipeDesc.charAt(i) + "\n";
        counter = 0;
      } else {
        desc = desc + recipeDesc.charAt(i);
        counter = counter + 1;
      }
    }

    String shortDescString = "";
    counter = 0;
    for (int i = 0; i < recipeShortDesc.length(); i++) {
      if (counter >= 100 && recipeShortDesc.charAt(i) == space.charAt(0)) {
        shortDescString = shortDescString + recipeShortDesc.charAt(i) + "\n";
        counter = 0;
      } else {
        shortDescString = shortDescString + recipeShortDesc.charAt(i);
        counter = counter + 1;
      }
    }

    funnyIngredient(id, 1);

    recipeShortDesc = shortDescString;
    recipeDesc = desc;
    recipeNameLabel.setText(name);
    recipeDescriptionLabel.setText(recipeDesc);
    shortDesc.setText(recipeShortDesc);

    tags("%");

    ResultSet imagepath = recipe.getImg(Integer.parseInt(id));

    try {
      picture.setImage(Images.recipe(imagepath.next() ? imagepath.getString("path") : null));
    } catch (SQLException e) {
      System.err.println("Something went wrong when fetching image" 
                       + " paths from the backend:\n" + e.getMessage());
    }


  }

  /**
   * Sets the tags.

   * @param option Options.
   */
  @FXML
  public void tags(String option) {
    ResultSet tags = recipe.getTags(id);
    ResultSet allTags = recipe.getAllTags(option);
    String tagsStr = "";
    allTagsArray = new ArrayList<>();
    tagsArray = new ArrayList<>();

    try {
      while (tags.next()) {
        tagsStr = tagsStr
          + "#" + tags.getString("tag_name")
          + " \n";

        tagsArray.add(tags.getString("tag_name"));
      }

      while (allTags.next()) {
        allTagsArray.add(allTags.getString("tag_name"));
      }

      

      for (int i = 0; i < allTagsArray.size(); i++) {
        optionAddTags.getItems().add(allTagsArray.get(i));
      }  
      
    } catch (SQLException e) {
      e.printStackTrace();
    }
  }

  public void browse(ActionEvent e) {
    events.browse(username, e);
  }

  /**
   * Sets the animation.

   * @param b Button.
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

  private void loadTags() throws SQLException {
    ResultSet resultTag = recipe.getTags(id);
    ArrayList<String> tags = new ArrayList<>();
    while (resultTag.next()) {
      tags.add(resultTag.getString("tag_name"));
    }
    for (int i = 0; i < tags.size(); i++) {
      Label name = new Label();
      Button exit = new Button();
      exit.setOnAction(this::deleteTag);
      ImageView cross = new ImageView(getClass().getResource("/images/close.png").toString());
      name.setText(tags.get(i));
      cross.setFitWidth(20);
      cross.setFitHeight(20);
      HBox tagBox = new HBox();
      tagBox.getStyleClass().add("tagg");
      name.getStyleClass().add("taggLabel");
      exit.setGraphic(cross);
      exit.setPrefHeight(30);
      exit.setPrefWidth(30);
      tagBox.getChildren().addAll(name, exit);
      Insets buttonPadding = new Insets(5, 0, 0, 25);
      HBox.setMargin(tagBox.getChildren().get(1), buttonPadding);
      this.boxTag.getChildren().add(tagBox);
    }
    Insets tagPadding = new Insets(0, 0, 0, 5);
    for (int i = 1; i < (tags.size()); i++) {
      HBox.setMargin(this.boxTag.getChildren().get(i), tagPadding);
    }
  }

  private void deleteTag(ActionEvent event) {
    Button exit = ((Button) event.getSource());
    this.boxTag.getChildren().remove(exit.getParent());
    HBox fullTag = ((HBox) exit.getParent());
    Label name = ((Label) fullTag.getChildren().get(0));
    this.recipe.deleteTag(name.getText(), this.id);
  }

  private void addTagsToBox() throws SQLException {
    CreateRecipe backend = new CreateRecipe();
    this.tagBox.getItems().addAll(backend.returnTags());
  }

  /**
   * Adds tags.

   * @param event Event handler.
   */
  public void addTags(ActionEvent event) {
    HBox tagBox = new HBox();
    String chosenTag = this.tagBox.getValue();
    boolean rowsInserted = this.recipe.addTag(chosenTag, this.id);
    if (!rowsInserted) {
      return;
    }
    Label name = new Label();
    Button exit = new Button();
    exit.setOnAction(this::deleteTag);
    ImageView cross = new ImageView(getClass().getResource("/images/close.png").toString());
    name.setText(chosenTag);
    cross.setFitWidth(20);
    cross.setFitHeight(20);
    tagBox.getStyleClass().add("tagg");
    name.getStyleClass().add("taggLabel");
    exit.setGraphic(cross);
    exit.setPrefHeight(30);
    exit.setPrefWidth(30);
    tagBox.getChildren().addAll(name, exit);
    Insets buttonPadding = new Insets(5, 0, 0, 25);
    HBox.setMargin(tagBox.getChildren().get(1), buttonPadding);
    this.boxTag.getChildren().add(tagBox);
    Insets tagPadding = new Insets(0, 0, 0, 5);
    int lastChild = this.boxTag.getChildren().size() - 1;
    this.boxTag.setMargin(this.boxTag.getChildren().get(lastChild), tagPadding);

  }

}
