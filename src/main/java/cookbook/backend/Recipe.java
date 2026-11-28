package cookbook.backend;

import java.lang.IllegalArgumentException;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;


/**
 * Class responsible for fetching recipes.
 */
public class Recipe {

  DataConnection dataCon = new DataConnection();
  
  /**
   * Method returns a name and short description of all recipes, ommitting the description.
   */
  public ResultSet selectNoDetails() {
    String query = "SELECT recipe_id, name, short_desc, cook_time FROM recipe";
    return this.dataCon.executeQuery(query);
  }

  /**
   * Method returns a name and short description of all recipes, ommitting the description.
   */
  public ResultSet searchById(String id) {
    String query = "SELECT recipe_id, name, short_desc, cook_time FROM recipe WHERE recipe_id = ?";
    return this.dataCon.executeQuery(query, id);
  }

  /**
   * Search for a recipe by its ID and returns its name.
   *
   * @param id the id of the recipe
   * @return the name of the recipe
   */
  public String searchByIdString(String id) {
    String query = "SELECT recipe_id, name, short_desc, cook_time FROM recipe WHERE recipe_id = ?";
    ResultSet rs = this.dataCon.executeQuery(query, id);
    String name = "";
    try {
      while (rs.next()) {
        name = rs.getString("name");
        return name;
      }
    } catch (Exception e) {
      e.printStackTrace();
    }
    return name;
  }

  /**
   * Fetches the recipe ids that fall within a specific cook time range.
   *
   * @param range the range of the cook time
   * @return a list of recipe ids
   */
  public List<String> getRecipeIdsByCookTimeRange(int range) {
    List<String> recipeIds = new ArrayList<>();
  
    String query;
    switch (range) {
      case 1:
        query = "SELECT recipe_id FROM recipe WHERE cook_time < 10";
        break;
      case 2:
        query = "SELECT recipe_id FROM recipe WHERE cook_time >= 10 AND cook_time < 15";
        break;
      case 3:
        query = "SELECT recipe_id FROM recipe WHERE cook_time >= 15 AND cook_time < 20";
        break;
      case 4:
        query = "SELECT recipe_id FROM recipe WHERE cook_time >= 20 AND cook_time <= 25";
        break;
      default:
        query = "SELECT recipe_id FROM recipe WHERE cook_time > 25";
        break;
    }
  
    ResultSet rs = dataCon.executeQuery(query);
    try {
      while (rs.next()) {
        recipeIds.add(rs.getString("recipe_id"));
      }
    } catch (SQLException e) {
      e.printStackTrace();
    }
  
    return recipeIds;
  }

  /**
   * Fetches the recipes that fall within a specific cook time range.
   *
   * @param range the range of the cook time
   * @return a list of recipe ResultSet
   */
  public List<ResultSet> getRecipesByCookTimeRange(int range) {
    List<String> recipeIds = getRecipeIdsByCookTimeRange(range);
    List<ResultSet> recipeData = new ArrayList<>();
  
    for (String id : recipeIds) {
      ResultSet rs = searchById(id);
      recipeData.add(rs);
    }
  
    return recipeData;
  }

  /**
   * Fetches the recipes with a specific rating.
   *
   * @param rating the rating to search for
   * @return the ResultSet of the recipe data
   */
  public ResultSet getRecipesByRating(int rating) {
    String query = "SELECT a.recipe_id, a.name, a.short_desc " 
                   + "FROM recipe AS a INNER JOIN (SELECT * FROM rating WHERE rate = ?) AS b " 
                   + "ON a.recipe_id = b.recipe_id";
    return this.dataCon.executeQuery(query, rating);
  }


  /**
   * Method returns a set of all available recipes, plus their long descriptions.
   */
  public ResultSet selectAll() {
    String query = "SELECT a.name, a.short_desc, b.recipe_desc "  
                   + "FROM recipe AS a "  
                   + "INNER JOIN recipe_desc AS b "  
                   + "ON a.recipe_id = b.recipe_id;";
    return this.dataCon.executeQuery(query);
  }

