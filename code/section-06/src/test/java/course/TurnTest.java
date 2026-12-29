package course;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;

class TurnTest extends PhoneTest {

    @Test
    void logOutClosesTheDoor() {
        logIn("mobium", "hunter2");
        waitFor(By.id("logoutBtn")).click();
        waitFor(By.id("username"));
        assertTrue(phone.findElements(By.id("welcomeText")).isEmpty());
    }

    @Test
    void spacesAndCapitalsAreForgiven() {
        logIn(" Mobium ", "hunter2");
        assertEquals("Welcome, mobium!", waitFor(By.id("welcomeText")).getText());
    }
}
