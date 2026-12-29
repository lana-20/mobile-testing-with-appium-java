package course;

import static org.junit.jupiter.api.Assertions.assertEquals;

import io.appium.java_client.AppiumBy;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(PictureOnFailure.class)
class PictureTest extends PhoneTest {

    @Test
    void failsOnPurpose() {
        logIn("mobium", "wrongpass");
        assertEquals("Welcome, mobium!", waitFor(AppiumBy.id("loginError")).getText());
    }
}
