package course;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.TreeSet;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.InvalidArgumentException;

class WebTest extends PhoneTest {
    static final String PAGE = "WEBVIEW_" + APP;

    @Test
    void stepInAndOut() {
        openDemo("WebViews");
        waitFor(By.id("webviewBtn")).click();
        waitFor(By.id("webview"));
        waiting().until(p -> phone.getContextHandles().contains(PAGE));
        System.out.println("contexts: " + phone.getContextHandles());
        phone.context(PAGE);
        System.out.println("link: " + phone.findElement(By.cssSelector("a")).getText());
        System.out.println("app's back button, from inside: " + phone.findElements(By.cssSelector("#backBtn")).size());
        System.out.println("By.id in a page: " + assertThrows(InvalidArgumentException.class,
                () -> phone.findElement(By.id("backBtn"))).getMessage().lines().findFirst().orElse(""));
        phone.context("NATIVE_APP");
        System.out.println("app's back button, from outside: " + phone.findElements(By.id("backBtn")).size());
    }

    @Test
    void fillInAWebForm() {
        openDemo("WebViews");
        waitFor(By.id("webformBtn")).click();
        waitFor(By.id("formWebview"));
        waiting().until(p -> phone.getContextHandles().contains(PAGE));
        phone.context(PAGE);
        try {
            phone.findElement(By.cssSelector("[data-testid=fText]")).sendKeys("hello web");
            phone.findElement(By.cssSelector("[data-testid=fCheck]")).click();
            assertEquals("hello web", phone.executeScript("return formState().text"));
            assertEquals(true, phone.executeScript("return formState().checked"));
        } finally {
            phone.context("NATIVE_APP");
        }
        phone.findElement(By.id("backBtn")).click();
        waitFor(By.id("webformBtn"));
    }

    @Test
    void twoPages() {
        openDemo("WebViews");
        waitFor(By.id("dualBtn")).click();
        waitFor(By.id("webviewBottom"));
        waiting().until(p -> phone.getContextHandles().contains(PAGE));
        System.out.println("contexts: " + phone.getContextHandles());
        phone.context(PAGE);
        waiting().until(p -> phone.getWindowHandles().size() == 2);
        var titles = new TreeSet<String>();
        for (var page : phone.getWindowHandles()) {
            phone.switchTo().window(page);
            titles.add(phone.findElement(By.cssSelector("h1")).getText());
        }
        System.out.println("pages: " + titles);
        phone.context("NATIVE_APP");
    }
}
