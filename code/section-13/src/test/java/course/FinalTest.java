package course;

import static org.junit.jupiter.api.Assertions.assertEquals;

import io.appium.java_client.AppiumBy;
import java.util.Map;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

class FinalTest extends PhoneTest {

    @Test
    void rule1_loggingOutForgetsThePassword() {
        logIn("mobium", "hunter2");
        waitFor(AppiumBy.id("logoutBtn")).click();
        waitFor(AppiumBy.id("username"));
        System.out.println("password box after logging out: " + phone.findElement(AppiumBy.id("password")).getText());
        assertEquals("password", phone.findElement(AppiumBy.id("password")).getText());
    }

    @Test
    void rule2_oneChoiceLeavesTheOthersAlone() {
        openDemo("Form Demo");
        waitFor(AppiumBy.id("notifyCheck")).click();
        phone.findElement(AppiumBy.id("planPro")).click();
        phone.findElement(AppiumBy.id("planTeam")).click();
        waitForText("formState", "plan=team");
        assertEquals("notify=true terms=false plan=team theme=light", phone.findElement(AppiumBy.id("formState")).getText());
    }

    void allow(String... permissions) {
        phone.executeScript("mobile: changePermissions", Map.of("appPackage", APP, "action", "grant",
                "permissions", Stream.of(permissions).map("android.permission."::concat).toList()));
    }

    void sendACode() {
        allow("POST_NOTIFICATIONS");
        openDemo("OTP Demo");
        waitFor(AppiumBy.id("otpShowCode")).click();
        phone.findElement(AppiumBy.id("otpSend")).click();
        waitForText("otpOutcome", "sent");
    }

    @Test
    void rule3_threeWrongCodesLockTheForm() {
        sendACode();
        for (int left = 2; left >= 0; left--) {
            waitFor(AppiumBy.id("otpField")).sendKeys("000000");
            phone.findElement(AppiumBy.id("otpVerifyField")).click();
            waitForText("otpOutcome", left > 0 ? "wrong code, " + left : "locked");
        }
    }

    @Test
    void rule4_aCodeWorksOnce() {
        sendACode();
        var code = waitFor(AppiumBy.id("otpCodeShown")).getText().replaceAll("\\D", "");
        waitFor(AppiumBy.id("otpField")).sendKeys(code);
        phone.findElement(AppiumBy.id("otpVerifyField")).click();
        waitForText("otpOutcome", "verified");
        phone.findElement(AppiumBy.id("otpVerifyField")).click();
        waiting().until(p -> !p.findElement(AppiumBy.id("otpOutcome")).getText().contains("verified"));
        System.out.println("second time: " + phone.findElement(AppiumBy.id("otpOutcome")).getText());
    }

    @Test
    void rule5_nothingYouTypedIsLost() {
        allow("ACCESS_FINE_LOCATION", "ACCESS_COARSE_LOCATION");
        openDemo("Interruption Demo");
        waitFor(AppiumBy.id("keptDraft")).sendKeys("Dear Dana");
        phone.findElement(AppiumBy.id("lostDraft")).sendKeys("Dear Sam");
        phone.findElement(AppiumBy.id("askPermission")).click();
        waitForText("rebuildCount", "rebuilds: 1");
        assertEquals("Dear Dana", phone.findElement(AppiumBy.id("keptDraft")).getText());
        assertEquals("Dear Sam", phone.findElement(AppiumBy.id("lostDraft")).getText());
    }
}
