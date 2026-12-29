package course;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.appium.java_client.AppiumBy;
import java.time.Duration;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

class CartTest extends ShopTest {

    @Test
    void addingAMugPutsOneInTheCart() {
        addMugAndOpenCart();

        expect("lineQty_mug", "1");
        expect("lineTotal_mug", "$16.00");
        expect("sumTotal", "$16.00");
    }

    @Test
    void changingTheQuantityUpdatesTotalsAndBadge() {
        addMugAndOpenCart();

        waitFor(AppiumBy.id("linePlus_mug")).click();
        expect("lineQty_mug", "2");
        waitFor(AppiumBy.id("linePlus_mug")).click();
        expect("lineQty_mug", "3");
        expect("lineTotal_mug", "$48.00");
        expect("sumTotal", "$48.00");
        waitFor(AppiumBy.accessibilityId("Cart, 3 items"));

        waitFor(AppiumBy.id("lineMinus_mug")).click();
        expect("lineQty_mug", "2");
        expect("lineTotal_mug", "$32.00");
        expect("sumTotal", "$32.00");
        waitFor(AppiumBy.accessibilityId("Cart, 2 items"));
    }

    @Test
    void removingTheMugAsksFirstThenEmptiesTheCart() {
        addMugAndOpenCart();

        waitFor(AppiumBy.id("lineMinus_mug")).click();
        waitFor(AppiumBy.id("removeCancel")).click();
        expect("lineQty_mug", "1");

        waitFor(AppiumBy.id("lineMinus_mug")).click();
        waitFor(AppiumBy.id("removeConfirm")).click();

        expect("emptyCart", "Your cart is empty");
        expect("sumTotal", "$0.00");
        waitFor(AppiumBy.accessibilityId("Cart, 0 items"));
        assertTrue(phone.findElements(AppiumBy.id("line_mug")).isEmpty());
        assertFalse(waitFor(AppiumBy.id("checkoutBtn")).isEnabled());
    }

    private void addMugAndOpenCart() {
        waitFor(AppiumBy.id("product_mug")).click();
        waitFor(AppiumBy.id("addToCart")).click();
        waitFor(AppiumBy.accessibilityId("Cart, 1 item"));
        waitFor(AppiumBy.id("tab_cart")).click();
    }

    private void expect(String id, String text) {
        new WebDriverWait(phone, Duration.ofSeconds(10))
                .until(ExpectedConditions.textToBe(AppiumBy.id(id), text));
    }
}
