package cookbook;

import cookbook.backend.Recipe;
import cookbook.backend.WeeklyDinnerList;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;


/**
 * Controller class for the weekly dinner page.
 */
public class WeeklyDinnerController {
  private Stage stage;
  private Scene scene;
  private Parent root;
  private String username;
  private ButtonEvents events = new ButtonEvents();
  private WeeklyDinnerList weeklyList;
  private String weekNum = null;

  @FXML private VBox dinnerLists;
  
  @FXML private VBox dayList;
  @FXML private VBox dayDinnerContainer;
  @FXML private Label selectedDay;

  private AnimationButton animation = new AnimationButton();

  @FXML private Button browseButton;
  @FXML private Button homeButton;
  @FXML private Button favesButton;
  @FXML private Button addButton;
  @FXML private Button messageButton;
  @FXML private Button helpButton;
  @FXML private Button shoppingButton;
  
  private String[] week = {
    "Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday"
    };

  /**
   * Initialises the page methods.

   * @param username Passed in.
   */
  public void initialize(String username) {
    animation.setAnimation(homeButton);
    animation.setAnimation(shoppingButton);
    animation.setAnimation(favesButton);
    animation.setAnimation(addButton);
    animation.setAnimation(browseButton);
    animation.setAnimation(helpButton);
    animation.setAnimation(messageButton);
    this.username = username;
    this.weeklyList = new WeeklyDinnerList(this.username);
    this.loadDinnerLists();
    // listTools 
  }
  
  /**
   * Days highlighted.
   */
  public void highlightDays() {
    for (Node e : dayList.getChildren()) {

      try {
        e.getStyleClass().remove("highlighted");
        String day = Integer.toString(Arrays.asList(this.week).indexOf(((Button) e).getText()) + 1);
        ResultSet weeklyDinner = this.weeklyList.getWeeklyDinnerByWeekDay(this.weekNum, day);
        if (weeklyDinner.next()) {
          e.getStyleClass().add("highlighted");
        }
      } catch (SQLException err) {
        System.err.println(
            "Something went wrong when highlighting days with recipes:\n" 
            + err.getMessage());
      }
    }
  }

  /**
   * Loads the dinner lists.
   */
  public void loadDinnerLists() {
    ResultSet list = weeklyList.getAllWeeklyDinnersByWeek();
    try {
      if (!list.isBeforeFirst()) {
        return;
      }

      ArrayList<String> weeks = new ArrayList<String>();
      while (list.next()) {
        String num = list.getString(("week_num"));
        if (!weeks.contains(num)) {
          weeks.add(num);
        }
      }
      
      this.dinnerLists.getChildren().clear();
      for (String num : weeks) {
        Button dinnerList = new Button();
        dinnerList.getStyleClass().add("scrollerButton");
        dinnerList.setOnAction(this::onDinnerClick);
        dinnerList.setText(String.format("Week %s Dinner List", num));
        this.dinnerLists.getChildren().add(dinnerList);
      }
    } catch (SQLException err) {
      System.err.println("Something went wrong when unpacking dinner lists:\n" + err.getMessage());
    }
  }
  
  /**
   * Handles day selection on the page.

   * @param e Event handler.
   */
  public void onSelectDay(ActionEvent e) {
    this.dayList.getChildren().forEach(child -> {
      child.getStyleClass().remove("selected");
    });

    Button selectedDay = ((Button) e.getTarget());
    selectedDay.getStyleClass().add("selected");
    this.selectedDay.setText(selectedDay.getText());
    this.getDinnerList(
        Integer.toString(Arrays.asList(this.week).indexOf(selectedDay.getText()) + 1));
  }


  /**
   * Handles dinner operations from user.

   * @param e Event handler.
   */
  public void onDinnerClick(ActionEvent e) {

    for (Node dinner : this.dinnerLists.getChildren()) {
      ((Button) dinner).getStyleClass().remove("selectedDinner"); 
    }

    Button weekButton = (Button) e.getTarget();
    this.weekNum = weekButton.getText().split(" ")[1];
    weekButton.getStyleClass().add("selectedDinner");
    this.highlightDays();
  }
    
