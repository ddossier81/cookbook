package cookbook;

import java.io.IOException;
import javafx.event.ActionEvent;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.stage.Window;

/**
 * Navigation between pages: loads a view, hands it the signed-in user and shows it.
 */
public class ButtonEvents {
  
  private Stage stage;
  private Scene scene;
  private Parent root;

  /**
   * Goes back from the message class.

   * @param username is the username
   * @param e is the action event
   */
  
  public void backMessage(String username, ActionEvent e) {
    try {
      FXMLLoader loader = load("Messages.fxml");
      root = loader.load();
      MessagesController controller = loader.getController();
      controller.setUname(username);
      showScene(e, loader);
    } catch (IOException err) {
      System.err.println("Something went wrong when loading the messages: " + err.getMessage());
    }
  }

  /**
   * Goes back from the shopping page.

   * @param username is the username.
   * @param e is the action event
   */
  public void backShopping(String username, ActionEvent e) {
    try {
      FXMLLoader loader = load("WeeklyDinner.fxml");
      root = loader.load();
      WeeklyDinnerController controller = loader.getController();
      controller.initialize(username);
      showScene(e, loader);
    } catch (IOException err) {
      System.err.println("Something went wrong when loading the messages: " + err.getMessage());
    }
  }

  /**
   * Goes back to the help page.

   * @param username is the username
   * @param e is the action event.
   */
  public void backHelp(String username, ActionEvent e) {
    try {
      FXMLLoader loader = load("Help.fxml");
      root = loader.load();
      HelpController controller = loader.getController();
      controller.setUname(username);
      showScene(e, loader);
    } catch (IOException err) {
      System.err.println("Something went wrong when loading the messages: " + err.getMessage());
    }
  }

  /**
   * Shows the shopping page.

   * @param username is the username.
   * @param e is the action event
   */
  public void shopping(String username, ActionEvent e) {
    try {
      FXMLLoader loader = load("shoppingList.fxml");
      root = loader.load();
      ShoppingListController controller = loader.getController();
      controller.setUname(username);
      showScene(e, loader);
    } catch (IOException err) {
      System.err.println("Something went wrong when loading the shopping page: " 
          + err.getMessage());
    }
  }

  /**
   * Loads the browse page.

   * @param username is the username
   * @param e is the action event
   */
  public void browse(String username, ActionEvent e) {
    try {
      FXMLLoader loader = load("BrowsePageLayout.fxml");
      root = loader.load();
      BrowseController controller = loader.getController();
      controller.setUname(username);
      showScene(e, loader);
    } catch (IOException err) {
      System.err.println("Something went wrong when loading the weekly dinner:" + err.getMessage());
      err.printStackTrace();
    }
  }
  
  /**
   * Shows the comments.

   * @param username is the username
   * @param recipeId is the recipe ID
   * @param e is the action event
   */
  public void comment(String username, String recipeId, ActionEvent e) {
    try {
      FXMLLoader loader = load("Comments.fxml");
      root = loader.load();
      CommentsController controller = loader.getController();
      controller.setUname(username);
      showScene(e, loader);
    } catch (IOException err) {
      System.err.println("Something went wrong when loading the comments:\n" + err.getMessage());
    }
  }

  /**
   * Shows the message page.

   * @param username is the username
   * @param e is the action event
   */
  public void message(String username, ActionEvent e) {
    try {
      FXMLLoader loader = load("Messages.fxml");
      root = loader.load();
      MessagesController controller = loader.getController();
      controller.setUname(username);
      showScene(e, loader);
    } catch (IOException err) {
      System.err.println("Something went wrong when loading the weekly dinner:" + err.getMessage());
    }
  }

  /**
   * Shows the favourites page.

   * @param username is the username
   * @param e is the action event
   */
  public void faves(String username, ActionEvent e) {
    try {
      FXMLLoader loader = load("Favourites.fxml");
      root = loader.load();
      FavouritesController controller = loader.getController();
      controller.setUname(username);
      showScene(e, loader);
    } catch (IOException err) {
      System.err.println("Something went wrong when loading the weekly dinner:" + err.getMessage());
    }
  }

  /**
   * Shows the create a new dinner list page.

   * @param username is the username.
   * @param e is the action event
   */
  public void createNew(String username, ActionEvent e) {
    try {
      FXMLLoader loader = load("CreateNewDinnerList.fxml");
      root = loader.load();
      CreateNewList controller = loader.getController();
      controller.initialize(username);
      showScene(e, loader);
    } catch (IOException err) {
      System.err.println("Something went wrong when loading the weekly dinner:");
      err.printStackTrace();
    }
  }

  /**
   * Shows the dinner page.

   * @param username is the username.
   * @param e is the action event
   */
  public void dinner(String username, ActionEvent e) {
    try {
      FXMLLoader loader = load("WeeklyDinner.fxml");
      root = loader.load();
      WeeklyDinnerController controller = loader.getController();
      controller.initialize(username);
      showScene(e, loader);
    } catch (IOException err) {
      System.err.println("Something went wrong when loading the weekly dinner:" + err.getMessage());
    }
  }