  /**
   * Method works the same as selectNoDetails, but orders by cook time.
   */
  public ResultSet selectOrderTime(int viewType) {
    String query = "SELECT recipe_id, name, short_desc, cook_time FROM %s ORDER BY cook_time DESC";
    try {
      if (viewType == 0) {
        return this.dataCon.executeQuery(String.format(query, "recipe"));
      }
      if (viewType == 1) {
        return this.dataCon.executeQuery(String.format(query, "recipe_filter_name"));
      }

      if (viewType == 2) {
        return this.dataCon.executeQuery(String.format(query, "recipe_filter_tags"));
      }
      
      if (viewType == 3) {
        return this.dataCon.executeQuery(String.format(query, "recipe_filter_ingredient"));
      }
      
      throw new IllegalArgumentException("Pass in a number in the range 1-3.");

    } catch (IllegalArgumentException e) {
      System.err.println(e.getMessage());
      return null;
    }
  }
  
  /**
   * Method to select one of the user's chosen views for browsing, without a sorting type.
   *
   * @param viewType - the kind of view the user has chosen, represented as an integer from 0 to 3.
   */
  public ResultSet selectViewNoOrder(int viewType) {
    String query = "SELECT * FROM %s";
    try {
      
      if (viewType == 0) {
        return this.selectNoDetails();
      }
      if (viewType == 1) {
        return this.dataCon.executeQuery(String.format(query, "recipe_filter_name"));
      }

      if (viewType == 2) {
        return this.dataCon.executeQuery(String.format(query, "recipe_filter_tags"));
      }
      
      if (viewType == 3) {
        return this.dataCon.executeQuery(String.format(query, "recipe_filter_ingredient"));
      }
      
      throw new IllegalArgumentException("Pass in a number in the range 0-3.");

    } catch (IllegalArgumentException e) {
      System.err.println(e.getMessage());
      return null;
    }

  }

  /**
   * Method works the same as selectNoDetails, but orders by rating.
   */
  public ResultSet selectOrderRating(int sortType) {
    try {
      String query = "SELECT a.*, b.avg FROM %s AS a "
                   + "INNER JOIN (SELECT recipe_id, ROUND(AVG(rate)) as avg "
                   + "FROM rating GROUP BY recipe_id) AS b "
                   + "ON a.recipe_id = b.recipe_id "
                   + "ORDER BY b.avg DESC;";
      
      if (sortType == 0) {
        return this.dataCon.executeQuery(String.format(query, "recipe"));
      }
      
      if (sortType == 1) {
        return this.dataCon.executeQuery(String.format(query, "recipe_filter_name"));
      }
      
      if (sortType == 2) {
        return this.dataCon.executeQuery(String.format(query, "recipe_filter_tags"));
      }
      
      if (sortType == 3) {
        return this.dataCon.executeQuery(String.format(query, "recipe_filter_ingredient"));
      }
      
      throw new IllegalArgumentException("Pass in a number in the range 1-3.");

    } catch (IllegalArgumentException e) {
      System.err.println(e.getMessage());
      return null;
    }
  }
  
  /**
   * Method returns the ingredients of a recipe.

   * @param recipeId - The id of a recipe, 
   *      as a string, to look for among the recipes.
   */
  public ResultSet selectDetails(String recipeId) {
    String query = "SELECT c.amount, b.msr_name, a.ingrd_name " 
                   + "FROM recipe_ingredients AS c " 
                   + "INNER JOIN measurement as b " 
                   + "ON msr_id = c.measure_id " 
                   + "INNER JOIN ingredient as a " 
                   + "ON a.ingr_id = c.ingr_id " 
                   + "INNER JOIN recipe as d " 
                   + "ON d.recipe_id = c.recipe_id "  
                   + "WHERE d.recipe_id = ?";
    return this.dataCon.executeQuery(query, recipeId);
  }
  
  
  /**
   * Method returns a result set of zero or many recipes with names containing the provided pattern.
   */
  public ResultSet searchByName(String recipeName) {
    String query = "SELECT * FROM recipe INNER JOIN recipe_img " 
        + "WHERE recipe.recipe_id = recipe_img.recipe_id and name LIKE ?";
    return this.dataCon.executeQuery(query, "%" + recipeName + "%");
  }
  
