package cookbook.backend;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * The Sending class provides functionality to manage sending messages between users.
 */
public class Sending {

  DataConnection dataCon = new DataConnection();

  /**
   * Adds a message to the database to be sent from a sender to a recipient. 
   * Only sends the message if the recipient exists and is not the sender.
   *
   * @param sender the username of the sender
   * @param recipient the username of the recipient
   * @param message the message to be sent
   * @param recipeId the id of the related recipe
   * @return 1 if the message was successfully added, 0 otherwise
   * @throws SQLException if there is a problem with the database access
   */
  public int addMessage(String sender, String recipient, String message,
      String recipeId) throws SQLException {
    String myQuery = "INSERT INTO recipes_sent"
        + "(sender, recipient, message, recipe_id, seen, datetime_sent) "
        + "VALUES (?, ?, ?, ?, 0, ?)";
    LocalDateTime currentDateTime = LocalDateTime.now();
    int checker = checkRecipients(sender, recipient);
    if (checker == 1) {
      dataCon.executeUpdate(myQuery, sender, recipient, message, recipeId, currentDateTime);
      return 1;
    }
    return 0;
  }

  /**
   * Checks whether a recipient is valid (exists and is not the sender).
   *
   * @param username the username of the sender
   * @param recipient the username of the recipient
   * @return 1 if the recipient is valid, 0 otherwise
   * @throws SQLException if there is a problem with the database access
   */
  private int checkRecipients(String username, String recipient) throws SQLException {
    String myQuery = "SELECT username FROM users WHERE username != ?";
    ResultSet result = dataCon.executeQuery(myQuery, username);
    if (result != null) {
      List<String> recipients = new ArrayList<>();
      while (result.next()) {
        recipients.add(result.getString("username"));
      }
      for (String member : recipients) {
        if (Objects.equals(member, recipient)) {
          return 1;
        }
      }
    } else if (result == null) {
      System.err.println("Error in the query");
    }
    return 0;
  }

  /**
   * Retrieves all users from the database except the given username.
   *
   * @param username the username to exclude from the returned list
   * @return an array of usernames, or null if an error occurs
   * @throws SQLException if there is a problem with the database access
   */
  public String[] retrieveUsers(String username) throws SQLException {
    String myQuery = "SELECT username FROM users WHERE username != ?";
    ResultSet result = dataCon.executeQuery(myQuery, username);
    if (result != null) {
      List<String> recipients = new ArrayList<>();
      while (result.next()) {
        recipients.add(result.getString("username"));
      }
      String[] users = recipients.toArray(new String[0]);
      return users;
    } else if (result == null) {
      System.err.println("Error in the query");
    }
    return null;
  }

}
