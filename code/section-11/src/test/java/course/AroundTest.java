package course;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.Location;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.InvalidElementStateException;
import org.openqa.selenium.ScreenOrientation;

class AroundTest extends PhoneTest {

    void startEmpty() {
        phone.executeScript("mobile: clearApp", Map.of("appId", APP));
        phone.activateApp(APP);
        waitFor(AppiumBy.accessibilityId("Login Demo"));
    }

    @Test
    void stoppingKeepsYourThings() {
        startEmpty();
        openDemo("Storage Demo");
        waitFor(AppiumBy.id("saveOneMoreBtn")).click();
        waitForText("storedCount", "stored: 1");
        phone.terminateApp(APP);
        phone.activateApp(APP);
        openDemo("Storage Demo");
        waitForText("storedCount", "stored: 1");
        startEmpty();
        openDemo("Storage Demo");
        waitForText("storedCount", "stored: 0");
    }

    @Test
    void permissionAlreadyGiven() {
        allowLocation();
        openDemo("Dialog Demo");
        waitFor(AppiumBy.id("locationBtn")).click();
        waitForText("dialogOutcome", "location: granted");
    }

    @Test
    void sideways() {
        try {
            var refusal = assertThrows(InvalidElementStateException.class, () -> phone.rotate(ScreenOrientation.LANDSCAPE));
            System.out.println("our app: " + refusal.getMessage().lines().findFirst().orElse(""));

            phone.activateApp("com.android.settings");
            phone.rotate(ScreenOrientation.LANDSCAPE);
            System.out.println("Settings: " + phone.getOrientation() + " " + phone.manage().window().getSize());
        } finally {
            phone.rotate(ScreenOrientation.PORTRAIT);
            phone.terminateApp("com.android.settings");
        }
    }

    void allowLocation() {
        phone.executeScript("mobile: changePermissions", Map.of("appPackage", APP, "action", "grant",
                "permissions", List.of("android.permission.ACCESS_FINE_LOCATION", "android.permission.ACCESS_COARSE_LOCATION")));
    }

    @Test
    void paris() {
        allowLocation();
        openDemo("Location Demo");
        waitFor(AppiumBy.id("coords"));
        phone.setLocation(new Location(48.8584, 2.2945));
        waitForText("coords", "48.858");
        System.out.println(phone.findElement(AppiumBy.id("coords")).getText());
    }

    @Test
    void thePhoneRings() {
        openDemo("Interruption Demo");
        waitFor(AppiumBy.id("keptDraft")).sendKeys("Dear Dana");
        phone.executeScript("mobile: gsmCall", Map.of("phoneNumber", "5551234567", "action", "call"));
        phone.executeScript("mobile: gsmCall", Map.of("phoneNumber", "5551234567", "action", "cancel"));
        waitForText("keptDraft", "Dear Dana");
    }

    @Test
    void noNetwork() {
        phone.executeScript("mobile: setConnectivity", Map.of("wifi", false, "data", false));
        try {
            System.out.println("network: " + phone.executeScript("mobile: getConnectivity", Map.of("services", List.of("wifi", "data"))));
            logIn("mobium", "hunter2");
            assertEquals("Welcome, mobium!", waitFor(AppiumBy.id("welcomeText")).getText());
        } finally {
            phone.executeScript("mobile: setConnectivity", Map.of("wifi", true, "data", true));
        }
    }

    @Test
    void yourTurn() {
        startEmpty();
        openDemo("Storage Demo");
        waitFor(AppiumBy.id("saveOneMoreBtn")).click();
        waitForText("storedCount", "stored: 1");
        phone.executeScript("mobile: setConnectivity", Map.of("wifi", false, "data", false));
        try {
            phone.terminateApp(APP);
            phone.activateApp(APP);
            openDemo("Storage Demo");
            waitForText("storedCount", "stored: 1");
        } finally {
            phone.executeScript("mobile: setConnectivity", Map.of("wifi", true, "data", true));
        }
    }
}