  /**
   * Shows the new recipe page.

   * @param username is the username
   * @param e is action event
   */
  public void add(String username, ActionEvent e) {
    try {
      FXMLLoader loader = load("NewRecipe.fxml");
      root = loader.load();
      NewRecipeController controller = loader.getController();
      controller.setUname(username);
      showScene(e, loader);
    } catch (IOException err) {
      System.err.println("Something went wrong when loading the new recipe:\n" + err.getMessage());
      err.printStackTrace();
    }
  }

  /**
   * Shows the welcome page.

   * @param username is the username.
   * @param e is the action event
   */
  public void home(String username, ActionEvent e) {
    try {
      FXMLLoader loader = load("WelcomePage.fxml");
      root = loader.load();
      WelcomePageController controller = loader.getController();
      controller.initialize(username);
      showScene(e, loader);
    } catch (IOException err) {
      System.err.println("Something went wrong when loading the weekly dinner:" + err.getMessage());
    }
  }
  
  /**
   * Shows the new message page.

   * @param username is the username
   * @param e is the action event
   */
  public void newMessage(String username, ActionEvent e) {
    try {
      FXMLLoader loader = load("NewMessage.fxml");
      root = loader.load();
      NewMessageController controller = loader.getController();
      showScene(e, loader);
      controller.setUname(username);
    } catch (IOException err) {
      System.err.println("Something went wrong when loading the newMessage:" + err.getMessage());
    }
  }

  /**
   * Opens the new message page to share a recipe.

   * @param username is the username
   * @param e is the action event
   * @param id is the ID
   */
  public void share(String username, ActionEvent e, String id) {
    try {
      FXMLLoader loader = load("NewMessage.fxml");
      root = loader.load();
      NewMessageController controller = loader.getController();
      controller.setUname(username);
      controller.setRecipeId(id);
      showScene(e, loader);
    } catch (IOException err) {
      System.err.println("Something went wrong when opening NewMessage:\n" + err.getMessage());
    }
  }

  /**
   * Shows the admin panel.
   */
  public void admin(String username, ActionEvent e) {
    try {
      FXMLLoader loader = load("AdminPanel.fxml");
      root = loader.load();
      AdminController controller = loader.getController();
      controller.setUname(username);
      showScene(e, loader);
    } catch (IOException err) {
      System.err.println("Something went wrong when opening the admin panel:\n" + err.getMessage());
      err.printStackTrace();
    }
  }

  /**
   * Shows the recipe page.

   * @param username is the username
   * @param selectedRecipe is the selcted recipe
   * @param e is the action event
   */
  public void recipe(String username, String selectedRecipe, ActionEvent e) {
    try {
      FXMLLoader loader = load("RecipePage.fxml");
      root = loader.load();
      RecipePageController controller = loader.getController();
      controller.setRecipe(selectedRecipe, username);
      showScene(e, loader);
    } catch (IOException err) {
      System.err.println("Something went wrong when opening the recipe page:\n" + err.getMessage());
      err.printStackTrace();
    }
  }

  /**
   * Goes back to the recipe page.

   * @param username is the username
   * @param selectedRecipe is the selected recipe
   * @param current is the current recipe
   */
  public void recipeNoEvent(String username, String selectedRecipe, Window current) {
    try {
      FXMLLoader loader = load("RecipePage.fxml");
      root = loader.load();
      RecipePageController controller = loader.getController();
      controller.setRecipe(selectedRecipe, username);
      showSceneNoEvent(current);
    } catch (IOException err) {
      System.err.println("Something went wrong when opening the recipe page:\n" + err.getMessage());
      err.printStackTrace();
    }
  }
  
  /**
   * Shows the help page.

   * @param username is the username
   * @param e is the action event
   */
  public void help(String username, ActionEvent e) {
    try {
      FXMLLoader loader = load("Help.fxml");
      root = loader.load();
      HelpController controller = loader.getController();
      controller.setUname(username);
      showScene(e, loader);
    } catch (IOException err) {
      System.err.println("Something went wrong with trying to load the help page:\n" 
          + err.getMessage());
    }
  }

  /**
   * Opens the how to create recipe page.
   */
  public void openHowToCreateRecipe(ActionEvent e, String username) {
    try {
      FXMLLoader loader = load("HowToCreateRecipe.fxml");
      root = loader.load();
      HowToCreateController controller = loader.getController();
      controller.setUname(username);
      showScene(e, loader);
    } catch (IOException err) {
      System.err.println("Something went wrong with trying to load the help page:\n"
          + err.getMessage());
    }
  }

  /**
   * Opens the how to navigate.

   * @param e is the action event
   * @param username is the username
   */
  public void openHowToNavigate(ActionEvent e, String username) {
    try {
      FXMLLoader loader = load("HowToNavigate.fxml");
      root = loader.load();
      HowToNavController controller = loader.getController();
      controller.setUname(username);
      showScene(e, loader);
    } catch (IOException err) {
      System.err.println("Something went wrong with trying to load the help page:\n" 
          + err.getMessage());
    }
  }

