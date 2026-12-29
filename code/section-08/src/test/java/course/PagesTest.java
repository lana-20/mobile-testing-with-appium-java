package course;

import static org.junit.jupiter.api.Assertions.assertEquals;

import course.pages.HomePage;
import org.junit.jupiter.api.Test;

class PagesTest extends PhoneTest {

    @Test
    void logInAndOut() {
        var welcome = new HomePage(phone).login().logIn("mobium", "hunter2");
        assertEquals("Welcome, mobium!", welcome.greeting());
        welcome.logOut();
    }

    @Test
    void wrongPassword() {
        var login = new HomePage(phone).login().submit("mobium", "wrongpass");
        assertEquals("Incorrect username or password.", login.error());
    }

    @Test
    void deleteOneRow() {
        var table = new HomePage(phone).table();
        table.row("Item 3").delete();
        assertEquals("Delete: Item 3", table.outcome("Item 3"));
    }

    @Test
    void fillInTheForm() {
        var form = new HomePage(phone).form().turnOnEmail().choosePlan("Team").turnOnDarkMode();
        assertEquals("notify=true terms=false plan=team theme=dark", form.state("theme=dark"));
    }
}
