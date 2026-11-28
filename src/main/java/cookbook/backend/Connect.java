package cookbook.backend;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Provides the JDBC connection to the MySQL server.
 *
 * <p>The whole application shares one connection. Connection settings come from the
 * environment variables {@code COOKBOOK_DB_URL}, {@code COOKBOOK_DB_USER} and
 * {@code COOKBOOK_DB_PASSWORD}, with defaults that match a local development server.
 */
public class Connect {

  /** Name of the schema that holds all application tables. */
  public static final String SCHEMA = "cookbook";

  private static final String URL = setting("COOKBOOK_DB_URL", "jdbc:mysql://localhost:3306/");
  private static final String USER = setting("COOKBOOK_DB_USER", "root");
  // An empty password is valid, so only a missing variable falls back to the default.
  private static final String PASSWORD =
      System.getenv("COOKBOOK_DB_PASSWORD") == null ? "root" : System.getenv("COOKBOOK_DB_PASSWORD");

  private static Connection shared;

  /**
   * Returns the shared connection to the database server, opening it on first use.
   * The connection is not bound to a schema; callers select {@link #SCHEMA} themselves.
   *
   * @return the connection
   * @throws IllegalStateException if the server cannot be reached
   */
  public Connection connect() {
    synchronized (Connect.class) {
      try {
        if (shared == null || shared.isClosed()) {
          shared = DriverManager.getConnection(URL, USER, PASSWORD);
        }
        return shared;
      } catch (SQLException e) {
        throw new IllegalStateException(
            "Could not connect to the database at " + URL + " as user '" + USER + "'. "
            + "Check that MySQL is running and that COOKBOOK_DB_URL, COOKBOOK_DB_USER and "
            + "COOKBOOK_DB_PASSWORD are correct.", e);
      }
    }
  }

  private static String setting(String name, String fallback) {
    String value = System.getenv(name);
    return value == null || value.isBlank() ? fallback : value;
  }
}
