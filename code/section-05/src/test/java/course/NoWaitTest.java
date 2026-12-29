package course;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.RepeatedTest;
import org.openqa.selenium.By;

class NoWaitTest extends PhoneTest {

    @RepeatedTest(5)
    void yourTurnWithoutTheWait() {
        openDemo("Form Demo");
        waitFor(By.id("notifyCheck")).click();
        phone.findElement(By.id("planTeam")).click();
        phone.findElement(By.id("darkSwitch")).click();
        assertEquals("notify=true terms=false plan=team theme=dark", phone.findElement(By.id("formState")).getText());
    }
}
