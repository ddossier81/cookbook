package cookbook;

import cookbook.backend.Recipe;
import cookbook.backend.ShoppingList;
import cookbook.backend.WeeklyDinnerList;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.TimeZone;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

/**
 * Controller responsible for the create new dinner list page's functionality.
 */
public class CreateNewList {

  private String username;
  private ButtonEvents events = new ButtonEvents();
  private ArrayList<ArrayList<String>> recipes = new ArrayList<ArrayList<String>>();
  private AnimationButton animation = new AnimationButton();
  private ShoppingList shoppingWeek = new ShoppingList();
  // public 
  private String[] week = {"Monday", "Tuesday", 
                           "Wednesday", "Thursday", 
                           "Friday", "Saturday", "Sunday"};
  @FXML private ChoiceBox<String> starter;
  @FXML private ChoiceBox<String> main;
  @FXML private ChoiceBox<String> dessert;
  @FXML private ChoiceBox<String> weeks;
  @FXML private ChoiceBox<String> days;
  @FXML private TextField dinnerName;
  @FXML private VBox submitPanel;

  @FXML private Button browseButton;
  @FXML private Button homeButton;
  @FXML private Button favesButton;
  @FXML private Button addButton;
  @FXML private Button messageButton;
  @FXML private Button helpButton;
  
  /**
   * Controller method called upon its initialization.
   *
   * @param username - currently logged in user's username.
   */
  public void initialize(String username) {
    animation.setAnimation(homeButton);
    animation.setAnimation(favesButton);
    animation.setAnimation(addButton);
    animation.setAnimation(browseButton);
    animation.setAnimation(helpButton);
    animation.setAnimation(messageButton);
    this.populateWeeks();
    this.getRecipes();
    this.populateStarter();
    this.setUname(username);
  }
  
  public void setUname(String username) {
    this.username = username;
  }
  
  /**
   * Method to populate the choicebox for the main dish, upon starter's selection.
   */
  public void populateMain(ActionEvent event) {
    String choice = this.starter.getValue();
    ObservableList<String> selectors = this.populateOmitChoice(choice);
    this.main.setItems(selectors);
    this.dessert.setItems(selectors);
  }
  
  /**
   * Method to populate the choicebox for the dessert dish, upon main's selection.
   */
  public void populateDessert(ActionEvent event) {
    String choice = this.main.getValue();
    ObservableList<String> selectors = this.populateOmitChoice(choice);
    selectors.remove(this.starter.getValue());
    this.dessert.setItems(selectors);
  }
  
  /**
  * Method called upon dinner submit, checking if every field is filled in.
  */
  public void onDinnerSubmit(ActionEvent e) {
    if (this.starter.getValue() != null
        && this.main.getValue() != null
        && this.dessert.getValue() != null
        && this.days.getValue() != null
        && this.weeks.getValue() != null
        && this.dinnerName.getText() != null) {
      
      WeeklyDinnerList listTools = new WeeklyDinnerList(this.username);
      
      String mainId = "1";
      String starterId = "2";
      String dessertId = "3";

      for (ArrayList<String> element : recipes) {
        if (element.contains(this.main.getValue())) {
          mainId = element.get(0);
        }

        if (element.contains(this.starter.getValue())) {
          starterId = element.get(0);
        }

        if (element.contains(this.dessert.getValue())) {
          dessertId = element.get(0);
        }
      }
        

      String dayNum = Integer.toString(Arrays.asList(this.week).indexOf(this.days.getValue()) + 1);
        
      if (!this.checkDinnerNumber(this.weeks.getValue().split(" ")[1], dayNum, listTools)) {
        this.addNotification("Limit exceeded (3)!", "failSubmit");
        return;
      }

      listTools.addDinner(this.weeks.getValue().split(" ")[1], 
                          dayNum, 
                          starterId, 
                          mainId, 
                          dessertId,
                          this.dinnerName.getText());
      shoppingWeek.addIngredientsToShoppingList(username, this.weeks.getValue().split(" ")[1]);
      this.starter.setValue(null);
      this.main.setValue(null);
      this.dessert.setValue(null);
      this.addNotification("Successfully added!", "successSubmit");
      return;
    }
    this.addNotification("Please fill in all fields!", "failSubmit");
  }
  
  /**
   * Method responsible for adding a notification into the layout upon submission.
   *
   * @param msg - message to append.
   * @param styleClass - css style to apply.
   */
  public void addNotification(String msg, String styleClass) {
    VBox success = new VBox();
    Label successLabel = new Label(msg);
    successLabel.getStyleClass().add("successLabel");
    success.getStyleClass().add("success");
    success.getStyleClass().add(styleClass);
    success.getChildren().add(successLabel);
    Timeline timeline = new Timeline();
    KeyValue fadeOut = new KeyValue(success.opacityProperty(), 0);
    KeyFrame fadeOutFrame = new KeyFrame(Duration.seconds(2), fadeOut);
    timeline.getKeyFrames().add(fadeOutFrame);
    this.submitPanel.getChildren().add(success);
    timeline.play();
    timeline.setOnFinished(event -> {
      this.submitPanel.getChildren().remove(success);
    });
  }
  
