package cookbook;

import cookbook.backend.Rating;
import cookbook.backend.Recipe;
import java.sql.ResultSet;
import java.sql.SQLException;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

/**
 * Controller for the page that lists the user's favourite recipes.
 */
public class FavouritesController {
  private String username;
  private AnimationButton animation = new AnimationButton();
  private ButtonEvents events = new ButtonEvents();
  private Recipe recipe = new Recipe();
  private Rating rtools = new Rating();
  @FXML private VBox recipeScroller;
  @FXML private Label recipeNameLabel;
  @FXML private Label recipeDescriptionLabel;
  @FXML private Label recipeIngredientsLabel;
  @FXML private Button searchButton;
  @FXML private TextField searchBar;
  @FXML private Button homeButton;
  @FXML private Button browseButton;
  @FXML private Button addButton;
  @FXML private Button dinnerButton;
  @FXML private Button helpButton;
  @FXML private Button messageButton;

  /**
   * Method to set the userename.

   * @param username is the username.
   */
  public void setUname(String username) {
    this.username = username;
    this.populateScroller(recipe.getFavoriteRecipes(username));

  }

  @FXML
  private void initialize() {

    animation.setAnimation(homeButton);
    animation.setAnimation(browseButton);
    animation.setAnimation(addButton);
    animation.setAnimation(dinnerButton);
    animation.setAnimation(helpButton);
    animation.setAnimation(messageButton);
  }
  
  /**
   * Method responsible for populating the scroller with 
   * styled recipes, same as in BrowseController.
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
        
        ResultSet imgPath = recipe.getImg(recipes.getInt("recipe_id"));
        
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
   * Method that is used for the searching.

   * @param event is the action event.
   */
  @FXML
  public void search(ActionEvent event) {
    this.populateScroller(recipe.filterFavsName(this.username, searchBar.getText().strip()));
  }    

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
