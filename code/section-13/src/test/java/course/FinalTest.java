package course;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Map;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;

class FinalTest extends PhoneTest {

    @Test
    void rule1_loggingOutForgetsThePassword() {
        logIn("mobium", "hunter2");
        waitFor(By.id("logoutBtn")).click();
        waitFor(By.id("username"));
        System.out.println("password box after logging out: " + phone.findElement(By.id("password")).getText());
        assertEquals("password", phone.findElement(By.id("password")).getText());
    }

    @Test
    void rule2_oneChoiceLeavesTheOthersAlone() {
        openDemo("Form Demo");
        waitFor(By.id("notifyCheck")).click();
        phone.findElement(By.id("planPro")).click();
        phone.findElement(By.id("planTeam")).click();
        waitForText("formState", "plan=team");
        assertEquals("notify=true terms=false plan=team theme=light", phone.findElement(By.id("formState")).getText());
    }

    void allow(String... permissions) {
        phone.executeScript("mobile: changePermissions", Map.of("appPackage", APP, "action", "grant",
                "permissions", Stream.of(permissions).map("android.permission."::concat).toList()));
    }

    void sendACode() {
        allow("POST_NOTIFICATIONS");
        openDemo("OTP Demo");
        waitFor(By.id("otpShowCode")).click();
        phone.findElement(By.id("otpSend")).click();
        waitForText("otpOutcome", "sent");
    }

    @Test
    void rule3_threeWrongCodesLockTheForm() {
        sendACode();
        for (int left = 2; left >= 0; left--) {
            waitFor(By.id("otpField")).sendKeys("000000");
            phone.findElement(By.id("otpVerifyField")).click();
            waitForText("otpOutcome", left > 0 ? "wrong code, " + left : "locked");
        }
    }

    @Test
    void rule4_aCodeWorksOnce() {
        sendACode();
        var code = waitFor(By.id("otpCodeShown")).getText().replaceAll("\\D", "");
        waitFor(By.id("otpField")).sendKeys(code);
        phone.findElement(By.id("otpVerifyField")).click();
        waitForText("otpOutcome", "verified");
        phone.findElement(By.id("otpVerifyField")).click();
        waiting().until(p -> !p.findElement(By.id("otpOutcome")).getText().contains("verified"));
        System.out.println("second time: " + phone.findElement(By.id("otpOutcome")).getText());
    }

    @Test
    void rule5_nothingYouTypedIsLost() {
        allow("ACCESS_FINE_LOCATION", "ACCESS_COARSE_LOCATION");
        openDemo("Interruption Demo");
        waitFor(By.id("keptDraft")).sendKeys("Dear Dana");
        phone.findElement(By.id("lostDraft")).sendKeys("Dear Sam");
        phone.findElement(By.id("askPermission")).click();
        waitForText("rebuildCount", "rebuilds: 1");
        assertEquals("Dear Dana", phone.findElement(By.id("keptDraft")).getText());
        assertEquals("Dear Sam", phone.findElement(By.id("lostDraft")).getText());
    }
}
