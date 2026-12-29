package course.pages;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import java.util.Map;

public class HomePage extends Page {

    public HomePage(AndroidDriver phone) {
        super(phone, AppiumBy.accessibilityId("Login Demo"));
    }

    public LoginPage login() {
        open("Login Demo");
        return new LoginPage(phone);
    }

    public TablePage table() {
        open("Table Demo");
        return new TablePage(phone);
    }

    public FormPage form() {
        open("Form Demo");
        return new FormPage(phone);
    }

    private void open(String name) {
        phone.executeScript("mobile: scroll", Map.of("strategy", "accessibility id", "selector", name, "direction", "down"));
        phone.findElement(AppiumBy.accessibilityId(name)).click();
    }
}
