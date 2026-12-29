package course;

import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;

class StandingTest extends PhoneTest {

    @Test
    void oneSave() {
        openDemo("Storage Demo");
        waitFor(By.id("saveOneMoreBtn")).click();
        waitForText("storedCount", "stored: 1");
    }

    @Test
    void twoSaves() {
        openDemo("Storage Demo");
        waitFor(By.id("saveOneMoreBtn")).click();
        phone.findElement(By.id("saveOneMoreBtn")).click();
        waitForText("storedCount", "stored: 2");
    }
}
