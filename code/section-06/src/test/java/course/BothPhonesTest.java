package course;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.openqa.selenium.support.ui.ExpectedConditions.visibilityOfElementLocated;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.AppiumDriver;
import io.appium.java_client.android.options.UiAutomator2Options;
import io.appium.java_client.ios.options.XCUITestOptions;
import java.net.URI;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.Capabilities;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.WebDriverWait;

class BothPhonesTest {
    static final String APP = "dev.mobium.mobiumapp";
    static final boolean IPHONE = "ios".equals(System.getenv("PLATFORM"));

    static Capabilities options() {
        if (IPHONE) {
            return new XCUITestOptions().setDeviceName("iPhone 17 Pro").setPlatformVersion("26.5").setBundleId(APP);
        }
        return new UiAutomator2Options().setAppPackage(APP).setAppActivity(".MainActivity")
                .amend("appium:settings[disableIdLocatorAutocompletion]", true);
    }

    @Test
    void rightPassword() throws Exception {
        logInAndRead("hunter2", "welcomeText", "Welcome, mobium!");
        System.out.println("Logged in on " + (IPHONE ? "an iPhone" : "an Android"));
    }

    @Test
    void wrongPassword() throws Exception {
        logInAndRead("wrongpass", "loginError", "Incorrect username or password.");
    }

    void logInAndRead(String password, String id, String expected) throws Exception {
        var server = System.getenv().getOrDefault("APPIUM_URL", "http://127.0.0.1:4723");
        var phone = new AppiumDriver(URI.create(server).toURL(), options());
        try {
            waitFor(phone, spoken("Login Demo")).click();
            waitFor(phone, AppiumBy.id("username")).sendKeys("mobium");
            waitFor(phone, AppiumBy.id("password")).sendKeys(password);
            phone.executeScript("mobile: hideKeyboard", IPHONE ? Map.of("keys", List.of("return", "done", "go")) : Map.of());
            waitFor(phone, AppiumBy.id("loginBtn")).click();
            assertEquals(expected, waitFor(phone, AppiumBy.id(id)).getText());
        } finally {
            phone.quit();
        }
    }

    static By spoken(String name) {
        return IPHONE ? AppiumBy.iOSNsPredicateString("label == '" + name + "'") : AppiumBy.accessibilityId(name);
    }

    static WebElement waitFor(AppiumDriver phone, By target) {
        return new WebDriverWait(phone, Duration.ofSeconds(10)).until(visibilityOfElementLocated(target));
    }
}
