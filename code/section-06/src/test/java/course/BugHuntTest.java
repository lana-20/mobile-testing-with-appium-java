package course;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;

/** Three tests, each with one mistake. Find it before you run it. */
class BugHuntTest extends PhoneTest {

    @Test
    void one() {
        logIn("mobium", "hunter2");
        assertEquals("Welcome, mobium!", phone.findElement(By.id("welcomeText")).getText());
    }

    @Test
    void two() {
        openDemo("Form Demo");
        waitFor(By.id("notifyCheck")).click();
        phone.findElement(By.id("planPro")).click();
        phone.findElement(By.id("notifyCheck")).click();
        waitForText("formState", "plan=pro");
        assertTrue(phone.findElement(By.id("formState")).getText().contains("notify=true"));
    }

    @Test
    void three() {
        logIn("mobium", "wrongpass");
        waitFor(By.id("loginError"));
        assertTrue(phone.findElements(By.id("loginBtn")).size() >= 0);
    }
}