  /**
  * Method returns a result set of zero or many recipes
  *   with ingredients matching the provided pattern.

  * @param ingredient - An ingredient, as a string, to look for among the recipe's ingredients.
  */
  public ResultSet searchByIngredient(String ingredient) {

    String query = "SELECT e.recipe_id, e.name, e.short_desc, e.recipe_desc FROM (" 
        + "SELECT a.recipe_id, b.ingrd_name, c.name, c.short_desc, d.recipe_desc "  
        + "FROM recipe_ingredients AS a " 
        + "INNER JOIN ingredient AS b " 
        + "ON b.ingr_id = a.ingr_id " 
        + "INNER JOIN recipe AS c " 
        + "ON c.recipe_id = a.recipe_id " 
        + "INNER JOIN recipe_desc AS d " 
        + "ON d.recipe_id = c.recipe_id " 
        + "INNER JOIN recipe_img as z " 
        + "ON c.recipe_id = z.recipe_id " 
        + ") AS e WHERE e.ingrd_name LIKE ?";
    return dataCon.executeQuery(query, "%" + ingredient + "%");
  }
  

  /**
   * Method returns zero to many recipes with tags matching the provided pattern.

   * @param tag - A tag, as a string, to look for among the recipe's tags. 
   */
  public ResultSet searchByTag(String tag) {

    String query = "SELECT e.recipe_id, e.name, e.short_desc, e.recipe_desc FROM (" 
        + "SELECT d.recipe_desc, a.recipe_id, a.name, a.short_desc, b.tag_name "  
        + "FROM recipe_tags AS c "  
        + "INNER JOIN recipe AS a " 
        + "ON a.recipe_id = c.recipe_id " 
        + "INNER JOIN tags as b " 
        + "ON b.tag_id = c.tag_id " 
        + "INNER JOIN recipe_desc as d " 
        + "ON d.recipe_id = a.recipe_id " 
        + "INNER JOIN recipe_img as z " 
        + "ON a.recipe_id = z.recipe_id) AS e " 
        + "WHERE e.tag_name LIKE ?";
    return dataCon.executeQuery(query, "%" + tag + "%");
  }
  
  /** Method to fetch comment contents of a recipe by id.*/
  public ResultSet getComments(String recipeid) {

    String query = "SELECT a.fname, a.lname, a.username, " 
        + "b.comment_contents FROM users AS a "  
        + "INNER JOIN comments b "  
        + "ON a.username = b.commenter_uname " 
        + "WHERE b.recipe_id = ?";
    return dataCon.executeQuery(query, recipeid);
  }

  /**
   * Adds a comment to a recipe by a user.
   *
   * @param commenterUname the username of the commenter
   * @param recipeId the id of the recipe
   * @param commentContents the content of the comment
   */
  public void addComment(String commenterUname, String recipeId, String commentContents) {
    String query = "INSERT INTO cookbook.comments"
        + "(commenter_uname, recipe_id, comment_contents) VALUES (?, ?, ?)";
    this.dataCon.executeUpdate(query, commenterUname, recipeId, commentContents);
  }
  
  
  /**
   * Method to filter a user's favourites by their names.
   *
   * @param username - username of the user whose favs to filter.
   * @param name - a pattern to find in the favs' names.
   */
  public ResultSet filterFavsName(String username, String name) {
    String query = "SELECT * FROM"
                 + "(SELECT b.username, a.* FROM recipe AS a "
                 + "INNER JOIN user_favs AS b "
                 + "ON b.recipe_id = a.recipe_id) AS c "
                 + "WHERE c.username=? "
                 + "AND c.name LIKE ?";
    
    return dataCon.executeQuery(query, username, "%" + name + "%");
  }

