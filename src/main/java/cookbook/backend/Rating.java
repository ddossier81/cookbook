package cookbook.backend;

import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Class responsible for fetching recipes.
 */
public class Rating {

  DataConnection dataCon = new DataConnection();
  
  /**
   * Selects ratings by the given recipe ID.
   *
   * @param recipeId the ID of the recipe
   * @return a `ResultSet` containing the selected ratings
   */
  public ResultSet selectByRecipe(int recipeId) {
    String query = "SELECT * FROM rating WHERE recipe_id = ?";
    return this.dataCon.executeQuery(query, recipeId);
  }

  /**
   * Calculates the average rating of a given recipe.
   *
   * @param recipeId the ID of the recipe
   * @return the average rating of the recipe, 
   *      rounded to the nearest integer; 
   *      null if a database access error occurs
   */
  public Integer selectAvg(int recipeId) {
    try {
      ResultSet rating = this.selectByRecipe(recipeId);
      double total = 0;
      int ratingCount = 0;

      while (rating.next()) {
        ratingCount++;
        total += rating.getInt("rate");
      }
        
      total /= ratingCount;
      int avg = ((int) Math.round(total));
      
      return avg;
    } catch (SQLException e) {
      System.err.println("Something went wrong when fetching"
          + "recipe ratings by id:\n" + e.getMessage());
      return null;
    }
  }

  /**
   * Selects ratings made by a specific user.
   *
   * @param username the username of the user
   * @return a `ResultSet` containing the selected ratings
   */
  public ResultSet selectByUser(String username) {
    String query = "SELECT * FROM rating WHERE username = ?";
    return this.dataCon.executeQuery(query, username);
  }

  /**
   * Selects ratings made by a specific user for a specific recipe.
   *
   * @param username the username of the user
   * @param recipeId the ID of the recipe
   * @return a `ResultSet` containing the selected ratings
   */
  public ResultSet selectByUserRecipe(String username, int recipeId) {
    String query = "SELECT * FROM rating WHERE username = ? AND recipe_id = ?";
    return this.dataCon.executeQuery(query, username, recipeId);
  }

  /**
   * Inserts a rating made by a user for a recipe.
   *  If a rating by the same user for the same recipe already exists,
   * the existing rating is updated with the new rating.
   *
   * @param username the username of the user
   * @param recipeId the ID of the recipe
   * @param rating the rating to insert
   * @return `true` if the insert or update was successful; `false` otherwise
   */
  public boolean insertRating(String username, int recipeId, int rating) {
    String query = "INSERT INTO rating(" 
                   + "rate, username, recipe_id) " 
                   + "VALUES(?, ?, ?) "
                   + "ON DUPLICATE KEY UPDATE rate = ?";
    return this.dataCon.updateRes(query, rating, username, recipeId, rating);
  }
}
