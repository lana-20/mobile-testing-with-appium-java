package course.pages;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;

public class WelcomePage extends Page {
    private static final By GREETING = AppiumBy.id("welcomeText");

    public WelcomePage(AndroidDriver phone) {
        super(phone, GREETING);
    }

    public String greeting() {
        return phone.findElement(GREETING).getText();
    }

    public LoginPage logOut() {
        phone.findElement(AppiumBy.id("logoutBtn")).click();
        return new LoginPage(phone);
    }
}
