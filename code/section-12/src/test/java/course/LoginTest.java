package course;

import static org.junit.jupiter.api.Assertions.assertEquals;

import io.appium.java_client.AppiumBy;
import org.junit.jupiter.api.Test;

class LoginTest extends PhoneTest {

    @Test
    void rightPassword() {
        logIn("mobium", "hunter2");
        assertEquals("Welcome, mobium!", waitFor(AppiumBy.id("welcomeText")).getText());
    }

    @Test
    void wrongPassword() {
        logIn("mobium", "wrongpass");
        assertEquals("Incorrect username or password.", waitFor(AppiumBy.id("loginError")).getText());
    }

    @Test
    void twoLettersIsTooShort() {
        logIn("ab", "hunter2");
        assertEquals("Username must be at least 3 characters.", waitFor(AppiumBy.id("userError")).getText());
    }
}
