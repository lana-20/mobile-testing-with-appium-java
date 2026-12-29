package course;

import static org.openqa.selenium.support.ui.ExpectedConditions.visibilityOfElementLocated;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.ios.IOSDriver;
import io.appium.java_client.ios.options.XCUITestOptions;
import java.net.URI;
import java.time.Duration;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.WebDriverWait;

class IPhoneFindingTest {

    @Test
    void namesOnAnIPhone() throws Exception {
        var options = new XCUITestOptions()
                .setDeviceName("iPhone 17 Pro")
                .setPlatformVersion("26.5")
                .setBundleId("dev.mobium.mobiumapp");
        var server = System.getenv().getOrDefault("APPIUM_URL", "http://127.0.0.1:4723");
        var phone = new IOSDriver(URI.create(server).toURL(), options);
        try {
            var spoken = AppiumBy.iOSNsPredicateString("label == 'Login Demo'");
            var button = new WebDriverWait(phone, Duration.ofSeconds(10)).until(visibilityOfElementLocated(spoken));
            System.out.println("accessibilityId \"Login Demo\": " + phone.findElements(AppiumBy.accessibilityId("Login Demo")).size());
            System.out.println("label \"Login Demo\": " + phone.findElements(spoken).size());
            System.out.println("its name: " + button.getAttribute("name"));
            button.click();

            var username = new WebDriverWait(phone, Duration.ofSeconds(10)).until(visibilityOfElementLocated(By.id("username")));
            username.sendKeys("mob");
            username.sendKeys("ium");
            System.out.println("typed twice: " + username.getText());

            phone.executeScript("mobile: terminateApp", Map.of("bundleId", "dev.mobium.mobiumapp"));
            phone.activateApp("dev.mobium.mobiumapp");
            new WebDriverWait(phone, Duration.ofSeconds(10)).until(visibilityOfElementLocated(spoken));
            System.out.println("Table Demo, before scrolling: found "
                    + phone.findElements(AppiumBy.iOSNsPredicateString("label == 'Table Demo'")).size() + ", visible "
                    + phone.findElement(AppiumBy.iOSNsPredicateString("label == 'Table Demo'")).isDisplayed());
        } finally {
            phone.quit();
        }
    }
}
