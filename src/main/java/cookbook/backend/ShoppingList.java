package cookbook.backend;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * The ShoppingList class provides functionality to manage a shopping list, including
 * adding and deleting ingredients and retrieving the shopping list.
 */
public class ShoppingList {

  DataConnection dataCon = new DataConnection();


  /**
   * Adds an ingredient to the shopping list of a user for a specific dinner if it does not exist.
   *
   * @param username the user's username
   * @param ingredientId the id of the ingredient
   * @param amount the quantity of the ingredient
   * @param measurementId the id of the measurement
   * @param dinnerId the id of the dinner
   */
  public void addIngredient(String username, int ingredientId, float amount,
      int measurementId, int dinnerId) {
    String checkQuery = "SELECT COUNT(*) FROM shopping_list "
        + "WHERE username = ? AND dinner_id = ? AND ingr_id = ?";
    ResultSet result = dataCon.executeQuery(checkQuery, username, dinnerId, ingredientId);
    
    try {
      if (result.next() && result.getInt(1) == 0) {
        // No existing ingredient found, so insert the new ingredient
        String addIngredientQuery = "INSERT INTO shopping_list "
            + "(username, ingr_id, amount, measure_id, dinner_id) "
            + "VALUES (?, ?, ?, ?, ?)";
        dataCon.executeUpdate(addIngredientQuery, username, ingredientId,
            amount, measurementId, dinnerId);
      }
    } catch (SQLException e) {
      e.printStackTrace();
    }
  }

  /**
   * Deletes an ingredient from the shopping list by shopping_id.
   *
   * @param shoppingId the id of the shopping item
   */
  public void deleteIngredient(String shoppingId) {

    String deleteIngredientQuery = "DELETE FROM shopping_list WHERE shopping_id = ?";
    dataCon.executeUpdate(deleteIngredientQuery, shoppingId);
  }

  /**
   * Adds all the ingredients for a specific week to the user's shopping list.
   *
   * @param username the user's username
   * @param week the week number
   */
  public void addIngredientsToShoppingList(String username, String week) {
    WeeklyDinnerList wdList = new WeeklyDinnerList(username);
    List<Map<String, Object>> ingredientsForWeek = wdList.getIngredientsForWeek(week);
  
    for (Map<String, Object> ingredientData : ingredientsForWeek) {
      int ingredientId = (int) ingredientData.get("ingredient_id");
      float amount = (float) ingredientData.get("amount");
      int measurementId = (int) ingredientData.get("measurement_id");
      int dinnerId = (int) ingredientData.get("dinner_id");
  
      addIngredient(username, ingredientId, amount, measurementId, dinnerId);
    }
  }

  /**
   * Retrieves a list of shopping items for a user for a selected week.
   *
   * @param username the user's username
   * @param selectedWeek the selected week
   * @return a list of maps where each map represents a shopping item
   */
  public List<Map<String, Object>> getShoppingList(String username, String selectedWeek) {
    List<Map<String, Object>> shoppingList = new ArrayList<>();
    String query = 
        "SELECT shopping_list.shopping_id, ingredient.ingrd_name, "
        + "shopping_list.amount, measurement.msr_name " 
        + "FROM shopping_list " 
        + "JOIN ingredient ON shopping_list.ingr_id = ingredient.ingr_id " 
        + "JOIN measurement ON shopping_list.measure_id = measurement.msr_id " 
        + "JOIN weekly_dinner ON shopping_list.dinner_id = weekly_dinner.dinner_id " 
        + "WHERE shopping_list.username = ? AND weekly_dinner.week_num = ?";
  
    try {
      ResultSet resultSet = dataCon.executeQuery(query, username, selectedWeek);
      while (resultSet.next()) {
        Map<String, Object> itemData = new HashMap<>();
        itemData.put("shopping_id", resultSet.getInt("shopping_id"));
        itemData.put("ingredient_name", resultSet.getString("ingrd_name"));
        itemData.put("amount", resultSet.getFloat("amount"));
        itemData.put("measurement_name", resultSet.getString("msr_name"));
        shoppingList.add(itemData);
      }
    } catch (SQLException e) {
      System.err.println("Error fetching shopping list: " + e.getMessage());
    }
  
    return shoppingList;
  }
  
}
