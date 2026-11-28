package cookbook;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import javafx.scene.image.Image;

/**
 * Central place for loading images.
 *
 * <p>Images that ship with the application live on the classpath under {@code /images}.
 * Pictures that users attach to their own recipes are copied to a folder in the user's
 * home directory, so they survive application updates.
 */
public final class Images {

  private static final String BUNDLED_PREFIX = "images/";
  private static final String PLACEHOLDER = "noImgFound.png";
  private static final Path UPLOAD_DIR =
      Path.of(System.getProperty("user.home"), ".cookbook", "images");

  private Images() {
  }

  /**
   * Loads an image that is bundled with the application.
   *
   * @param fileName file name inside the {@code /images} resource folder
   * @return the image
   * @throws IllegalArgumentException if no such resource exists
   */
  public static Image bundled(String fileName) {
    InputStream stream = Images.class.getResourceAsStream("/" + BUNDLED_PREFIX + fileName);
    if (stream == null) {
      throw new IllegalArgumentException("Missing image resource: " + fileName);
    }
    try (stream) {
      return new Image(stream);
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
  }

  /**
   * Loads the picture of a recipe from the path stored in the database. The path is
   * either a bundled image ({@code images/name.png}) or a file copied by
   * {@link #storeUpload(Path)}. If it cannot be found, a placeholder is returned
   * instead, so a missing picture never breaks a page.
   *
   * @param storedPath path from the {@code recipe_img} table, may be {@code null}
   * @return the recipe picture or the placeholder
   */
  public static Image recipe(String storedPath) {
    if (storedPath != null && !storedPath.isBlank()) {
      if (storedPath.startsWith(BUNDLED_PREFIX)) {
        InputStream stream = Images.class.getResourceAsStream("/" + storedPath);
        if (stream != null) {
          try (stream) {
            return new Image(stream);
          } catch (IOException e) {
            // Fall through to the placeholder.
          }
        }
      } else if (Files.isReadable(Path.of(storedPath))) {
        return new Image(Path.of(storedPath).toUri().toString());
      }
    }
    return bundled(PLACEHOLDER);
  }

  /**
   * Copies a picture chosen by the user into the application's image folder.
   *
   * @param source the file the user selected
   * @return the path to store in the database
   * @throws IOException if the file cannot be copied
   */
  public static String storeUpload(Path source) throws IOException {
    Files.createDirectories(UPLOAD_DIR);
    Path target = UPLOAD_DIR.resolve(System.currentTimeMillis() + "-" + source.getFileName());
    Files.copy(source, target, StandardCopyOption.REPLACE_EXISTING);
    return target.toString();
  }
}
