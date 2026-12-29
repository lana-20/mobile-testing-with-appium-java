package course;

import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.options.UiAutomator2Options;
import java.net.URI;
import org.junit.jupiter.api.Test;

/** Four starts that fail on purpose, for Lecture 2.8. */
class BrokenTest {
    static final String SERVER = System.getenv().getOrDefault("APPIUM_URL", "http://127.0.0.1:4723");

    static UiAutomator2Options app(String name) {
        return new UiAutomator2Options().setAppPackage(name).setAppActivity(".MainActivity");
    }

    static void start(int number, String server, UiAutomator2Options options) throws Exception {
        try {
            new AndroidDriver(URI.create(server).toURL(), options).quit();
            System.out.println("START " + number + ": it worked");
        } catch (Exception e) {
            System.out.println("START " + number + ": " + e.getMessage().lines().findFirst().orElse(""));
            if (e.getCause() != null) {
                System.out.println("  cause: " + e.getCause());
            }
        }
    }

    @Test
    void one() throws Exception {
        start(1, "http://127.0.0.1:4799", app("dev.mobium.mobiumapp"));
    }

    @Test
    void two() throws Exception {
        start(2, SERVER, app("dev.mobium.mobiumapp").setAutomationName("Espresso"));
    }

    @Test
    void three() throws Exception {
        start(3, SERVER, app("dev.mobium.mobiumapp").setUdid("emulator-5999"));
    }

    @Test
    void four() throws Exception {
        start(4, SERVER, app("dev.mobium.mobiumap"));
    }
}
