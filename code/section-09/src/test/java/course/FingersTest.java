package course;

import static org.openqa.selenium.support.ui.ExpectedConditions.alertIsPresent;

import io.appium.java_client.AppiumBy;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class FingersTest extends PhoneTest {

    void openGesture(String name) {
        openDemo("Gestures");
        waitFor(AppiumBy.accessibilityId(name)).click();
    }

    @Test
    void longPress() {
        openGesture("Tap and Press");
        phone.executeScript("mobile: longClickGesture", Map.of("elementId", waitFor(AppiumBy.id("pressTarget")), "duration", 1000));
        waitForText("lastGesture", "long press");
    }

    @Test
    void drag() {
        openGesture("Drag");
        var from = waitFor(AppiumBy.id("dragSource"));
        var to = phone.findElement(AppiumBy.id("dropZone")).getRect();
        phone.executeScript("mobile: dragGesture", Map.of("elementId", from,
                "endX", to.x + to.width / 2, "endY", to.y + to.height / 2));
        waitForText("lastDrag", "dropped yes");
        System.out.println(phone.findElement(AppiumBy.id("lastDrag")).getText());
    }

    @Test
    void swipeToACard() {
        openDemo("Pager Demo");
        var pager = waitFor(AppiumBy.id("pager"));
        for (int i = 0; i < 8 && phone.findElements(AppiumBy.id("card3")).isEmpty(); i++) {
            phone.executeScript("mobile: scrollGesture", Map.of("elementId", pager, "direction", "right", "percent", 0.5));
        }
        waitFor(AppiumBy.id("card3")).click();
        waitForText("pagerTapped", "Card 3");
    }

    @Test
    void aSwipeGoesTooFar() {
        openDemo("Pager Demo");
        var pager = waitFor(AppiumBy.id("pager"));
        phone.executeScript("mobile: swipeGesture", Map.of("elementId", pager, "direction", "left", "percent", 0.75));
        System.out.println("cards after one swipe: " + cards());
        phone.executeScript("mobile: swipeGesture", Map.of("elementId", pager, "direction", "left", "percent", 0.75));
        System.out.println("cards after two swipes: " + cards());
    }

    String cards() {
        return phone.findElements(AppiumBy.xpath("//*[starts-with(@resource-id, 'card')]")).stream()
                .map(card -> card.getAttribute("resource-id")).toList().toString();
    }

    @Test
    void answerADialog() {
        openDemo("Dialog Demo");
        waitFor(AppiumBy.id("twoButtonBtn")).click();
        var alert = waiting().until(alertIsPresent());
        System.out.println("dialog: " + alert.getText().replace('\n', '|'));
        phone.executeScript("mobile: acceptAlert", Map.of("buttonLabel", "KEEP EDITING"));
        waitForText("dialogOutcome", "Keep");
        System.out.println(phone.findElement(AppiumBy.id("dialogOutcome")).getText());
    }

    @Test
    void sayNoToLocation() {
        phone.terminateApp(APP);
        phone.executeScript("mobile: changePermissions", Map.of("appPackage", APP, "action", "revoke",
                "permissions", List.of("android.permission.ACCESS_FINE_LOCATION", "android.permission.ACCESS_COARSE_LOCATION")));
        phone.activateApp(APP);
        openDemo("Dialog Demo");
        waitFor(AppiumBy.id("locationBtn")).click();
        waitFor(AppiumBy.xpath("//*[contains(@resource-id, 'permission_deny')]")).click();
        waitForText("dialogOutcome", "location: denied");
    }

    @Test
    void goAwayAndComeBack() {
        openDemo("Interruption Demo");
        waitFor(AppiumBy.id("keptDraft")).sendKeys("Dear Dana");
        phone.runAppInBackground(Duration.ofSeconds(3));
        waitForText("keptDraft", "Dear Dana");
    }

    @Test
    void theLateDialog() {
        openDemo("Dialog Demo");
        waitFor(AppiumBy.id("lateAlertBtn")).click();
        waitFor(AppiumBy.xpath("//*[@text='Session expiring']"));
        phone.findElement(AppiumBy.xpath("//android.widget.Button[translate(@text, 'STAY', 'stay')='stay']")).click();
        waitForText("dialogOutcome", "late: Stay");
    }
}
