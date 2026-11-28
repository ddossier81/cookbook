package cookbook.backend;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class PasswordHasherTest {

  @Test
  void acceptsTheOriginalPassword() {
    String stored = PasswordHasher.hash("correct horse battery staple");

    assertTrue(PasswordHasher.verify("correct horse battery staple", stored));
  }

  @Test
  void rejectsOtherPasswords() {
    String stored = PasswordHasher.hash("secret");

    assertFalse(PasswordHasher.verify("Secret", stored));
    assertFalse(PasswordHasher.verify("", stored));
  }

  @Test
  void neverStoresThePasswordItself() {
    String stored = PasswordHasher.hash("plain-text");

    assertFalse(stored.contains("plain-text"));
    assertTrue(stored.startsWith("pbkdf2$"));
  }

  @Test
  void saltsEveryHash() {
    assertNotEquals(PasswordHasher.hash("same"), PasswordHasher.hash("same"));
  }

  @Test
  void rejectsMalformedStoredValues() {
    assertFalse(PasswordHasher.verify("x", null));
    assertFalse(PasswordHasher.verify("x", ""));
    assertFalse(PasswordHasher.verify("x", "5e884898da28047151d0e56f8dc62927"));
    assertFalse(PasswordHasher.verify("x", "pbkdf2$abc$not-base64$???"));
  }
}
