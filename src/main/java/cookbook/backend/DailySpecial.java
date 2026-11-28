package cookbook.backend;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

/**
 * This class handles operations related to daily specials.
 */
public class DailySpecial {
  
  /** Object to handle database connections. */
  DataConnection dataCon = new DataConnection();
  
  /**
   * This method selects a random recipe ID from the recipes in the database.

   * @return The randomly selected recipe ID
   */
  public Integer selectRecipeRandom() {
    try {
      Recipe tools = new Recipe();
      ResultSet recipes = tools.selectNoDetails();
      ArrayList<Integer> recipeId = new ArrayList<Integer>();

      while (recipes.next()) {
        recipeId.add(recipes.getInt("recipe_id"));
      }

      if (recipeId.size() > 0) {
        int index = ((Long) Math.round(Math.floor(Math.random()
             * (recipeId.size() - 1)))).intValue();
        return recipeId.get(index);
      }

      throw new SQLException("Fetching recipe id's returned zero rows.");

    } catch (SQLException e) {
      System.err.println("Something went wrong when selecting all recipe id's:\n" + e.getMessage());
      return null;
    }
  }

  /**
   * This method inserts a new daily special into the database.
   */
  public void insertNewDaily() {
    String query = "INSERT INTO daily_special(day, recipe_id) VALUES(CURDATE(), ?)";
    int id = this.selectRecipeRandom();
    this.dataCon.executeUpdate(query, id);
  }

  /**
   * This method selects the daily special for the current day.
   * If there is no daily special for the current day, it inserts a new daily special and selects it

   * @return The recipe ID of the daily special
   */
  public Integer selectDailySpecial() {
    try {
      String query = "SELECT * FROM daily_special WHERE day = CURDATE()";
      ResultSet daily = dataCon.executeQuery(query);

      if (daily.next()) {
        return daily.getInt("recipe_id");
      } else {
        this.insertNewDaily();
        return this.selectDailySpecial();
      }
    } catch (SQLException e) {
      System.err.println("Something went wrong when selecting a daily recipe:\n" + e.getMessage());
      return null;
    }
  }
}

