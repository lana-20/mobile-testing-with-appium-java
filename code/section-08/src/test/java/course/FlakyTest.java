package course;

import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.RepeatedTest;
import org.openqa.selenium.By;

class FlakyTest extends PhoneTest {

    @RepeatedTest(6)
    void newRowsArrive() throws Exception {
        openDemo("Busy Demo");
        waitFor(By.id("busyRefresh")).click();
        Thread.sleep(700);
        assertTrue(phone.getPageSource().contains("generation 2"));
    }
}
