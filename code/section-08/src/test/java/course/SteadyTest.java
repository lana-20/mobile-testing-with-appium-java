package course;

import org.junit.jupiter.api.RepeatedTest;
import org.openqa.selenium.By;

class SteadyTest extends PhoneTest {

    @RepeatedTest(6)
    void newRowsArrive() {
        openDemo("Busy Demo");
        waitFor(By.id("busyRefresh")).click();
        waitFor(By.xpath("//*[contains(@text, 'generation 2')]"));
    }
}
