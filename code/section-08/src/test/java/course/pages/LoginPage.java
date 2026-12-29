package course.pages;

import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;

public class LoginPage extends Page {
    private static final By USERNAME = By.id("username");
    private static final By PASSWORD = By.id("password");
    private static final By LOG_IN = By.id("loginBtn");
    private static final By ERROR = By.id("loginError");

    public LoginPage(AndroidDriver phone) {
        super(phone, USERNAME);
    }

    public WelcomePage logIn(String username, String password) {
        submit(username, password);
        return new WelcomePage(phone);
    }

    public LoginPage submit(String username, String password) {
        phone.findElement(USERNAME).sendKeys(username);
        phone.findElement(PASSWORD).sendKeys(password);
        phone.findElement(LOG_IN).click();
        return this;
    }

    public String error() {
        return waitFor(ERROR).getText();
    }
}
