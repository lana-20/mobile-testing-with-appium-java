package course;

import static org.junit.jupiter.api.Assertions.assertEquals;

import io.appium.java_client.AppiumBy;
import org.junit.jupiter.api.RepeatedTest;

class NoWaitTest extends PhoneTest {

    @RepeatedTest(5)
    void yourTurnWithoutTheWait() {
        openDemo("Form Demo");
        waitFor(AppiumBy.id("notifyCheck")).click();
        phone.findElement(AppiumBy.id("planTeam")).click();
        phone.findElement(AppiumBy.id("darkSwitch")).click();
        assertEquals("notify=true terms=false plan=team theme=dark", phone.findElement(AppiumBy.id("formState")).getText());
    }
}
