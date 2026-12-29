package course;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import io.appium.java_client.AppiumBy;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class LimitTest extends PhoneTest {
    static final String SHOP = "dev.mobium.shop";

    @BeforeEach
    void openShop() {
        openLink("mobiumshop://bugs?off=all");
        if (System.getenv("BUG") != null) {
            openLink("mobiumshop://bugs?on=" + System.getenv("BUG"));
        }
        openLink("mobiumshop://reset");
        waitFor(AppiumBy.id("catalogList"));
    }

    void openLink(String url) {
        phone.executeScript("mobile: deepLink", Map.of("url", url, "package", SHOP));
    }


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
