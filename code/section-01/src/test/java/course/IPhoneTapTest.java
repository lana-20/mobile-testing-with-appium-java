package course;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.ios.IOSDriver;
import io.appium.java_client.ios.options.XCUITestOptions;
import java.net.URI;
import java.time.Duration;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledOnOs;
import org.junit.jupiter.api.condition.OS;

@EnabledOnOs(OS.MAC)
class IPhoneTapTest {

    @Test
    void openLoginDemo() throws Exception {
        var options = new XCUITestOptions()
                .setDeviceName("iPhone 17 Pro")
                .setPlatformVersion("26.5")
                .setBundleId("dev.mobium.mobiumapp");
        var server = System.getenv().getOrDefault("APPIUM_URL", "http://127.0.0.1:4723");
        var phone = new IOSDriver(URI.create(server).toURL(), options);
        try {
            phone.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
            phone.findElement(AppiumBy.iOSNsPredicateString("label == 'Login Demo'")).click();
            phone.findElement(AppiumBy.iOSNsPredicateString("label == 'Log In'"));
            System.out.println("The login screen is open");
        } finally {
            phone.quit();
        }
    }
}
