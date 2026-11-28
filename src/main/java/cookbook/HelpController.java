package cookbook;

import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import javafx.stage.Window;


/**
 * Controller class for help page.
 */
public class HelpController {
  private Stage stage;
  private Scene scene;
  private Parent root;
  private String username;
  private ButtonEvents events = new ButtonEvents();
  private AnimationButton animation = new AnimationButton();
  @FXML
  private ListView<HelpObject> listView;
  @FXML
  private TextField searchBar;

  
  @FXML
  private Button browseButton;

  @FXML
  private Button homeButton;

  @FXML
  private Button favesButton;

  @FXML
  private Button addButton;

  @FXML
  private Button dinnerButton;

  @FXML
  private Button messageButton;

  private ObservableList<HelpObject> allQuestions;

  public void setUname(String username) {
    this.username = username;
  }

  /**
   * Loads the scene.

   * @param e Event.
   * @param loader Loads the FXML.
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
   * Initializes the page.
   */
  public void initialize() {
    animation.setAnimation(homeButton);
    animation.setAnimation(favesButton);
    animation.setAnimation(addButton);
    animation.setAnimation(dinnerButton);
    animation.setAnimation(browseButton);
    animation.setAnimation(messageButton);

    listView.setCellFactory(param -> new ListCell<HelpObject>() {
      @Override
      protected void updateItem(HelpObject item, boolean empty) {
        super.updateItem(item, empty);
        if (item == null || empty) {
            setText(null);
            setGraphic(null);
        } else {
            setText(item.getName());
        }
          }
      });

    listView.getSelectionModel().selectedItemProperty().addListener(
        (observable, oldValue, newValue) -> {
        if (newValue != null) {
          String path = newValue.getFxmlPath();
          Window window = listView.getScene().getWindow();

          if (path.equals("HelpCreateRecipe.fxml")) {
            events.helpCreateRecipe(this.username, window);
            return;
          }

          if (path.equals("HelpBrowsePage.fxml")) {
            events.helpBrowsePage(this.username, window);
            return;
          }

          if (path.equals("HelpNewMessage.fxml")) {
            events.helpNewMessage(this.username, window);
            return;
          }
          
          if (path.equals("HelpWeeklyDinner.fxml")) {
            events.helpWeeklyDinner(this.username, window);
            return;
          }
          
          if (path.equals("HelpWelcomePage.fxml")) {
            events.helpWelcomePage(this.username, window);
            return;
          }
          
          if (path.equals("HelpFavourites.fxml")) {
            events.helpFavourites(this.username, window);
            return;
          }
        }
      });

    populateListView();
  }

  private void populateListView() {
    listView.getItems().add(
        new HelpObject("Help for create a new recipe", "HelpCreateRecipe.fxml"));
    listView.getItems().add(
        new HelpObject("Help for browse all recipes", "HelpBrowsePage.fxml"));
    listView.getItems().add(
        new HelpObject("Help for sharing a recipe", "HelpNewMessage.fxml"));
    listView.getItems().add(
        new HelpObject("Help for weekly dinner", "HelpWeeklyDinner.fxml"));
    listView.getItems().add(
        new HelpObject("Help for welcome page", "HelpWelcomePage.fxml"));
    listView.getItems().add(
        new HelpObject("Help for favourites page", "HelpFavourites.fxml"));

    allQuestions = listView.getItems();
  }


  /**
  * Does the search.
  */
  @FXML
  public void doSearch() {
    ObservableList<HelpObject> searchOutcome = allQuestions.filtered(
        helpObject -> helpObject.getName().toLowerCase().contains(searchBar.getText().toLowerCase())
    );
    listView.setItems(searchOutcome);
  }

  public void back(ActionEvent e) { 
    events.home(this.username, e);
  }

  public void home(ActionEvent e) { 
    events.home(this.username, e);
  }

  public void browse(ActionEvent e) { 
    events.browse(this.username, e);
  }

  public void faves(ActionEvent e) { 
    events.faves(this.username, e);
  }

  public void add(ActionEvent e) { 
    events.add(this.username, e);
  }

  public void dinner(ActionEvent e) { 
    events.dinner(this.username, e);
  }

  public void message(ActionEvent e) { 
    events.message(this.username, e);
  }


  private static class HelpObject {
    private String name; 
    private String fxmlPath;

    public HelpObject(String name, String fxmlPath) {
      this.name = name;
      this.fxmlPath = fxmlPath;
    }

    public String getName() {
      return name;
    }

    public String getFxmlPath() {
      return fxmlPath;
    }

    @Override
    public String toString() {
      return name;
    }
  }

  @FXML
  private Button createRecipeBtn;
  @FXML
  private Button navigateBtn;
  @FXML
  private Button changeAmountBtn;
  @FXML
  private Button displayRecipeBtn;

  @FXML
  private void openHowToCreateRecipe(ActionEvent e) throws Exception {
    events.openHowToCreateRecipe(e, username);
  }

  @FXML
  private void openHowToNavigate(ActionEvent e) throws Exception {
    events.openHowToNavigate(e, username);
  }

  @FXML
  private void openHowToChangeAmount(ActionEvent e) throws Exception {
    events.openHowToChangeAmount(e, username);
  }

  @FXML
  private void openHowToDisplayRecipe(ActionEvent e) throws Exception {
    events.openHowToDisplayRecipe(e, username);
  }

}
