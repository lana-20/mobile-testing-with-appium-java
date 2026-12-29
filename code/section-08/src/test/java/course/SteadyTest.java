package course;

import io.appium.java_client.AppiumBy;
import org.junit.jupiter.api.RepeatedTest;

class SteadyTest extends PhoneTest {

    @RepeatedTest(6)
    void newRowsArrive() {
        openDemo("Busy Demo");
        waitFor(AppiumBy.id("busyRefresh")).click();
        waitFor(AppiumBy.xpath("//*[contains(@text, 'generation 2')]"));
    }
}
