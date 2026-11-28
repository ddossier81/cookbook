package cookbook;

import cookbook.backend.Rating;
import cookbook.backend.Recipe;
import java.sql.ResultSet;
import java.sql.SQLException;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;


/**
 * Controller responsible for the browsing page's functionality.
 */
public class BrowseController {
  private String username;
  private AnimationButton animation = new AnimationButton();
  private ButtonEvents events = new ButtonEvents();
  private Rating rtools = new Rating();
  private Recipe tools = new Recipe();

  @FXML
  private ScrollPane recipeList;

  @FXML private VBox recipeScroller;

  @FXML
  private Label recipeNameLabel;

  @FXML
  private Label recipeDescriptionLabel;

  @FXML
  private Label recipeIngredientsLabel;

  @FXML private TextField searchBar;

  @FXML
  private Button button1;

  @FXML
  private ChoiceBox<String> searchMethod;
  
  @FXML
  private ChoiceBox<String> sorting;

  @FXML
  private Button homeButton;

  @FXML
  private Button favesButton;

  @FXML
  private Button addButton;

  @FXML
  private Button dinnerButton;

  @FXML
  private Button helpButton;

  @FXML
  private Button messageButton;

  private Recipe recipe = new Recipe();
  
  /**
   * Method called upon the controller's initialization, automatically.
   */
  public void initialize() {
    animation.setAnimation(homeButton);
    animation.setAnimation(favesButton);
    animation.setAnimation(addButton);
    animation.setAnimation(dinnerButton);
    animation.setAnimation(helpButton);
    animation.setAnimation(messageButton);
    this.populateScroller(tools.selectNoDetails());
  }
  
  /**
   * Method used to populate the list of recipes with the appropriate styling and events.
   */
  public void populateScroller(ResultSet recipes) {
    try {
      this.recipeScroller.getChildren().clear();
      while (recipes.next()) {

        HBox recipeCard = new HBox();
        String name = recipes.getString("name");
        recipeCard.getStyleClass().add("recipeCard");
        recipeCard.setId(name.replaceAll(" ", "_"));

        VBox imgContainer = new VBox();
        imgContainer.getStyleClass().add("imgContainer");

        ImageView img = new ImageView();
        img.getStyleClass().add("recipeImg");
        img.setFitHeight(140.0);
        img.setFitWidth(140.0);
        
        ResultSet imgPath = tools.getImg(recipes.getInt("recipe_id"));
        
        img.setImage(Images.recipe(imgPath.next() ? imgPath.getString("path") : null));

        imgContainer.getChildren().add(img);
        recipeCard.getChildren().add(imgContainer);

        VBox recipeBody = new VBox();
        recipeBody.getStyleClass().add("recipeBody");
        
        Label recipeTitle = new Label(name);
        recipeTitle.getStyleClass().add("recipeTitle");
        recipeBody.getChildren().add(recipeTitle);


        ScrollPane desc = new ScrollPane();
        desc.setMinHeight(100.0);
        desc.getStyleClass().add("descScroll");
        desc.setFitToWidth(true);
        Label recipeDesc = new Label(recipes.getString("short_desc"));
        recipeDesc.getStyleClass().add("recipeDesc");
        desc.setContent(recipeDesc);
        recipeBody.getChildren().add(desc);
        
        recipeCard.getChildren().add(recipeBody);

        VBox ratingTimeContainer = new VBox();
        ratingTimeContainer.getStyleClass().add("ratingTimeContainer");
        HBox ratingContainer = new HBox();
        ratingContainer.getStyleClass().add("ratingContainer");
        Label ratingTitle = new Label("Rating:");
        ratingTitle.getStyleClass().add("infoTitle");
        HBox starContainer = new HBox();
        starContainer.getStyleClass().add("starContainer");

        int rating = rtools.selectAvg(recipes.getInt("recipe_id"));
        
        for (int i = 1; i <= 5; i++) {
          ImageView star = new ImageView();
          star.setFitHeight(20.0);
          star.setFitWidth(20.0);
          Image starImg;

          if (i <= rating && rating != 0) {
            starImg = new Image(getClass().getResource("/images" 
                                + "/FilledRatingButton.png").toString());
          } else {
            starImg = new Image(getClass().getResource("/images"
                                + "/RatingButton.png").toString());
          }
          star.setImage(starImg);
          starContainer.getChildren().add(star);
        }
        ratingContainer.getChildren().add(ratingTitle);
        ratingContainer.getChildren().add(starContainer);
        ratingTimeContainer.getChildren().add(ratingContainer);

        HBox timeContainer = new HBox();
        timeContainer.getStyleClass().add("timeContainer");
        
        Label timeTitle = new Label("Cook time: ");
        timeTitle.getStyleClass().add("infoTitle");

        Label cookTime = new Label(recipes.getString("cook_time") + " minutes");
        cookTime.getStyleClass().add("cookTime");

        timeContainer.getChildren().add(timeTitle);
        timeContainer.getChildren().add(cookTime);
        ratingTimeContainer.getChildren().add(timeContainer);

        Button submitButton = new Button("Visit this recipe ->");
        submitButton.getStyleClass().add("submitButton");

        submitButton.setOnAction(event -> {
          this.events.recipe(this.username, name, event);
        });
        ratingTimeContainer.getChildren().add(submitButton);
        recipeCard.getChildren().add(ratingTimeContainer);

        this.recipeScroller.getChildren().add(recipeCard);
      }

    } catch (SQLException e) {
      System.err.println("Something went wrong when " 
                       + "populating the recipe list:\n" + e.getMessage());
    }
  }
  
