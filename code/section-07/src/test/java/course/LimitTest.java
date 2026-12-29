package course;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;

class LimitTest extends ShopTest {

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
