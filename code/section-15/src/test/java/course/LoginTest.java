package course;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;

class LoginTest extends PhoneTest {

    @Test
    void rightPassword() {
        logIn("mobium", "hunter2");
        assertEquals("Welcome, mobium!", waitFor(By.id("welcomeText")).getText());
    }

    @Test
    void wrongPassword() {
        logIn("mobium", "wrongpass");
        assertEquals("Incorrect username or password.", waitFor(By.id("loginError")).getText());
    }

    @Test
    void twoLettersIsTooShort() {
        logIn("ab", "hunter2");
        assertEquals("Username must be at least 3 characters.", waitFor(By.id("userError")).getText());
    }
}
