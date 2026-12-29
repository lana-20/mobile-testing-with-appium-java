package course;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.options.UiAutomator2Options;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.net.URL;
import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertFalse;

class FirstTryTest {

    private AndroidDriver driver;
    private WebDriverWait wait;

    @BeforeEach
    void setUp() throws Exception {
        UiAutomator2Options options = new UiAutomator2Options()
                .setAppPackage("dev.mobium.shop")
                .setAppActivity(".MainActivity")
                .setNoReset(false); // clears app data: the cart survives restarts

        String server = System.getProperty("appium.url", "http://127.0.0.1:4723");
        driver = new AndroidDriver(new URL(server), options);
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    @AfterEach
    void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }

    @Test
    void emptyCartShowsZeroTotalsAndBlocksCheckout() {
        tap("tab_cart");

        assertText("emptyCart", "Your cart is empty");
        assertText("sumMerch", "$0.00");
        assertText("sumTotal", "$0.00");
        assertFalse(find("checkoutBtn").isEnabled());
        assertBadge("Cart, 0 items");
    }

    @Test
    void addingRequiresASize() {
        tap("product_tee");

        assertFalse(find("addToCart").isEnabled());
        assertFalse(find("qtyMinus").isEnabled());
    }

    @Test
    void addedItemAppearsWithQuantityAndTotals() {
        tap("product_tee");
        tap("size_M");
        tap("qtyPlus");
        assertText("qtyValue", "2");
        tap("addToCart");
        assertBadge("Cart, 2 items");

        tap("tab_cart");

        assertText("lineQty_tee_M", "2");
        assertText("lineTotal_tee_M", "$48.00");
        assertText("sumMerch", "$48.00");
        assertText("sumTotal", "$48.00");
    }

    @Test
    void sizesGetSeparateLinesAndXxlCostsMore() {
        tap("product_tee");
        tap("size_XXL");
        assertText("productPrice", "$26.00");
        tap("addToCart");
        assertBadge("Cart, 1 item");
        tap("size_M");
        assertText("productPrice", "$24.00");
        tap("addToCart");
        assertBadge("Cart, 2 items");

        tap("tab_cart");

        assertText("lineTotal_tee_XXL", "$26.00");
        assertText("lineTotal_tee_M", "$24.00");
        assertText("sumTotal", "$50.00");

        // The badge counts units, not lines
        tap("linePlus_tee_M");
        assertText("sumTotal", "$74.00");
        assertBadge("Cart, 3 items");
    }

    @Test
    void quantityCanBeChangedAndRemovalIsConfirmed() {
        tap("product_tee");
        tap("size_M");
        tap("addToCart");
        tap("tab_cart");

        tap("linePlus_tee_M");
        assertText("lineQty_tee_M", "2");
        assertText("sumTotal", "$48.00");

        tap("lineMinus_tee_M");
        assertText("lineQty_tee_M", "1");
        assertText("sumTotal", "$24.00");

        // Minus at quantity 1 asks first; Cancel keeps the line
        tap("lineMinus_tee_M");
        wait.until(ExpectedConditions.visibilityOfElementLocated(
                AppiumBy.androidUIAutomator("new UiSelector().text(\"Remove Logo Tee (M)?\")")));
        tap("removeCancel");
        assertText("lineQty_tee_M", "1");

        tap("lineMinus_tee_M");
        tap("removeConfirm");

        assertText("emptyCart", "Your cart is empty");
        assertText("sumTotal", "$0.00");
        assertBadge("Cart, 0 items");
    }

    // Compose test tags appear as resource IDs without a package prefix
    private static By tag(String id) {
        return AppiumBy.androidUIAutomator("new UiSelector().resourceId(\"" + id + "\")");
    }

    private WebElement find(String id) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(tag(id)));
    }

    private void tap(String id) {
        wait.until(ExpectedConditions.elementToBeClickable(tag(id))).click();
    }

    private void assertText(String id, String expected) {
        wait.until(ExpectedConditions.textToBe(tag(id), expected));
    }

    private void assertBadge(String description) {
        wait.until(ExpectedConditions.presenceOfElementLocated(AppiumBy.accessibilityId(description)));
    }
}
