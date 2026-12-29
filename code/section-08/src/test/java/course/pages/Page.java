package course.pages;

import static org.openqa.selenium.support.ui.ExpectedConditions.textToBePresentInElementLocated;
import static org.openqa.selenium.support.ui.ExpectedConditions.visibilityOfElementLocated;

import io.appium.java_client.android.AndroidDriver;
import java.time.Duration;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.WebDriverWait;

abstract class Page {
    final AndroidDriver phone;

    Page(AndroidDriver phone, By marker) {
        this.phone = phone;
        waitFor(marker);
    }

    WebElement waitFor(By target) {
        return waiting().until(visibilityOfElementLocated(target));
    }

    String textOnceItSays(By target, String expected) {
        waiting().until(textToBePresentInElementLocated(target, expected));
        return phone.findElement(target).getText();
    }

    private WebDriverWait waiting() {
        return new WebDriverWait(phone, Duration.ofSeconds(10));
    }
}
