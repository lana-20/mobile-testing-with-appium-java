package course;

import static org.junit.jupiter.api.Assertions.assertEquals;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.options.UiAutomator2Options;
import io.appium.java_client.service.local.AppiumDriverLocalService;
import io.appium.java_client.service.local.AppiumServiceBuilder;
import java.io.File;
import java.time.Duration;
import java.util.Base64;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.OutputType;

class OwnServerTest {
    static AppiumDriverLocalService server;

    @BeforeAll
    static void startServer() {
        var builder = new AppiumServiceBuilder()
                .withIPAddress("127.0.0.1")
                .usingAnyFreePort()
                .withArgument(() -> "--use-plugins", "images")
                .withLogFile(new File("target/appium.log"));
        if (System.getenv("APPIUM_JS") != null) {
            builder.withAppiumJS(new File(System.getenv("APPIUM_JS")));
        }
        server = builder.build();
        server.start();
        System.out.println("server running: " + server.isRunning());
    }

    @AfterAll
    static void stopServer() {
        server.stop();
        System.out.println("server running: " + server.isRunning());
    }

    @Test
    void findItByItsLooks() {
        var options = new UiAutomator2Options()
                .setAppPackage("dev.mobium.mobiumapp")
                .setAppActivity(".MainActivity")
                .setUdid(System.getenv().getOrDefault("PHONE_NAME", "emulator-5554"))
                .amend("appium:adbPort", Integer.parseInt(System.getenv().getOrDefault("ADB_PORT", "5037")));
        var phone = new AndroidDriver(server.getUrl(), options);
        try {
            phone.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
            var button = phone.findElement(AppiumBy.accessibilityId("Login Demo"));
            var picture = Base64.getEncoder().encodeToString(button.getScreenshotAs(OutputType.BYTES));

            var found = phone.findElement(AppiumBy.image(picture));
            System.out.println("real: " + button.getRect().getPoint() + ", by picture: " + found.getRect().getPoint());
            found.click();

            phone.setSetting("disableIdLocatorAutocompletion", true);
            assertEquals(1, phone.findElements(By.id("username")).size());
        } finally {
            phone.quit();
        }
    }
}