  /**
   * Method called whenever user presses key.
   * If key is ENTER, search() is called.
   */
  @FXML
  public void checkKey(KeyEvent event) {
    if (event.getCode() == KeyCode.ENTER) {
      search();
    }
  }
  
  /**
   * Method called to sort the resultset based on user's choice.
   *
   * @param viewType - type of SQL view to choose from, an integer in the range 0-3.
   */
  public void sortList(int viewType) {
    String sortType = sorting.getValue().toString();

    if (sortType.equals("Sort by rating")) {
      this.populateScroller(tools.selectOrderRating(viewType));
      return;
    }

    if (sortType.equals("Sort by time")) {
      this.populateScroller(tools.selectOrderTime(viewType));
      return;
    }

    if (sortType.equals("Sort by...")) {
      this.populateScroller(tools.selectViewNoOrder(viewType));
      return;
    }
  }
  
  /**
   * Method called when user initiates filtering/sorting.
   */
  @FXML
  public void search() {

    String choice = searchMethod.getValue().toString();
    String value = searchBar.getText();

    if (choice.equals("Filter by name")) {
      recipe.filterByName(value);
      this.sortList(1);
      return;

    } 
    
    if (choice.equals("Filter by tags")) {
      recipe.filterByTag(value);
      this.sortList(2);
      return;
    }

    if (choice.equals("Filter by ingredients")) {
      recipe.filterByIngredient(value);
      this.sortList(3);
      return;
    }

    if (choice.equals("Filter by...")) {
      this.sortList(0);
    }
  }

  public void setUname(String username) {
    this.username = username;
  }

  /**
   * All the menu bar button events.
   */
  public void browse(ActionEvent e) {
    events.browse(this.username, e);
  }

  public void message(ActionEvent e) {
    events.message(this.username, e);
  }

  public void faves(ActionEvent e) {
    events.faves(this.username, e);
  }

  public void dinner(ActionEvent e) {
    events.dinner(this.username, e);
  }

  public void add(ActionEvent e) {
    events.add(this.username, e);
  }

  public void home(ActionEvent e) {
    events.home(this.username, e);
  }

  public void help(ActionEvent e) { 
    events.help(this.username, e);
  }
}

