package cookbook;

import cookbook.backend.ShoppingList;
import java.util.Calendar;
import java.util.List;
import java.util.Map;
import java.util.TimeZone;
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
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;
import javafx.stage.Stage;


/**
 * Controller class for the shopping list page.
 */
public class ShoppingListController {
  private Stage stage;
  private Scene scene;
  private Parent root;
  private String username;
  private ButtonEvents events = new ButtonEvents();
  private ShoppingList shoppingListObj = new ShoppingList();
  private ShoppingList chosenWeek = new ShoppingList();
  private AnimationButton animation = new AnimationButton();

  @FXML private Button browseButton;
  @FXML private Button homeButton;
  @FXML private Button favesButton;
  @FXML private Button addButton;
  @FXML private Button messageButton;
  @FXML private Button helpButton;
  @FXML private Button backButton;


  @FXML 
  private ChoiceBox<String> weeks;

  @FXML
  private ListView<String> shoppingListItemsView;

  @FXML
  private Button removeButton = new Button("Remove");


  /**
   * Initialises the page.

   * @param username Passes username.
   */
  public void setUname(String username) {
    animation.setAnimation(homeButton);
    animation.setAnimation(favesButton);
    animation.setAnimation(addButton);
    animation.setAnimation(browseButton);
    animation.setAnimation(helpButton);
    animation.setAnimation(messageButton);
    animation.setAnimation(backButton);
    this.username = username;
    this.populateWeeks();
  }


  /**
   * Loads the ingredients and creates remove buttons.

   * @param username Passes username to the method.
   * @param selectedWeek Week selected by user passed.
   */
  public void loadShoppingList(String username, String selectedWeek) {
    List<Map<String, Object>> shoppingList = shoppingListObj.getShoppingList(
        username, selectedWeek
    );
    ObservableList<String> shoppingListItems = FXCollections.observableArrayList();
    shoppingListItems.clear();

    for (Map<String, Object> itemData : shoppingList) {
      int shoppingId = (int) itemData.get("shopping_id");
      String ingredientName = (String) itemData.get("ingredient_name");
      float amount = (float) itemData.get("amount");
      String measurementName = (String) itemData.get("measurement_name");

      String item = String.format(
          "%d\t%s\t%.2f\t%s", shoppingId, ingredientName, amount, measurementName);
      shoppingListItems.add(item);
    }
  
    shoppingListItemsView.setCellFactory(param -> new ListCell<String>() {
      private Button removeButton = new Button("Remove");
      private GridPane gridPane = new GridPane();
      private Label lblIngredient = new Label();
      private Label lblAmount = new Label();
      private Label lblMeasurement = new Label();
      {
        gridPane.setAlignment(Pos.CENTER_LEFT);
        gridPane.setHgap(10);

        ColumnConstraints column1 = new ColumnConstraints();
        column1.setHgrow(Priority.ALWAYS);
        column1.setFillWidth(true);
        gridPane.getColumnConstraints().addAll(column1, 
            new ColumnConstraints(), new ColumnConstraints());

        removeButton.setStyle("-fx-background-color: #f5112f; -fx-text-fill: white;");
        removeButton.setOnMouseEntered(e -> removeButton.setStyle(
            "-fx-background-color: #d41c3c; -fx-text-fill: white;"));
        removeButton.setOnMouseExited(e -> removeButton.setStyle(
            "-fx-background-color: #f5112f; -fx-text-fill: white;"));
        removeButton.setOnAction(event -> {
          int selectedIndex = getIndex();
          if (selectedIndex >= 0) {
            String selectedItem = getItem();
            deleteItem(selectedItem);
            shoppingListItemsView.getItems().remove(selectedIndex);
          }
        });
      
        gridPane.add(lblIngredient, 0, 0);
        gridPane.add(lblAmount, 1, 0);
        gridPane.add(lblMeasurement, 2, 0);
        gridPane.add(removeButton, 3, 0);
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

        @Override
        protected void updateItem(String item, boolean empty) {
          super.updateItem(item, empty);
          if (empty || item == null) {
            setGraphic(null);
          } else {
              // Split the item string into its components
              String[] itemComponents = item.split("\t");
              if (itemComponents.length >= 4) {
                String ingredientName = itemComponents[1].trim();
                String amount = itemComponents[2].trim();
                String measurementName = itemComponents[3].trim();

                lblIngredient.setText(transformIngredientName(ingredientName));
                lblAmount.setText(amount);
                lblMeasurement.setText(measurementName);

                setGraphic(gridPane);
                setText(null);
              }
          }
        }
      });

    shoppingListItemsView.setItems(shoppingListItems);
  }


  /**
   * Deletes items from the database.

   * @param selectedItem Selected by user.
   */
  public void deleteItem(String selectedItem) {
    String[] itemParts = selectedItem.split("\t");
    String shoppingId = itemParts[0];
    shoppingListObj.deleteIngredient(shoppingId);
  }


  /**
   * Gets the remaining weeks of the year.

   * @return Returns an integer of remaining weeks.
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
   * Populates the weeks variable.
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
   * User selects week, and the listview is populated.

   * @param e Event handler.
   */
  public void onWeekChoice(ActionEvent e) {
    int selectedWeek = Integer.parseInt(this.weeks.getValue().split(" ")[1]);
    String selectedWeekString = String.valueOf(selectedWeek);
    loadShoppingList(username, selectedWeekString);
  }


  public void back(ActionEvent e) {
    events.backShopping(username, e);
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


  /**
   * Shows the scene.

   * @param e Event.
   * @param loader Loads the FXML page.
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

}
