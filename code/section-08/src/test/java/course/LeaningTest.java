package course;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.options.UiAutomator2Options;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class LeaningTest extends PhoneTest {

    @Override
    UiAutomator2Options options() {
        return super.options().setNoReset(true).amend("appium:forceAppLaunch", true);
    }

    @Test
    @Order(1)
    void firstSave() {
        openDemo("Storage Demo");
        waitFor(AppiumBy.id("saveOneMoreBtn")).click();
        waitForText("storedCount", "stored: 1");
    }

    @Test
    @Order(2)
    void secondSave() {
        openDemo("Storage Demo");
        waitFor(AppiumBy.id("saveOneMoreBtn")).click();
        waitForText("storedCount", "stored: 2");
    }
}
