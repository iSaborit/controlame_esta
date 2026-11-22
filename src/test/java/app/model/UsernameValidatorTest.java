package app.model;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class UsernameValidatorTest {

    @Test
    public void validUsernames() {
        assertTrue(UsernameValidator.isValid("abc"));
        assertTrue(UsernameValidator.isValid("Alice_123"));
        assertTrue(UsernameValidator.isValid("user-name"));
        assertTrue(UsernameValidator.isValid("a".repeat(24)));
    }

    @Test
    public void invalidLength() {
        assertFalse(UsernameValidator.isValid(null));
        assertFalse(UsernameValidator.isValid(""));
        assertFalse(UsernameValidator.isValid("ab"));
        assertFalse(UsernameValidator.isValid("a".repeat(25)));
    }

    @Test
    public void invalidCharacters() {
        assertFalse(UsernameValidator.isValid("alice bob"));
        assertFalse(UsernameValidator.isValid("alice@home"));
        assertFalse(UsernameValidator.isValid("alice.bob"));
        assertFalse(UsernameValidator.isValid("alice!"));
    }
}
