package cookbook.backend;


import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;



/**
 * Class for allowing a user to create a new recipe.
 */
public class CreateRecipe {

  /** Object to handle database connections. */
  DataConnection dataCon = new DataConnection();

  /**
   * Create a recipe from scratch.
   *
   * @param name              The name of the recipe.
   * @param shortDescription  A short description of the recipe.
   * @param recipeDescription A longer, more detailed description of the recipe.
   * @param tags              A list of tags associated with the recipe.
   * @param ingredients       A list of ingredient names to be added to the recipe.
   * @param amounts           A list of amounts corresponding to the ingredients.
   * @param measurements A list of measurement units corresponding to the amounts and ingredients.
   */
  public void createNewRecipe(String name, String shortDescription,
      String recipeDescription, int cookTime,
      List<String> tags, List<String> ingredients,
      List<Float> amounts, List<String> measurements, String imgLink) {
    
    int recipeId = addRecipeAndDescription(name, shortDescription, recipeDescription, cookTime);
    addTags(recipeId, tags);
    addIngredientsAndMsr(recipeId, ingredients, amounts, measurements);
    setImg(recipeId, imgLink);
  }

  /**
   * Add recipe name, short and long description, and return the recipe ID.
   *
   * @param name              The name of the recipe.
   * @param shortDescription  A short description of the recipe.
   * @param recipeDescription A longer, more detailed description of the recipe.
   * @return                  The recipe ID of the newly created recipe.
   */   
  private int addRecipeAndDescription(String name, String shortDescription,
      String recipeDescription, int cookTime) {

    String addRecipeQuery = "INSERT INTO recipe (name, short_desc, cook_time) VALUES (?, ?, ?)";
    dataCon.executeUpdate(addRecipeQuery, name, shortDescription, cookTime);

    String getRecipeIdQuery = "SELECT recipe_id FROM recipe WHERE name = ? AND short_desc = ?";
    ResultSet recipeIdResult = dataCon.executeQuery(getRecipeIdQuery, name, shortDescription);
    int recipeId = -1;
    try {
      if (recipeIdResult.next()) {
        recipeId = recipeIdResult.getInt("recipe_id");
      }
    } catch (SQLException e) {
      e.printStackTrace();
    }

    String addRecipeDescQuery = "INSERT INTO recipe_desc (recipe_id, recipe_desc) VALUES (?, ?)";
    dataCon.executeUpdate(addRecipeDescQuery, recipeId, recipeDescription);

    return recipeId;
  }

  /**
   * Add recipe tags and associate them with the given recipe.
   *
   * @param recipeId The ID of the recipe to associate the tags with.
   * @param tags     A list of tag names to add and associate with the recipe.
   */ 
  private void addTags(int recipeId, List<String> tags) {
    for (String tag : tags) {

      String addTagQuery = "INSERT IGNORE INTO tags (tag_name) VALUES (?)";
      dataCon.executeUpdate(addTagQuery, tag);

      String getTagIdQuery = "SELECT tag_id FROM tags WHERE tag_name = ?";
      ResultSet tagIdResult = dataCon.executeQuery(getTagIdQuery, tag);
      int tagId = -1;
      try {
        if (tagIdResult.next()) {
          tagId = tagIdResult.getInt("tag_id");
        }
      } catch (SQLException e) {
        e.printStackTrace();
      }

      String addRecipeTagQuery = "INSERT INTO recipe_tags (recipe_id, tag_id) VALUES (?, ?)";
      dataCon.executeUpdate(addRecipeTagQuery, recipeId, tagId);
    }
  }

  /**
   * This method selects all tags from the 'tags' table in the database.

   * @return A ResultSet containing all tag names from the 'tags' table
   */
  public ResultSet selectAllTags() {
    String query = "SELECT tag_name FROM tags";
    return this.dataCon.executeQuery(query);
  }

