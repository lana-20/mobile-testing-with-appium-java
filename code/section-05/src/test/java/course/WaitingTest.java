package course;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.Duration;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.NoSuchElementException;

class WaitingTest extends PhoneTest {

    @Test
    void typeTwice() {
        openDemo("Login Demo");
        var box = waitFor(By.id("username"));
        box.sendKeys("mob");
        box.sendKeys("ium");
        System.out.println("typed twice: " + box.getText());
        box.clear();
        box.sendKeys("ladybug");
        System.out.println("cleared first: " + box.getText());
        System.out.println("keyboard showing: " + phone.isKeyboardShown());
    }

    @Test
    void tickIt() {
        openDemo("Form Demo");
        for (int i = 0; i < 2; i++) {
            var box = waitFor(By.id("notifyCheck"));
            if (!"true".equals(box.getAttribute("checked"))) {
                box.click();
            }
            waitForText("formState", "notify=true");
            System.out.println(phone.findElement(By.id("formState")).getText());
        }
    }

    @Test
    void tooSoon() {
        logIn("mobium", "hunter2");
        try {
            phone.findElement(By.id("welcomeText"));
            System.out.println("too soon: found");
        } catch (NoSuchElementException e) {
            System.out.println("too soon: " + e.getMessage().lines().findFirst().orElse(""));
        }
        long start = System.currentTimeMillis();
        waitFor(By.id("welcomeText"));
        System.out.println("waited: " + (System.currentTimeMillis() - start) + " ms");
    }

    @Test
    void aMovingButton() {
        openDemo("Motion Demo");
        waitFor(By.id("ignoringReplay")).click();
        phone.findElement(By.id("ignoringTarget")).click();
        System.out.println("moving: " + phone.findElement(By.id("ignoringResult")).getText());
        phone.findElement(By.id("ignoringReplay")).click();
        var place = new Object() { org.openqa.selenium.Rectangle last; };
        waiting().pollingEvery(Duration.ofMillis(300)).until(p -> {
            var now = p.findElement(By.id("ignoringTarget")).getRect();
            var still = now.equals(place.last);
            place.last = now;
            return still;
        });
        phone.findElement(By.id("ignoringTarget")).click();
        System.out.println("still: " + phone.findElement(By.id("ignoringResult")).getText());
    }

    @Test
    void somethingInTheWay() {
        openDemo("Obstruction Demo");
        waitFor(By.id("fullTarget")).click();
        System.out.println("covered: " + phone.findElement(By.id("obstructionOutcome")).getText());
    }

    @Test
    void goneStale() {
        openDemo("Busy Demo");
        var row = waitFor(By.id("busyRowA"));
        phone.findElement(By.id("busyRefresh")).click();
        waiting().until(p -> !p.findElements(By.id("busyRowA")).isEmpty() && p.findElements(By.id("busySpinner")).isEmpty()
                && p.getPageSource().contains("generation 2"));
        try {
            row.click();
            System.out.println("old row: clicked, " + phone.findElement(By.id("busyOutcome")).getText());
        } catch (StaleElementReferenceException e) {
            System.out.println("old row: StaleElementReferenceException");
        }
        phone.findElement(By.id("busyRowA")).click();
        System.out.println("found again: " + phone.findElement(By.id("busyOutcome")).getText());
    }

    @Test
    void yourTurn() {
        openDemo("Form Demo");
        waitFor(By.id("notifyCheck")).click();
        phone.findElement(By.id("planTeam")).click();
        phone.findElement(By.id("darkSwitch")).click();
        waitForText("formState", "theme=dark");
        assertEquals("notify=true terms=false plan=team theme=dark", phone.findElement(By.id("formState")).getText());
        var locked = phone.findElement(By.id("readOnlyField"));
        System.out.println("can you use the locked box? " + locked.isEnabled());
    }
}
