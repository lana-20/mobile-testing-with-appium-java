package course;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.openqa.selenium.By;

@ExtendWith(PictureOnFailure.class)
class PictureTest extends PhoneTest {

    @Test
    void failsOnPurpose() {
        logIn("mobium", "wrongpass");
        assertEquals("Welcome, mobium!", waitFor(By.id("loginError")).getText());
    }
}
