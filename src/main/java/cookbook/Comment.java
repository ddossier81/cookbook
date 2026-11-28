package cookbook;

import cookbook.backend.DataConnection;

/**
 * Deletes comments from the database.
 */
public class Comment {

  private final DataConnection dataCon = new DataConnection();

  /**
   * Deletes the comment shown in the comment list.
   *
   * @param comment the list entry, formatted as {@code username: comment text}
   */
  public void deleteComment(String comment) {
    String[] commentInfo = comment.split(":", 2);
    if (commentInfo.length < 2) {
      return;
    }

    dataCon.executeUpdate(
        "DELETE FROM comments WHERE commenter_uname = ? AND comment_contents = ?",
        commentInfo[0].trim(), commentInfo[1].trim());
  }
}
