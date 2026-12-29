package course;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;

class LimitTest extends PhoneTest {
    static final String SHOP = "dev.mobium.shop";

    @BeforeEach
    void openShop() {
        openLink("mobiumshop://bugs?off=all");
        if (System.getenv("BUG") != null) {
            openLink("mobiumshop://bugs?on=" + System.getenv("BUG"));
        }
        openLink("mobiumshop://reset");
        waitFor(By.id("catalogList"));
    }

    void openLink(String url) {
        phone.executeScript("mobile: deepLink", Map.of("url", url, "package", SHOP));
    }


    @Test
    void tenMugsAtMost() {
        waitFor(By.id("product_mug")).click();
        for (int mugs = 1; mugs < 10; mugs++) {
            waitFor(By.id("qtyPlus")).click();
        }
        assertEquals("10", waitFor(By.id("qtyValue")).getText());
        assertFalse(phone.findElement(By.id("qtyPlus")).isEnabled(), "Plus still works at 10");
    }
}
