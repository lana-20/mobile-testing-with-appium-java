package course;

import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class CantFailTest extends PhoneTest {

    @Test
    void logIn() {
        logIn("mobium", "wrongpass");
        assertTrue(phone.getPageSource().contains("mobium"));
    }
}
