package course.pages;

import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;

public class TablePage extends Page {

    public TablePage(AndroidDriver phone) {
        super(phone, By.id("table"));
    }

    public Row row(String item) {
        return new Row(item);
    }

    public String outcome(String expected) {
        return textOnceItSays(By.id("tableOutcome"), expected);
    }

    public class Row {
        private final String item;

        private Row(String item) {
            this.item = item;
        }

        public void delete() {
            press("rowDelete");
        }

        public void more() {
            press("rowMore");
        }

        private void press(String button) {
            phone.findElement(By.xpath("//*[@text='" + item + "']/following-sibling::*[@resource-id='" + button + "'][1]")).click();
        }
    }
}
