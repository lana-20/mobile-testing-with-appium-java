package course.pages;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.pagefactory.AndroidFindBy;
import io.appium.java_client.pagefactory.AppiumFieldDecorator;
import io.appium.java_client.support.PageFactory;
import org.openqa.selenium.WebElement;

public class FormPage extends Page {

    @AndroidFindBy(uiAutomator = "new UiSelector().resourceId(\"notifyCheck\")")
    private WebElement emailMe;

    @AndroidFindBy(uiAutomator = "new UiSelector().resourceId(\"darkSwitch\")")
    private WebElement darkMode;

    public FormPage(AndroidDriver phone) {
        super(phone, AppiumBy.id("formState"));
        PageFactory.initElements(new AppiumFieldDecorator(phone), this);
    }

    public FormPage turnOnEmail() {
        turnOn(emailMe);
        return this;
    }

    public FormPage turnOnDarkMode() {
        turnOn(darkMode);
        return this;
    }

    public FormPage choosePlan(String plan) {
        phone.findElement(AppiumBy.id("plan" + plan)).click();
        return this;
    }

    public String state(String expected) {
        return textOnceItSays(AppiumBy.id("formState"), expected);
    }

    private static void turnOn(WebElement box) {
        if (!"true".equals(box.getAttribute("checked"))) {
            box.click();
        }
    }
}
