package course;

import static org.junit.jupiter.api.Assertions.assertTrue;

import io.appium.java_client.AppiumBy;
import org.junit.jupiter.api.RepeatedTest;

class FlakyTest extends PhoneTest {

    @RepeatedTest(6)
    void newRowsArrive() throws Exception {
        openDemo("Busy Demo");
        waitFor(AppiumBy.id("busyRefresh")).click();
        Thread.sleep(700);
        assertTrue(phone.getPageSource().contains("generation 2"));
    }
}