  /**
   * Opens the change the amount page.

   * @param e is the action event
   * @param username is the username
   */
  public void openHowToChangeAmount(ActionEvent e, String username) {
    try {
      FXMLLoader loader = load("HowToChangeAmount.fxml");
      root = loader.load();
      HowToAmountController controller = loader.getController();
      controller.setUname(username);
      showScene(e, loader);
    } catch (IOException err) {
      System.err.println("Something went wrong with trying to load the help page:\n" 
          + err.getMessage());
    }
  }

  /**
   * Opens the how to display recipe page.

   * @param e is the action event
   * @param username is the username
   */
  public void openHowToDisplayRecipe(ActionEvent e, String username) {
    try {
      FXMLLoader loader = load("HowToDisplayRecipe.fxml");
      root = loader.load();
      HowToDisplayController controller = loader.getController();
      controller.setUname(username);
      showScene(e, loader);
    } catch (IOException err) {
      System.err.println("Something went wrong with trying to load the help page:\n" 
          + err.getMessage());
    }
  }

  /**
   * Opens the help create page.

   * @param username is the username
   * @param current is the current window
   */
  public void helpCreateRecipe(String username, Window current) {
    try {
      FXMLLoader loader = load("HelpCreateRecipe.fxml");
      root = loader.load();
      HelpCreateRecipe controller = loader.getController();
      controller.setUname(username);
      showSceneNoEvent(current);
    } catch (IOException err) {
      System.err.println("Something went wrong with trying to load the help page:\n" 
          + err.getMessage());
    }
  }

  /**
   * Opens the help browe page.

   * @param username is the username
   * @param current is the current window
   */
  public void helpBrowsePage(String username, Window current) {
    try {
      FXMLLoader loader = load("HelpBrowsePage.fxml");
      root = loader.load();
      HelpBrowseController controller = loader.getController();
      controller.setUname(username);
      showSceneNoEvent(current);
    } catch (IOException err) {
      System.err.println("Something went wrong with trying to load the help page:\n" 
          + err.getMessage());
    }
  }

  /**
   * Opens the helpMessage page.

   * @param username is the username
   * @param current is the current window
   */
  public void helpNewMessage(String username, Window current) {
    try {
      FXMLLoader loader = load("HelpNewMessage.fxml");
      root = loader.load();
      HelpNewMessController controller = loader.getController();
      controller.setUname(username);
      showSceneNoEvent(current);
    } catch (IOException err) {
      System.err.println("Something went wrong with trying to load the help page:\n" 
          + err.getMessage());
    }
  }

  /**
   * Opens the help weekly dinner page.

   * @param username is the username
   * @param current is the current window
   */
  public void helpWeeklyDinner(String username, Window current) {
    try {
      FXMLLoader loader = load("HelpWeeklyDinner.fxml");
      root = loader.load();
      HelpWeeklyDinnerController controller = loader.getController();
      controller.setUname(username);
      showSceneNoEvent(current);
    } catch (IOException err) {
      System.err.println("Something went wrong with trying to load the help page:\n" 
          + err.getMessage());
    }
  }

  /**
   * Opens the help welcome page.

   * @param username is the username
   * @param current is the current window.
   */
  public void helpWelcomePage(String username, Window current) {
    try {
      FXMLLoader loader = load("HelpWelcomePage.fxml");
      root = loader.load();
      HelpWelcomePageController controller = loader.getController();
      controller.setUname(username);
      showSceneNoEvent(current);
    } catch (IOException err) {
      System.err.println("Something went wrong with trying to load the help page:\n" 
          + err.getMessage());
    }
  }

  /**
   * Opens the help favourites page.

   * @param username is the username
   * @param current is the current window
   */
  public void helpFavourites(String username, Window current) {
    try {
      FXMLLoader loader = load("HelpFavourites.fxml");
      root = loader.load();
      HelpFavouritesController controller = loader.getController();
      controller.setUname(username);
      showSceneNoEvent(current);
    } catch (IOException err) {
      System.err.println("Something went wrong with trying to load the help page:\n" 
          + err.getMessage());
    }
  }
  
  /**
   * Shows no scene event.

   * @param current is the current window.
   */
  public void showSceneNoEvent(Window current) {
    stage = (Stage) current;
    scene = new Scene(root);
    stage.setScene(scene);
    stage.setResizable(false);
    stage.show();
  }

  /**
   * Shows the scene.

   * @param e is the action event
   * @param loader is the loader.
   */
  public void showScene(ActionEvent e, FXMLLoader loader) {
    stage = (Stage) ((Node) e.getSource()).getScene().getWindow();
    scene = new Scene(root);
    stage.setScene(scene);
    stage.setResizable(false);
    stage.show();
  }

  /**
   * Shows no action event.

   * @param loader is the loader
   */
  public void showSceneNoActionEvent(FXMLLoader loader) {
    scene = new Scene(root);
    stage.setScene(scene);
    stage.show();
  }

  /**
   * Creates an FXML loader for a view.

   * @param pathToFile is the path to file.
   * @return the file
   */
  public FXMLLoader load(String pathToFile) {
    return new FXMLLoader(getClass().getResource(pathToFile));
  }

}
