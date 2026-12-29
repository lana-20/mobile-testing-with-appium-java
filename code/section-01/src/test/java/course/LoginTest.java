package course;

import static org.junit.jupiter.api.Assertions.assertEquals;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.options.UiAutomator2Options;
import java.net.URI;
import java.time.Duration;
import org.junit.jupiter.api.Test;

class LoginTest {

    @Test
    void logIn() throws Exception {
        var options = new UiAutomator2Options()
                .setAppPackage("dev.mobium.mobiumapp")
                .setAppActivity(".MainActivity");
        var server = System.getenv().getOrDefault("APPIUM_URL", "http://127.0.0.1:4723");
        var phone = new AndroidDriver(URI.create(server).toURL(), options);
        try {
            phone.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
            phone.setSetting("disableIdLocatorAutocompletion", true);
            phone.findElement(AppiumBy.accessibilityId("Login Demo")).click();
            phone.findElement(AppiumBy.id("username")).sendKeys("mobium");
            phone.findElement(AppiumBy.id("password")).sendKeys("hunter2");
            phone.findElement(AppiumBy.id("loginBtn")).click();
            assertEquals("Welcome, mobium!", phone.findElement(AppiumBy.id("welcomeText")).getText());
        } finally {
            phone.quit();
        }
    }
}
