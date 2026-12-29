package course.pages;

import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;

public class WelcomePage extends Page {
    private static final By GREETING = By.id("welcomeText");

    public WelcomePage(AndroidDriver phone) {
        super(phone, GREETING);
    }

    public String greeting() {
        return phone.findElement(GREETING).getText();
    }

    public LoginPage logOut() {
        phone.findElement(By.id("logoutBtn")).click();
        return new LoginPage(phone);
    }
}
