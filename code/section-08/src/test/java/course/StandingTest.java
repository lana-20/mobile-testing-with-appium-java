package course;

import io.appium.java_client.AppiumBy;
import org.junit.jupiter.api.Test;

class StandingTest extends PhoneTest {

    @Test
    void oneSave() {
        openDemo("Storage Demo");
        waitFor(AppiumBy.id("saveOneMoreBtn")).click();
        waitForText("storedCount", "stored: 1");
    }

    @Test
    void twoSaves() {
        openDemo("Storage Demo");
        waitFor(AppiumBy.id("saveOneMoreBtn")).click();
        phone.findElement(AppiumBy.id("saveOneMoreBtn")).click();
        waitForText("storedCount", "stored: 2");
    }
}
