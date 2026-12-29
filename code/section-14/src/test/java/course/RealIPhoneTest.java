package course;

import static org.junit.jupiter.api.Assertions.assertEquals;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.ios.IOSDriver;
import io.appium.java_client.ios.options.XCUITestOptions;
import io.appium.java_client.ios.options.wda.XcodeCertificate;
import java.net.URI;
import java.time.Duration;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;

// Use a test phone, never your own. Its ID and your team ID stay in variables, out of the code.
@EnabledIfEnvironmentVariable(named = "IPHONE_ID", matches = ".+")
class RealIPhoneTest {

    @Test
    void sixTimesSeven() throws Exception {
        var options = new XCUITestOptions()
                .setUdid(System.getenv("IPHONE_ID"))
                .setBundleId("com.apple.calculator")
                .setXcodeCertificate(new XcodeCertificate(System.getenv("TEAM_ID")))
                .setUpdatedWdaBundleId(System.getenv("HELPER_ID"))
                .setAllowProvisioningDeviceRegistration(true)
                .setWdaLaunchTimeout(Duration.ofMinutes(4));
        var server = System.getenv().getOrDefault("APPIUM_URL", "http://127.0.0.1:4723");
        var phone = new IOSDriver(URI.create(server).toURL(), options);
        try {
            phone.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
            for (var key : new String[] {"AllClear", "Six", "Multiply", "Seven", "Equals"}) {
                phone.findElement(AppiumBy.accessibilityId(key)).click();
            }
            var answer = phone.findElement(AppiumBy.iOSNsPredicateString("type == 'XCUIElementTypeStaticText' AND name == 'Edit field'"));
            assertEquals("42", answer.getText().replaceAll("\\D", ""));
            System.out.println("The iPhone says " + answer.getText());
        } finally {
            phone.quit();
        }
    }
}