  /**
   * Gets the dinner list, from the database.

   * @param day Day passed in for a specific dinner.
   */
  public void getDinnerList(String day) {
    
    try {
      this.dayDinnerContainer.getChildren().clear();
      ResultSet weeklyDinner = this.weeklyList.getWeeklyDinnerByWeekDay(this.weekNum, day);
      String id = null;
      while (weeklyDinner.next()) {
        id = weeklyDinner.getString("dinner_id");
      }

      if (id == null) {
        /* <VBox styleClass="noRecipes">
              <Label styleClass="noLabel" text="No dinners available this day :("/>
            </VBox> */
        
        VBox noRecipes = new VBox();
        noRecipes.getStyleClass().add("noRecipes");
        Label noLabel = new Label("No dinners available this day :(");
        noLabel.getStyleClass().add("noLabel");
        noRecipes.getChildren().add(noLabel);
        this.dayDinnerContainer.getChildren().add(noRecipes);
        return;
      }
      
      Recipe recipeTools = new Recipe();
      ResultSet dinners = this.weeklyList.getDinnersById(id);

      while (dinners.next()) {

        String name = dinners.getString("name");
        String starterId = dinners.getString("starter_id");
        String dinnerId = dinners.getString("dinner_id");
        String dessertId = dinners.getString("dessert_id");
        
        VBox meal = new VBox();
        meal.getStyleClass().add("meal");
        Label dinnerName = new Label("- " + name);
        dinnerName.getStyleClass().add("dinnerName");
        meal.getChildren().add(dinnerName);

        ResultSet starter = recipeTools.searchById(starterId);
        ResultSet dinner = recipeTools.searchById(dinnerId);
        ResultSet dessert = recipeTools.searchById(dessertId);
        
        this.addRecipe(starter, "Starter:", meal);
        this.addRecipe(dinner, "Dinner:", meal);
        this.addRecipe(dessert, "Dessert:", meal);
        this.dayDinnerContainer.getChildren().add(meal);
      }


    } catch (SQLException e) {
      System.err.println("Something went wrong when fetching dinners:\n" + e.getMessage());
    }
  }

  private void addRecipe(ResultSet info, String text, VBox meal) {
    try {
      while (info.next()) {
        HBox recipe = new HBox();
        recipe.getStyleClass().add("recipe");
        Label recipeTitle = new Label(text);
        recipeTitle.getStyleClass().add("recipeTitle");
        Label recipeName = new Label(info.getString("name"));
        recipeName.getStyleClass().add("recipeName");
        recipe.getChildren().add(recipeTitle);
        recipe.getChildren().add(recipeName);
        meal.getChildren().add(recipe);
      }
    } catch (SQLException e) {
      System.err.println("Something went wrong when populating the recipes:\n" + e.getMessage());
    }
  }

  public void createNew(ActionEvent e) {
    this.events.createNew(this.username, e); 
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


  public void add(ActionEvent e) {
    events.add(this.username, e);
  }

  public void home(ActionEvent e) {
    events.home(this.username, e);
  }

  public void help(ActionEvent e) { 
    events.help(this.username, e);
  }

  public void shopping(ActionEvent e) {
    events.shopping(this.username, e);
  }

  /**
   * Shows the scene of the page.

   * @param e Event handler.
   * @param loader Loads the FXML page.
   */
  public void showScene(ActionEvent e, FXMLLoader loader) {
    stage = (Stage) ((Node) e.getSource()).getScene().getWindow();
    scene = new Scene(root);
    stage.setScene(scene);
    stage.setResizable(false);
    stage.show();
  }

  public FXMLLoader load(String pathToFile) {
    return new FXMLLoader(getClass().getResource(pathToFile));
  }


}
