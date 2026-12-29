package course;

import static org.junit.jupiter.api.Assertions.assertEquals;

import io.appium.java_client.AppiumBy;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class EdgesTest extends PhoneTest {

    @Test
    void twoLettersIsTooShort() {
        logIn("ab", "hunter2");
        assertEquals("Username must be at least 3 characters.", waitFor(AppiumBy.id("userError")).getText());
    }

    @ParameterizedTest
    @ValueSource(strings = {"abc", "abcd"})
    void threeLettersOrMoreIsFine(String username) {
        logIn(username, "hunter2");
        assertEquals("Incorrect username or password.", waitFor(AppiumBy.id("loginError")).getText());
    }

    @Test
    void passwordOfFiveIsTooShort() {
        logIn("mobium", "12345");
        assertEquals("Password must be at least 6 characters.", waitFor(AppiumBy.id("passError")).getText());
    }
}
