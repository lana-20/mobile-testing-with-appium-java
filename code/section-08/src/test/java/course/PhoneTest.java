package course;

import static org.openqa.selenium.support.ui.ExpectedConditions.textToBePresentInElementLocated;
import static org.openqa.selenium.support.ui.ExpectedConditions.visibilityOfElementLocated;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.options.UiAutomator2Options;
import java.net.URI;
import java.time.Duration;
import java.util.Map;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.WebDriverWait;

abstract class PhoneTest {
    static final String APP = "dev.mobium.mobiumapp";

    AndroidDriver phone;

    @BeforeEach
    void openApp() throws Exception {
        var server = System.getenv().getOrDefault("APPIUM_URL", "http://127.0.0.1:4723");
        phone = new AndroidDriver(URI.create(server).toURL(), options());
        // Without this, the driver looks for dev.mobium.mobiumapp:id/username
        phone.setSetting("disableIdLocatorAutocompletion", true);
    }

    UiAutomator2Options options() {
        return new UiAutomator2Options()
                .setAppPackage(APP)
                .setAppActivity(".MainActivity");
    }

    @AfterEach
    void closeApp() {
        if (phone != null) {
            phone.quit();
        }
    }

    WebDriverWait waiting() {
        return new WebDriverWait(phone, Duration.ofSeconds(10));
    }

    WebElement waitFor(By target) {
        return waiting().until(visibilityOfElementLocated(target));
    }

    void waitForText(String id, String text) {
        waiting().until(textToBePresentInElementLocated(AppiumBy.id(id), text));
    }

    void openDemo(String name) {
        waitFor(AppiumBy.accessibilityId("Login Demo"));
        phone.executeScript("mobile: scroll", Map.of("strategy", "accessibility id", "selector", name, "direction", "down"));
        phone.findElement(AppiumBy.accessibilityId(name)).click();
    }

    void logIn(String username, String password) {
        openDemo("Login Demo");
        waitFor(AppiumBy.id("username")).sendKeys(username);
        phone.findElement(AppiumBy.id("password")).sendKeys(password);
        phone.findElement(AppiumBy.id("loginBtn")).click();
    }
}