  /**
   * Add ingredients, amounts,
   *  and measurements to the recipe and associate them with the given recipe.
   *
   * @param recipeId     The ID of the recipe to associate the ingredients with.
   * @param ingredients  A list of ingredient names to add and associate with the recipe.
   * @param amounts      A list of ingredient amounts corresponding to the ingredients list.
   * @param measurements A list of measurement units corresponding to the ingredients list.
   */ 
  private void addIngredientsAndMsr(int recipeId, List<String> ingredients,
      List<Float> amounts, List<String> measurements) {

    for (int i = 0; i < ingredients.size(); i++) {
      String ingredient = ingredients.get(i);
      
      String measurement = measurements.get(i);
      
      String addIngredientQuery = "INSERT IGNORE INTO ingredient (ingrd_name) VALUES (?)";
      dataCon.executeUpdate(addIngredientQuery, ingredient);

      String getIngredientIdQuery = "SELECT ingr_id FROM ingredient WHERE ingrd_name = ?";
      ResultSet ingredientIdResult = dataCon.executeQuery(getIngredientIdQuery, ingredient);
      int ingredientId = -1;
      try {
        if (ingredientIdResult.next()) {
          ingredientId = ingredientIdResult.getInt("ingr_id");
        }
      } catch (SQLException e) {
        e.printStackTrace();
      }
      
      String getMeasurementIdQuery = "SELECT msr_id FROM measurement WHERE msr_name = ?";
      ResultSet measurementIdResult = dataCon.executeQuery(getMeasurementIdQuery, measurement);
      int measurementId = -1;
      try {
        if (measurementIdResult.next()) {
          measurementId = measurementIdResult.getInt("msr_id");
        }
      } catch (SQLException e) {
        e.printStackTrace();
      }
      float amount = amounts.get(i);
      String addRecipeIngredientQuery = "INSERT INTO recipe_ingredients " 
          + "(ingr_id, amount, measure_id, recipe_id) VALUES (?, ?, ?, ?)";
      dataCon.executeUpdate(addRecipeIngredientQuery, ingredientId,
          amount, measurementId, recipeId);
    }
  }


  /** 
   * Method responsible for setting an image to a recipe.

   * @param recipeId - The id of a recipe to set an image to.
   * @param path - Path to the image.
   * @important Path to image should be relative to the classpath.
   *      Example: /adminImg/admin.png will look for the adminImg folder in 
   *      app/src/main/java (as specified in the build.gradle file) 
   */
  public void setImg(int recipeId, String path) {
    String query = "INSERT INTO recipe_img (path, recipe_id) VALUES (?, ?)";
    dataCon.executeUpdate(query, path, recipeId);
  }

  /**
   * Retrieves all measurement names from the 'measurement'
   *  table in the cookbook database and returns them in a String array.

   * @return a String array containing all measurement names in the 'measurement' table
   * @throws SQLException if a database access error occurs
   */
  public String[] returnArray() throws SQLException {
    String query = "SELECT msr_name FROM cookbook.measurement;";
    ResultSet msrNames = dataCon.executeQuery(query);
    ArrayList<String> msr = new ArrayList<String>();
    while (msrNames.next()) {
      msr.add(msrNames.getString("msr_name"));
    }
    String[] arrayMsr = new String[msr.size()];
    for (int i = 0; i < msr.size(); i++) {
      arrayMsr[i] = msr.get(i);
    }
    return arrayMsr;
  }


  /**
   * This method fetches all tag names from the 'tags' table in the 'cookbook' database
   * and returns them as an array.

   * @return An array of strings, where each string is a tag name
   * @throws SQLException If a database access error occurs
   */
  public String[] returnTags() throws SQLException {
    String query = "SELECT tag_name FROM cookbook.tags";
    ResultSet tagNames = dataCon.executeQuery(query);
    ArrayList<String> tag = new ArrayList<>();
    while (tagNames.next()) {
      tag.add(tagNames.getString("tag_name"));
    }
    String[] arrayTag = new String[tag.size()];
    for (int i = 0; i < tag.size(); i++) {
      arrayTag[i] = tag.get(i);
    }
    return arrayTag;
  }

  /**
   * This method creates a new tag in the 'tags' table in the 'cookbook' database.
   * If the tag already exists, it ignores the insert operation.

   * @param name The name of the tag to be created
   * @return 1 indicating that the execution was successful
   * @throws SQLException If a database access error occurs
   */
  public int createNewTag(String name) throws SQLException {
    String query = "INSERT IGNORE INTO cookbook.tags(tag_name) VALUES (?);";
    dataCon.executeUpdate(query, name);
    return 1;
  }
}
