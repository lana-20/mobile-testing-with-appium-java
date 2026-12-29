package course;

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

abstract class ShopTest {
    static final String SHOP = "dev.mobium.shop";

    AndroidDriver phone;

    @BeforeEach
    void openShop() throws Exception {
        var server = System.getenv().getOrDefault("APPIUM_URL", "http://127.0.0.1:4723");
        phone = new AndroidDriver(URI.create(server).toURL(),
                new UiAutomator2Options().setAppPackage(SHOP).setAppActivity(".MainActivity"));
        phone.setSetting("disableIdLocatorAutocompletion", true);
        openLink("mobiumshop://bugs?off=all");
        if (System.getenv("BUG") != null) {
            openLink("mobiumshop://bugs?on=" + System.getenv("BUG"));
        }
        openLink("mobiumshop://reset");
        waitFor(AppiumBy.id("catalogList"));
    }

    @AfterEach
    void closeShop() {
        if (phone != null) {
            phone.quit();
        }
    }

    void openLink(String url) {
        phone.executeScript("mobile: deepLink", Map.of("url", url, "package", SHOP));
    }

    WebElement waitFor(By target) {
        return new WebDriverWait(phone, Duration.ofSeconds(10)).until(visibilityOfElementLocated(target));
    }
}
