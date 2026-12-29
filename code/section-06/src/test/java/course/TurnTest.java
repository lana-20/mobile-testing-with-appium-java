package course;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.appium.java_client.AppiumBy;
import org.junit.jupiter.api.Test;

class TurnTest extends PhoneTest {

    @Test
    void logOutClosesTheDoor() {
        logIn("mobium", "hunter2");
        waitFor(AppiumBy.id("logoutBtn")).click();
        waitFor(AppiumBy.id("username"));
        assertTrue(phone.findElements(AppiumBy.id("welcomeText")).isEmpty());
    }

    @Test
    void spacesAndCapitalsAreForgiven() {
        logIn(" Mobium ", "hunter2");
        assertEquals("Welcome, mobium!", waitFor(AppiumBy.id("welcomeText")).getText());
    }
}
