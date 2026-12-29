package course;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import io.appium.java_client.AppiumBy;
import org.junit.jupiter.api.Test;

class LimitTest extends ShopTest {

    @Test
    void tenMugsAtMost() {
        waitFor(AppiumBy.id("product_mug")).click();
        for (int mugs = 1; mugs < 10; mugs++) {
            waitFor(AppiumBy.id("qtyPlus")).click();
        }
        assertEquals("10", waitFor(AppiumBy.id("qtyValue")).getText());
        assertFalse(phone.findElement(AppiumBy.id("qtyPlus")).isEnabled(), "Plus still works at 10");
    }
}
