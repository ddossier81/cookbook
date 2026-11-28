package cookbook.backend;

import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * This class handles operations related to users such as retrieving all users,
 * deleting a user, registering a user, logging in a user, and checking user credentials.
 */
public class User {

  DataConnection dataCon = new DataConnection();
  
  public ResultSet getAll() {
    String query = "SELECT username, fname, lname FROM users WHERE isadmin = ?";
    return dataCon.executeQuery(query, 0);
  }

  public Boolean deleteUser(String username) {
    String query = "DELETE FROM users WHERE username = ?";
    return dataCon.updateRes(query, username);
  }

  /**
   * Registers a new user.
   *
   * @param uname Username of the new user.
   * @param fname First name of the new user.
   * @param lname Last name of the new user.
   * @param password Password for the new user.
   * @return A Boolean indicating if the registration was successful.
   */
  public boolean register(String uname, String fname, String lname, String password) {
    String query = "INSERT IGNORE INTO users("
                   + "username, fname, lname, password, isadmin)  VALUES ("
                   + "?, ?, ?, ?, ?)";
    return dataCon.updateRes(query, uname, fname, lname, PasswordHasher.hash(password), 0);
  }

  /**
   * Checks a username and password.
   *
   * @param username the username
   * @param password the plain-text password
   * @return username, first name, last name, password hash and admin flag if the
   *         credentials are correct; an array holding a single {@code null} if they
   *         are not; {@code null} if the database could not be queried
   */
  public String[] login(String username, String password) {
    try {
      String query = "SELECT username, password, fname, lname, isadmin "
          + "FROM users WHERE username = ?";
      ResultSet rs = dataCon.executeQuery(query, username);

      if (rs == null) {
        return null;
      }
      if (rs.next() && PasswordHasher.verify(password, rs.getString("password"))) {
        return new String[] {
            rs.getString("username"),
            rs.getString("fname"),
            rs.getString("lname"),
            rs.getString("password"),
            rs.getString("isadmin")
        };
      }
      return new String[1];
    } catch (SQLException e) {
      System.err.println("Something went wrong when running the query: " + e.getMessage());
      return null;
    }
  }

  /**
   * Checks whether a username is still free.
   *
   * @param username the username to check
   * @return {@code true} if no user has this username
   */
  public boolean checkUsername(String username) {
    try {
      ResultSet rs = dataCon.executeQuery("SELECT 1 FROM users WHERE username = ?", username);
      return rs != null && !rs.next();
    } catch (SQLException e) {
      System.err.println("Something went wrong when checking a username:\n" + e.getMessage());
      return false;
    }
  }

  /**
   * This method gets new messages for a specific user.
   *
   * @param username The username of the user.
   * @return A ResultSet containing the new messages.
   */
  public ResultSet getNewMessages(String username) {
    try {
      String query = "SELECT * FROM recipes_sent WHERE recipient = ? ORDER BY seen ASC;";
      ResultSet rs = dataCon.executeQuery(query, username);
      return rs;
    } catch (Exception e) {
      System.err.println("Something went wrong in getNewMessages");
    }
    return null;
  }

  /**
   * Gets messages exchanged between a user and another user related to a specific recipe.
   *
   * @param username The username of the current user.
   * @param sender The username of the other user.
   * @param recipeId The ID of the related recipe.
   * @return A ResultSet containing the messages.
   */
  public ResultSet getMessagesFrom(String username, String sender, Integer recipeId) {
    try {
      String query = "SELECT * FROM recipes_sent "
          + "WHERE recipient = ? AND sender = ? AND recipe_id = ? OR sender = ? "
          + "AND recipient = ? AND recipe_id = ? ORDER BY datetime_sent ASC;";
      ResultSet rs = dataCon.executeQuery(query, username, sender,
          recipeId, username, sender, recipeId);
      return rs;
    } catch (Exception e) {
      System.err.println("Something went wrong in getMessagesFrom");
    }
    return null;
  }

  public ResultSet checkIfAdmin(String username) {
    String query = "SELECT isadmin FROM users WHERE username = ?";
    return dataCon.executeQuery(query, username);
  }

  /**
   * This method gets the first name of a specific user.
   *
   * @param username The username of the user.
   * @return A String representing the user's first name.
   */
  public String getFirstName(String username) {
    String query = "SELECT fname FROM users WHERE username = ?";
    
    try {
      ResultSet rs = dataCon.executeQuery(query, username);
      if (rs.next()) {
        return rs.getString("fname");
      }
    } catch (Exception e) {
      System.err.println("Database is empty");
    }
    return null;
  }


  /**
   * Method that makes the 'seen' column for a recipe sent within the database 1, 
   * first arg is the sernder, second is the recipient,
   * third is the recipe name and the last is the message. 
   */
  public void readMessage(Integer messageId) {
    try {
      String query = "UPDATE recipes_sent SET seen = '1' WHERE messageID = ?";
      dataCon.executeUpdate(query, messageId);
    } catch (Exception e) {
      System.err.println("Database is empty");
    }
  }

  /**
   * This method deletes a specific message from the database.
   *
   * @param messageId The ID of the message to be deleted.
   */
  public void deleteMessage(int messageId) {
    try {
      String query = "DELETE FROM recipes_sent WHERE messageID = ?;";
      dataCon.executeUpdate(query, messageId);
    } catch (Exception e) {
      System.err.println("No such message to delete");
    }
  }

  /**
   * This method updates the password of a specific user in the database.
   *
   * @param username The username of the user.
   * @param password The new password to update.
   * @return A boolean value representing the success or failure of the operation.
   */
  public boolean updatePassword(String username, String password) {
    String query = "UPDATE users SET password = ? WHERE username = ?";
    return dataCon.updateRes(query, PasswordHasher.hash(password), username);
  }

  public boolean updateFname(String username, String fname) {
    String query = "UPDATE users SET fname = ? WHERE username = ?";
    return dataCon.updateRes(query, fname, username);
  }

  public boolean updateLname(String username, String lname) {
    String query = "UPDATE users SET lname = ? WHERE username = ?";
    return dataCon.updateRes(query, lname, username);
  }

}