  /**
   * Method called when user makes a choice in one of the choiceboxes,
   * and was designed to omit the previous choice from the next box's selection.
   * Partially broken, don't mind it :DD
   */
  public ObservableList<String> populateOmitChoice(String choice) {
    ObservableList<String> selectors = FXCollections.observableArrayList();

    for (ArrayList<String> e : recipes) {
      if (choice != null) {
        if (!choice.equals(e.get(1))) {
          selectors.add(e.get(1));
          continue;
        }
      }
      selectors.add(e.get(1));
    }
    return selectors;
  }
  
  /**
   * Method that populates the starter choicebox with recipes.
   */
  public void populateStarter() {
    ObservableList<String> selectors = FXCollections.observableArrayList();

    for (ArrayList<String> e : recipes) {
      selectors.add(e.get(1));
    }

    this.starter.setItems(selectors);
  }
  
  /**
   * Method that fetches recipes for the user to choose from.
   */
  public void getRecipes() {
    try {
      Recipe fetchRecipes = new Recipe();
      ResultSet fetchedRecipes = fetchRecipes.selectNoDetails();
      
      int i = 0;
      while (fetchedRecipes.next()) {
        ArrayList<String> row = new ArrayList<String>();
        row.add(fetchedRecipes.getString("recipe_id"));
        row.add(fetchedRecipes.getString("name"));

        this.recipes.add(i, row);
        i++;
      }
    } catch (SQLException e) {
      System.err.println("Something went wrong when fetching recipes:\n" + e.getMessage());
    }
  }
  
  /**
   * Method responsible for calculating how many weeks are left of the current year.
   */
  public int getWeeksLeft() {
    // Calculating the remaining full weeks of the year
    Calendar calendar = Calendar.getInstance(TimeZone.getDefault());
    calendar.setFirstDayOfWeek(Calendar.MONDAY);
    int currentWeek = calendar.get(Calendar.WEEK_OF_YEAR);

    // Getting the last day of current year (i.e. december 31st)
    Calendar endOfYear = Calendar.getInstance();
    endOfYear.set(Calendar.MONTH, Calendar.DECEMBER);
    endOfYear.set(Calendar.DAY_OF_MONTH, 31);

    // Getting the total number of weeks in the time period from
    // the beginning of the year to december 31st
    int weeks = endOfYear.getActualMaximum(Calendar.WEEK_OF_YEAR);

    // Getting the total number of whole weeks left
    int weeksLeft = weeks - currentWeek;
    return weeksLeft;
  }
  
  /**
   * Method populates the choicebox with days upon week choice,
   * calculating the number of days left of the chosen week.
   */
  public void onWeekChoice(ActionEvent e) {
    int chosenWeek = Integer.parseInt(this.weeks.getValue().split(" ")[1]);
    // Getting the number of days left in chosen week
    // Subtracting 8 instead of 7 because calendar returns
    // current day of week + 1 (i.e wednesday = 4 here, not 3)
    // apparently because first value is sunday, idk why
    Calendar calendar = Calendar.getInstance();
    int currentWeek = calendar.get(Calendar.WEEK_OF_YEAR);
    if (currentWeek == chosenWeek) {
      this.populateDays(calendar.get(Calendar.DAY_OF_WEEK));
    } else {
      this.populateDays(1);
    }
  }
  
  /**
   * Method populates the weeks choicebox,
   * adding as many weeks as there are left of this year.
   */
  public void populateWeeks() {
    ObservableList<String> selectors = FXCollections.observableArrayList();

    int yearWeeks = this.getWeeksLeft();

    int weeksGone = 52 - yearWeeks;
    for (int i = 1; i <= yearWeeks; i++) {
      selectors.add(String.format("Week %s", i + weeksGone));
    }
    this.weeks.setItems(selectors);
  }
  
  /**
   * Method called by onWeekChoice to insert the days of the week, as strings,
   * corresponding to the day numbers.
   *
   * @param daysToAdd - total number of days left of the current week.
   */
  public void populateDays(int daysToAdd) {

    ObservableList<String> selectors = FXCollections.observableArrayList();
    
    for (int i = daysToAdd; i <= 7; i++) {
      selectors.add(String.format("%s", this.week[i - 1]));
    }
    this.days.setItems(selectors);

  }
  
  /**
   * Method responsible for preventing the user from adding more than 3 dinners per day.
   *
   * @param week - Week number passed in as a string.
   * @param day - Day number passed in as a string.
   * @param listTools - Instance of WeeklyDinnerList backend class to use for queries.
   * @return a boolean, true if more dinners can be added, false if not.
   */
  public boolean checkDinnerNumber(String week, String day, WeeklyDinnerList listTools) {
    try {
      ResultSet weeklyDinner = listTools.getWeeklyDinnerByWeekDay(week, day);
      String dinnerId = null;
      while (weeklyDinner.next()) {
        dinnerId = weeklyDinner.getString("dinner_id");
      }

      if (dinnerId == null) {
        return true;
      }

      ResultSet dinners = listTools.getDinnersById(dinnerId);
      int rowCount = 0;

      while (dinners.next()) {
        rowCount++;
      }
      return rowCount >= 3 ? false : true;
    } catch (SQLException e) {
      this.addNotification("Something went wrong, sorry!", "failSubmit");
      System.err.println("Something went wrong when "
                        + "fetching dinners by week and day:\n" + e.getMessage());
      return false;
    }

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
