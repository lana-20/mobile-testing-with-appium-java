package course;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.appium.java_client.AppiumBy;
import org.junit.jupiter.api.Test;

/** Three tests, each with one mistake. Find it before you run it. */
class BugHuntTest extends PhoneTest {

    @Test
    void one() {
        logIn("mobium", "hunter2");
        assertEquals("Welcome, mobium!", phone.findElement(AppiumBy.id("welcomeText")).getText());
    }

    @Test
    void two() {
        openDemo("Form Demo");
        waitFor(AppiumBy.id("notifyCheck")).click();
        phone.findElement(AppiumBy.id("planPro")).click();
        phone.findElement(AppiumBy.id("notifyCheck")).click();
        waitForText("formState", "plan=pro");
        assertTrue(phone.findElement(AppiumBy.id("formState")).getText().contains("notify=true"));
    }

    @Test
    void three() {
        logIn("mobium", "wrongpass");
        waitFor(AppiumBy.id("loginError"));
        assertTrue(phone.findElements(AppiumBy.id("loginBtn")).size() >= 0);
    }
}
