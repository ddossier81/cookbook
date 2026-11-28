package cookbook;

import cookbook.backend.Database;
import javafx.application.Application;
import javafx.stage.Stage;

/**
 * Application entry point.
 */
public class Cookbook extends Application {

  @Override
  public void start(Stage primaryStage) {
    new SplashScreen(primaryStage).show();
  }

  /**
   * Creates the database schema and sample data if they are missing, then starts the UI.
   */
  public static void main(String[] args) {
    new Database().populateTables();
    launch(args);
  }
}
