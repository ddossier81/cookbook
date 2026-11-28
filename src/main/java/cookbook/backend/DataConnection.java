package cookbook.backend;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * This class is responsible for executing queries and updates on the 'cookbook' database.
 * It uses a `PreparedStatement` to perform the operations,
 *          which protects against SQL Injection attacks.
 */
public class DataConnection {
  
  private Connection con = new Connect().connect();

  /**
   * Executes the given SQL statement, which returns a single `ResultSet` object.
   *
   * @param query an SQL statement to be sent to the database,
   *         typically a static SQL `SELECT` statement
   * @param params optional parameters to replace placeholders in the query
   * @return a `ResultSet` object that contains the data produced by the given query; 
   *         null if a database access error occurs
   */
  public ResultSet executeQuery(String query, Object... params) {
    try {
      this.con.setCatalog(Connect.SCHEMA);
      PreparedStatement pstmt = con.prepareStatement(query);
    
      for (int i = 0; i < params.length; i++) {
        pstmt.setObject(i + 1, params[i]);
      }
    
      ResultSet rs = pstmt.executeQuery();
      return rs;
    } catch (SQLException e) {
      System.err.println("Something went wrong when running a query:\n" + e.getMessage());
      return null;
    }
  }

  /**
   * Executes the given SQL statement, which may be an `INSERT`, `UPDATE`, or `DELETE` statement 
   * or an SQL statement that returns nothing, such as an SQL DDL statement.
   *
   * @param query an SQL Data Manipulation Language (DML) statement,
   *           such as `INSERT`, `UPDATE` or `DELETE`; 
   *           or an SQL statement that returns nothing
   * @param params optional parameters to replace placeholders in the query
   */
  public void executeUpdate(String query, Object... params) {
    try {
      this.con.setCatalog(Connect.SCHEMA);
      PreparedStatement pstmt = this.con.prepareStatement(query);

      for (int i = 0; i < params.length; i++) {
        pstmt.setObject(i + 1, params[i]);
      }

      pstmt.executeUpdate();
    } catch (SQLException e) {
      System.err.println("Something went wrong when updating the table:\n" + e.getMessage());
    }
  }

  /**
   * Executes the given SQL statement and returns a boolean 
   * indicating whether the update was successful or not.
   *
   * @param query an SQL Data Manipulation Language (DML) statement, such as `INSERT`,
   *           `UPDATE` or `DELETE`
   * @param params optional parameters to replace placeholders in the query
   * @return `true` if the first result is a `ResultSet` object;
   *            `false` if it is an update count or there are no results
   */
  public boolean updateRes(String query, Object... params) {
    try {
      this.con.setCatalog(Connect.SCHEMA);
      PreparedStatement stm = this.con.prepareStatement(query);

      for (int i = 0; i < params.length; i++) {
        stm.setObject(i + 1, params[i]);
      }

      boolean updated = stm.executeUpdate() > 0;
      return updated;
    } catch (SQLException e) {
      System.err.println("Something went wrong when inserting/updating a rating:" + e.getMessage());
      return false;
    }
  }
}
