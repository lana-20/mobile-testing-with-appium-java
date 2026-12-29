package course;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.openqa.selenium.support.ui.ExpectedConditions.visibilityOfElementLocated;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.options.UiAutomator2Options;
import java.net.URI;
import java.time.Duration;
import java.util.Map;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.ScreenOrientation;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.WebDriverWait;

class ShopTest {
    static final String SHOP = "dev.mobium.shop";

    AndroidDriver phone;

    @BeforeEach
    void openShop() throws Exception {
        var server = System.getenv().getOrDefault("APPIUM_URL", "http://127.0.0.1:4723");
        phone = new AndroidDriver(URI.create(server).toURL(),
                new UiAutomator2Options().setAppPackage(SHOP).setAppActivity(".MainActivity"));
        phone.setSetting("disableIdLocatorAutocompletion", true);
        openLink("mobiumshop://reset");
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

    void addAMug() {
        waitFor(By.id("product_mug")).click();
        waitFor(By.id("addToCart")).click();
        waitFor(AppiumBy.accessibilityId("Cart, 1 item"));
    }

    @Test
    void aLinkEmptiesTheShop() {
        addAMug();
        System.out.println("before: " + cart());
        openLink("mobiumshop://reset");
        waitFor(AppiumBy.accessibilityId("Cart, 0 items"));
        System.out.println("after: " + cart());
    }

    String cart() {
        return phone.findElement(By.xpath("//*[starts-with(@content-desc, 'Cart, ')]")).getAttribute("content-desc");
    }

    @Test
    void aWrongLink() {
        openLink("mobiumshop://bugs?on=banana");
        System.out.println("wrong link: " + waitFor(By.id("linkError")).getText());
        phone.findElement(By.id("linkErrorOk")).click();
    }

    @Test
    void sideways() {
        addAMug();
        waitFor(By.id("viewCart")).click();
        waitFor(By.id("checkoutBtn")).click();
        waitFor(By.id("ship_pickup")).click();
        waitFor(By.id("continueDelivery")).click();
        waitFor(By.id("field_name")).sendKeys("Ada Lovelace");
        System.out.println("upright: " + phone.manage().window().getSize());
        try {
            phone.rotate(ScreenOrientation.LANDSCAPE);
            System.out.println("sideways: " + phone.manage().window().getSize()
                    + ", screen: " + waitFor(By.id("screenTitle")).getText());
            assertEquals("Ada Lovelace", waitFor(By.id("field_name")).getText());
        } finally {
            phone.rotate(ScreenOrientation.PORTRAIT);
        }
    }
}
