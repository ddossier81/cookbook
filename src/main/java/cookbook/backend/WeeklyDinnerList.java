package cookbook.backend;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Controller method responsible for the weekly dinner list page's functionality.
 */
public class WeeklyDinnerList {
  private String username;
  private Connection con = new Connect().connect();
  DataConnection dataCon = new DataConnection();
  
  public WeeklyDinnerList(String username) {
    this.username = username;
  }

    
  /**
   * Method for easy access to the passed in username.
   *
   * @return The username passed in to the constructor earlier.
   */
  public String getUname() {
    return this.username;
  }

  /**
   * Method returns a resultset of all weekly dinners grouped by week.
   *
   * @return A ResultSet of all weekly dinners.
   */
  public ResultSet getAllWeeklyDinnersByWeek() {
    String query = "SELECT dinner_id, week_num FROM weekly_dinner WHERE username = ?";
    return this.dataCon.executeQuery(query, this.username);
  }

  /**
   * Method to select a weekly dinner by week & day.
   *
   * @return A weekly dinner list of a specific week and day.
   */
  public ResultSet getWeeklyDinnerByWeekDay(String week, String day) {
    String querySelect = "SELECT dinner_id, week_num, day_num " 
                        + "FROM weekly_dinner WHERE week_num = ? AND day_num = ? "
                        + "AND username = ?";
    return this.dataCon.executeQuery(querySelect, week, day, this.username);
  }

  /**
   * Method to select a weekly dinner by week.
   *
   * @return All weekly dinners from a specific week.
   */

  public ResultSet getWeeklyDinnerByWeek(String week) {
    String querySelect = "SELECT dinner_id FROM weekly_dinner WHERE week_num = ? AND username = ?";
    return this.dataCon.executeQuery(querySelect, week, this.username);
  }

  /**
   * Method responsible for adding a new dinner to a dinner list.
   * Method generates a new weekly_dinner instance if none exist for this date.
   */
  public void addDinner(String week, String day, String starter, 
      String main, String dessert, String name) {
    int id = 0;
    try {
      this.con.setCatalog("cookbook");
      ResultSet weeklyDinner = this.getWeeklyDinnerByWeekDay(week, day);
      
      if (weeklyDinner.next()) {
        id = weeklyDinner.getInt("dinner_id");
      } else {
        this.addWeeklyDinner(week, day);
        ResultSet generated = this.getLatestWeeklyDinnerByUname();
        while (generated.next()) {
          id = generated.getInt("dinner_id");
        }
      }

      String query = "INSERT INTO dinner"
                   + "(dinner_id, dessert_id, main_id, name, starter_id) "
                   + "VALUES(?, ?, ?, ?, ?)";
      
      PreparedStatement pstmt = this.con.prepareStatement(query);
      pstmt.setInt(1, id);
      pstmt.setString(2, dessert);
      pstmt.setString(3, main);
      pstmt.setString(4, name);
      pstmt.setString(5, starter);

      pstmt.executeUpdate();
      
    } catch (SQLException e) {
      e.printStackTrace();
    }
  }


  public void addWeeklyDinner(String week, String day) {
    String query = "INSERT INTO weekly_dinner(week_num, day_num, username) VALUES(?, ?, ?)";
    dataCon.executeUpdate(query, week, day, this.username);
  }

  private ResultSet getLatestWeeklyDinnerByUname() {
    String query = "SELECT * FROM weekly_dinner WHERE username = ? ORDER BY dinner_id DESC LIMIT 1";
    return dataCon.executeQuery(query, this.username);
  }
  
  public ResultSet getDinnersById(String id) {
    String query = "SELECT * FROM dinner WHERE dinner_id = ?";
    return dataCon.executeQuery(query, id);
  }


  /**
   * Method for fetching the information needed for a shopping list.
   *
   * @return  a Map of ingredients, their amount and measurements for the week.
   */
  public List<Map<String, Object>> getIngredientsForWeek(String week) {
    List<Map<String, Object>> ingredientsForWeek = new ArrayList<>();
    try {
      ResultSet weeklyDinners = getWeeklyDinnerByWeek(week);

      while (weeklyDinners.next()) {
        int dinnerId = weeklyDinners.getInt("dinner_id");
        ResultSet dinnerData = getDinnersById(String.valueOf(dinnerId));

        if (dinnerData.next()) {
          int[] courseIds = {
              dinnerData.getInt("starter_id"),
              dinnerData.getInt("main_id"),
              dinnerData.getInt("dessert_id")
            };

          for (int courseId : courseIds) {
            String query = "SELECT ingredient.ingr_id, " 
                  + "recipe_ingredients.amount, measurement.msr_id "
                  + "FROM recipe_ingredients "
                  + "JOIN ingredient ON recipe_ingredients.ingr_id = ingredient.ingr_id "
                  + "JOIN measurement ON recipe_ingredients.measure_id = measurement.msr_id "
                  + "WHERE recipe_id = ?";

            ResultSet ingredientsData = dataCon.executeQuery(query, courseId);

            while (ingredientsData.next()) {
              Map<String, Object> ingredientData = new HashMap<>();
              ingredientData.put("ingredient_id", ingredientsData.getInt("ingr_id"));
              ingredientData.put("amount", ingredientsData.getFloat("amount"));
              ingredientData.put("measurement_id", ingredientsData.getInt("msr_id"));
              ingredientData.put("dinner_id", dinnerId); // Add the dinner_id
              ingredientsForWeek.add(ingredientData);
            }
          }
        }
      }
    } catch (SQLException e) {
      e.printStackTrace();
    }
    return ingredientsForWeek;
  }

}