  /**
  * Method returns a result set of the user's favorite recipes.

  * @param username - The username of the user, as a string.
  */
  public ResultSet getFavoriteRecipes(String username) {
    String query = "SELECT e.recipe_id, e.name, e.short_desc, e.cook_time, e.recipe_desc FROM (" 
        + "SELECT a.recipe_id, c.name, c.short_desc, c.cook_time, d.recipe_desc "  
        + "FROM user_favs AS a " 
        + "INNER JOIN recipe AS c " 
        + "ON c.recipe_id = a.recipe_id " 
        + "INNER JOIN recipe_desc AS d " 
        + "ON d.recipe_id = c.recipe_id " 
        + "WHERE a.username = ?" 
        + ") AS e";
    return dataCon.executeQuery(query, username);
  }

  /**
   * Fetches specific favorite recipes of a user.
   *
   * @param username the username of the user
   * @param id the id of the recipe
   * @return the ResultSet of the favorite recipes
   */
  public ResultSet getSpecificFavoriteRecipes(String username, String id) {
    String query = "SELECT * FROM user_favs WHERE user_favs.username = ? " 
        + "AND user_favs.recipe_id = ?";
    return dataCon.executeQuery(query, username, id);
  }

  /**
   * Fetches recipes for a 'funny' page.
   *
   * @param name the name of the recipe
   * @return the ResultSet of the recipes
   */
  public ResultSet getRecipForFunnyPage(String name) {
    String query = "SELECT * FROM recipe AS a "
        + "INNER JOIN recipe_desc as b ON a.recipe_id = b.recipe_id WHERE a.name = ?";
    return dataCon.executeQuery(query, name);
  }

  /** This methode will add a recipe to the fav list of a user. */
  public void addFav(String username, String recipeId) {
    String query = "INSERT IGNORE INTO user_favs(recipe_id, username) VALUES(?, ?)";
    dataCon.executeUpdate(query, recipeId, username);
  }

  /** This methode will delete a recipe to the fav list of a user. */
  public void deletFav(String username, String recipeId) {
    String query = "DELETE FROM user_favs WHERE recipe_id = ? AND username = ?";
    dataCon.executeUpdate(query, recipeId, username);
  }

  /** 
   * Method responsible for fetching image links.

   * @param recipeId - The id of a recipe to fetch an image for.

   * @return ResultSet of recipe_img - recipe_id, path as string.
   */
  public ResultSet getImg(int recipeId) {
    String query = "SELECT * FROM recipe_img WHERE recipe_id = ?";
    return dataCon.executeQuery(query, recipeId);
  }

  /**
   * Fetches the tags of a recipe.
   *
   * @param recipeId the id of the recipe
   * @return the ResultSet of the tags
   */
  public ResultSet getTags(String recipeId) {
    String query = "SELECT * FROM recipe_tags "  
                   + "INNER join tags " 
                   + "WHERE tags.tag_id = recipe_tags.tag_id " 
                   + "AND recipe_tags.recipe_id = ?";
    return dataCon.executeQuery(query, recipeId);
  }

  /**
   * Fetches all tags that contain the given option in their name.
   *
   * @param option a string that may be contained in the names of the desired tags
   * @return a ResultSet containing the results of the executed query
   */
  public ResultSet getAllTags(String option) {
    String query = "SELECT * FROM tags WHERE tag_name like ?";
    return dataCon.executeQuery(query, "%" + option + "%");
  }

  /**
   * Creates a new tag for a recipe, if there are less than 5 existing tags.
   *
   * @param tag the name of the new tag
   * @param idrecipe the id of the recipe
   */
  public void createTag(String tag, String idrecipe) {
    ResultSet existingTags = getTags(idrecipe);

    int counter = 0;
    
    try {
      while (existingTags.next()) {
        counter = counter + 1;
      }
      
      if (counter < 5) {
        String query1 = "INSERT INTO tags (tag_name) VALUES (?)";
        dataCon.executeUpdate(query1, tag);
        String query2 = "SELECT tag_id from tags WHERE tag_name = ?";
        ResultSet tagid = dataCon.executeQuery(query2, tag);
        tagid.next();
        String query3 = "INSERT INTO recipe_tags (recipe_id, tag_id) VALUES (?, ?)";
        dataCon.executeUpdate(query3, idrecipe, tagid.getString("tag_id"));
      }
    } catch (SQLException e) {
      e.printStackTrace();
    }
  }

