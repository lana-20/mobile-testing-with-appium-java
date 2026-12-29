package course;

import static org.junit.jupiter.api.Assertions.assertEquals;

import io.appium.java_client.AppiumBy;
import org.junit.jupiter.api.Test;

class FindingTest extends PhoneTest {

    @Test
    void seeWhatAppiumSees() {
        openDemo("Login Demo");
        waitFor(AppiumBy.id("username"));
        phone.getPageSource().lines()
                .filter(line -> line.contains("\"username\"") || line.contains("Log In"))
                .forEach(line -> System.out.println("SOURCE " + line.strip()));
    }

    @Test
    void idWithAndWithoutTheAppName() {
        openDemo("Login Demo");
        waitFor(AppiumBy.id("username"));
        phone.setSetting("disableIdLocatorAutocompletion", false);
        System.out.println("usual setting: " + phone.findElements(AppiumBy.id("username")).size());
        phone.setSetting("disableIdLocatorAutocompletion", true);
        System.out.println("setting turned on: " + phone.findElements(AppiumBy.id("username")).size());
    }

    @Test
    void twoThingsMatch() {
        openDemo("Login Demo");
        waitFor(AppiumBy.id("username"));
        var words = AppiumBy.xpath("//*[contains(@text, 'Log ')]");
        System.out.println("matches: " + phone.findElements(words).size());
        System.out.println("findElement took: " + phone.findElement(words).getText());
        System.out.println("loginBtn matches: " + phone.findElements(AppiumBy.id("loginBtn")).size());
    }

    @Test
    void theButtonInThisRow() {
        openDemo("Table Demo");
        waitFor(AppiumBy.id("table"));
        System.out.println("rowDelete matches: " + phone.findElements(AppiumBy.id("rowDelete")).size());
        phone.findElement(AppiumBy.xpath("//*[@text='Item 3']/..//*[@resource-id='rowDelete']")).click();
        waitForText("tableOutcome", "Delete");
        System.out.println("asked for Item 3, got " + phone.findElement(AppiumBy.id("tableOutcome")).getText());

        phone.findElement(AppiumBy.xpath("//*[@text='Item 3']/following-sibling::*[@resource-id='rowDelete'][1]")).click();
        waitForText("tableOutcome", "Item 3");
        assertEquals("Delete: Item 3", phone.findElement(AppiumBy.id("tableOutcome")).getText());
    }

    @Test
    void notOnTheScreenYet() {
        waitFor(AppiumBy.accessibilityId("Login Demo"));
        System.out.println("Table Demo before: " + phone.findElements(AppiumBy.accessibilityId("Table Demo")).size());
        openDemo("Table Demo");
        waitFor(AppiumBy.id("table"));
        System.out.println("The table is open");
    }

    @Test
    void yourTurn() {
        logIn("mobium", "hunter2");
        waitFor(AppiumBy.id("logoutBtn")).click();
        waitFor(AppiumBy.id("username"));
        phone.navigate().back();
        openDemo("Table Demo");
        waitFor(AppiumBy.xpath("//*[@text='Item 5']/following-sibling::*[@resource-id='rowDelete'][1]")).click();
        waitForText("tableOutcome", "Delete: Item 5");
    }
}