  /**
   * Adds a tag to a recipe, if there are less than 5 existing tags.
   *
   * @param tag the name of the tag
   * @param id the id of the recipe
   */
  public boolean addTag(String tag, String id) {
    
    ResultSet existingTags = getTags(id);

    int counter = 0;
    
    try {
      while (existingTags.next()) {
        counter = counter + 1;
      }

      if (counter < 5) {
        String query = "SELECT tag_id from tags WHERE tag_name = ?";
        ResultSet tagid = dataCon.executeQuery(query, tag);
        if (tagid.next()) {
          String query3 = "INSERT INTO recipe_tags (recipe_id, tag_id) VALUES (?, ?)";
          boolean rowsInserted = dataCon.updateRes(query3, id, tagid.getString("tag_id"));
          return rowsInserted;
        }
        return false;
      }
      return false; 
    } catch (SQLException e) {
      e.printStackTrace();
      return false;
    }
  }

  /**
   * Deletes a tag from a recipe.
   *
   * @param tag the name of the tag
   * @param id the id of the recipe
   */
  public void deleteTag(String tag, String id) {
    String query2 = "SELECT tag_id from tags WHERE tag_name = ?";
    ResultSet tagid = dataCon.executeQuery(query2, tag);
    try {
      if (tagid.next()) {
        String query3 = "DELETE FROM recipe_tags WHERE recipe_id = ? and tag_id = ?";
        dataCon.executeUpdate(query3, id, tagid.getString("tag_id"));
      }
    } catch (SQLException e) {
      e.printStackTrace();
    }
  }
  

  /** 
   * Method produces an SQL view to simplify further selection. 
   * Filters results by ingredients.
   *
   * @param ingredientName - the name of the ingredient to filter by.
   */
  public void filterByIngredient(String ingredientName) {
    String query = "CREATE OR REPLACE VIEW recipe_filter_ingredient AS "
                 + "SELECT a.* FROM recipe AS a "
                 + "INNER JOIN ("
                 + "SELECT b.* FROM recipe_ingredients AS b "
                 + "INNER JOIN "
                 + "(SELECT ingrd_name, ingr_id FROM ingredient WHERE ingrd_name LIKE ?) "
                 + "AS c "
                 + "ON b.ingr_id = c.ingr_id"
                 + ") AS d "
                 + "ON a.recipe_id = d.recipe_id "
                 + "GROUP BY recipe_id;";
    this.dataCon.executeUpdate(query,  "%" + ingredientName + "%");
  }

  /** 
   * Method produces an SQL view to simplify further selection. 
   * Filters results by tags.
   *
   * @param tagName - the name of the tag to filter by.
   */
  public void filterByTag(String tagName) {
    String query = "CREATE OR REPLACE VIEW recipe_filter_tags AS "
                   + "SELECT a.* FROM recipe AS a "
                   + "INNER JOIN ("
                   + "SELECT b.* FROM recipe_tags AS b "
                   + "INNER JOIN "
                   + "(SELECT tag_id, tag_name FROM tags WHERE tag_name LIKE ?) " 
                   + "AS c "
                   + "ON b.tag_id = c.tag_id"
                   + ") AS d "
                   + "ON a.recipe_id = d.recipe_id "
                   + "GROUP BY recipe_id";
    this.dataCon.executeUpdate(query, "%" + tagName + "%");
  }

  /** 
   * Method produces an SQL view to simplify further selection. 
   * Filters results by name.
   *
   * @param recipeName - a piece of the recipe name to filter by.
   */

  public void filterByName(String recipeName) {
    String query = "CREATE OR REPLACE VIEW recipe_filter_name AS  "
                 + "SELECT * FROM recipe WHERE name LIKE ?;";          
    this.dataCon.executeUpdate(query, "%" + recipeName + "%");
  }
}
