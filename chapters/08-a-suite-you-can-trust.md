# 8. A suite you can trust

Tests that work can still be hard to live with. In this chapter you'll give each screen its own class, find tests that lean on each other, and measure a flaky test before you fix it.

The code for this section is in [`code/section-08`](../code/section-08).

## The same name in nine places

You have three tests, then ten, then forty. One morning, a developer renames the login button. If you copied the login steps into every test, you have to change every test. Miss one, and you'll find out tonight.

A shared method called `logIn` fixes a bit of this. But it lives in `PhoneTest`, next to the driver, the waits and the scrolling. Add the table, the form and the inbox, and that class turns into a drawer full of cables.

So sort them. Everything about the login screen goes in one place, and everything about the table in another. When a screen changes, you'll know which file to open.

## One class per screen

A class that stands for one screen is called a **page object**. This is the login screen:

<!-- code: code/section-08/src/test/java/course/pages/LoginPage.java -->
```java
package course.pages;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;

public class LoginPage extends Page {
    private static final By USERNAME = AppiumBy.id("username");
    private static final By PASSWORD = AppiumBy.id("password");
    private static final By LOG_IN = AppiumBy.id("loginBtn");
    private static final By ERROR = AppiumBy.id("loginError");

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
```

At the top are the names. Each one is written once. They're private, so no test can reach in and use them.

Below that is what a person can do here. Look at what `logIn` gives back: the next screen. After you log in, you're on the welcome page, so that's what you get.

Now read the tests that use the pages:

<!-- code: code/section-08/src/test/java/course/PagesTest.java -->
```java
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
```

You could read the first test to somebody who's never seen Java. There isn't a single ID in it.

### Every page waits for itself

All the pages extend one small class, `Page`. Its constructor waits for one thing that belongs to that screen:

<!-- part: code/section-08/src/test/java/course/pages/Page.java -->
```java
Page(AndroidDriver phone, By marker) {
    this.phone = phone;
    waitFor(marker);
}
```

So if you have a page, you're really on it. That takes care of most of your waiting.

Start Appium and the emulator, and run them:

```bash
./mvnw test -Dtest=PagesTest
```

```
[INFO] Tests run: 4, Failures: 0, Errors: 0, Skipped: 0
```

## Fields that find themselves

You'll see another style in a lot of Appium projects, so you should be able to read it:

<!-- part: code/section-08/src/test/java/course/pages/FormPage.java -->
```java
@AndroidFindBy(uiAutomator = "new UiSelector().resourceId(\"notifyCheck\")")
private WebElement emailMe;
```

It's a field with a note on it. The note says how to find it. One line in the constructor brings all of them to life:

<!-- part: code/section-08/src/test/java/course/pages/FormPage.java -->
```java
PageFactory.initElements(new AppiumFieldDecorator(phone), this);
```

That line doesn't look for anything yet. The search happens each time you touch the field, so the stale element from [chapter 5](05-doing-and-waiting.md) is much less of a worry.

| Good | Not so good |
|---|---|
| One class can serve two phones. Put a second note on the field for the iPhone, and it picks the right one | The names look like elements, and they aren't |
| Stale elements are less of a worry | When something isn't found, the error comes from a line that only says click |
| | It's more to explain to the next person |

This course uses plain `AppiumBy`. Pick one style per project. A mix is the only wrong answer.

## A row is an object too

Remember the long line that finds the Delete button after Item 3? You don't want that in ten tests. You'd rather say this:

<!-- part: code/section-08/src/test/java/course/PagesTest.java -->
```java
table.row("Item 3").delete();
```

So make that true. A row only needs to know its own name. When you press something, it works out where it is:

<!-- part: code/section-08/src/test/java/course/pages/TablePage.java -->
```java
public class Row {
    private final String item;

    private Row(String item) {
        this.item = item;
    }

    public void delete() {
        press("rowDelete");
    }

    public void more() {
        press("rowMore");
    }

    private void press(String button) {
        phone.findElement(AppiumBy.xpath("//*[@text='" + item + "']/following-sibling::*[@resource-id='" + button + "'][1]")).click();
    }
}
```

It's the same ugly line. But now it's in one place, with a door in front of it. `delete` and `more` both use it.

Write it in that order: first the line you wish you could write, in the test, and then the class that makes it work. If you start with the class, you end up with methods nobody asked for.

Anything that repeats can be done like this: cards in a shop, messages in an inbox, whatever your app has thirty of.

## In the page, or in the test?

| | Where |
|---|---|
| Names, such as `AppiumBy.id("username")` | Page |
| Waiting | Page |
| What a person can do on the screen | Page |
| What should be true | Test |
| Usernames, passwords and other data | Test |
| A trip through several screens | A helper with a good name |

**The page knows how. The test knows what, and why.**

A check is an opinion about how the app should behave, and opinions belong in tests. Another test might expect something else from the very same page.

A method that logs in, deletes three items and logs out isn't a page, because it visits three of them. It isn't a check, either. If several tests need it, make a helper.

And don't build pages you don't need yet. A page with two methods is fine. Let it grow when a test asks for something.

## Tests that lean on each other

Before each session, Appium empties your app: no login, no drafts, nothing saved. That takes time, so many projects switch it off. `LeaningTest` does:

<!-- part: code/section-08/src/test/java/course/LeaningTest.java -->
```java
return super.options().setNoReset(true).amend("appium:forceAppLaunch", true);
```

| Setting | What Appium does |
|---|---|
| Nothing | Empties the app before each session |
| `setNoReset(true)` | Keeps what's in the app, and leaves it open where it was |
| `setNoReset(true)` and `appium:forceAppLaunch` | Keeps what's in the app, and starts it again |

Each of the two tests in `LeaningTest` presses save once. The first expects one thing stored, and the second expects two. This class keeps what's in the app, so empty it yourself, then run both:

```bash
adb shell pm clear dev.mobium.mobiumapp
./mvnw test -Dtest=LeaningTest
```

```
[INFO] Tests run: 2, Failures: 0, Errors: 0, Skipped: 0
```

Both green. Now empty the app again, and run only the second:

```bash
adb shell pm clear dev.mobium.mobiumapp
./mvnw test -Dtest=LeaningTest#secondSave
```

```
[ERROR] Tests run: 1, Failures: 0, Errors: 1, Skipped: 0
```

It fails, and the app is fine. The second test was leaning on the first, like two friends on the way home from a party. One day you run just one, or you run them on two phones, and down they go.

`StandingTest` leaves that setting out. Each test starts from nothing and does its own saving, so the order doesn't matter:

<!-- code: code/section-08/src/test/java/course/StandingTest.java -->
```java
package course;

import io.appium.java_client.AppiumBy;
import org.junit.jupiter.api.Test;

class StandingTest extends PhoneTest {

    @Test
    void oneSave() {
        openDemo("Storage Demo");
        waitFor(AppiumBy.id("saveOneMoreBtn")).click();
        waitForText("storedCount", "stored: 1");
    }

    @Test
    void twoSaves() {
        openDemo("Storage Demo");
        waitFor(AppiumBy.id("saveOneMoreBtn")).click();
        phone.findElement(AppiumBy.id("saveOneMoreBtn")).click();
        waitForText("storedCount", "stored: 2");
    }
}
```

```bash
./mvnw test -Dtest=StandingTest
```

```
[INFO] Tests run: 2, Failures: 0, Errors: 0, Skipped: 0
```

There are good reasons for `noReset`, such as a login that takes a minute. If you use it, run each test alone once in a while. That's how you find the ones that lean.

## Flaky, or broken?

A test that passes sometimes is called **flaky**. Before you do anything about it, find out how flaky. This one presses refresh, sleeps for a bit, and looks for the new rows, six times:

<!-- code: code/section-08/src/test/java/course/FlakyTest.java -->
```java
package course;

import static org.junit.jupiter.api.Assertions.assertTrue;

import io.appium.java_client.AppiumBy;
import org.junit.jupiter.api.RepeatedTest;

class FlakyTest extends PhoneTest {

    @RepeatedTest(6)
    void newRowsArrive() throws Exception {
        openDemo("Busy Demo");
        waitFor(AppiumBy.id("busyRefresh")).click();
        Thread.sleep(700);
        assertTrue(phone.getPageSource().contains("generation 2"));
    }
}
```

```bash
./mvnw test -Dtest=FlakyTest
```

```
[ERROR] Tests run: 6, Failures: 1, Errors: 0, Skipped: 0
```

Five passed and one didn't. Same code, same phone, same app. One run on its own would probably have been green. Yours may be all green, or fail more often. That's what flaky means.

The cause is the sleep. Most of the time, 700 milliseconds is enough. Once, it wasn't. So take out the sleep, and wait for the thing itself:

<!-- code: code/section-08/src/test/java/course/SteadyTest.java -->
```java
package course;

import io.appium.java_client.AppiumBy;
import org.junit.jupiter.api.RepeatedTest;

class SteadyTest extends PhoneTest {

    @RepeatedTest(6)
    void newRowsArrive() {
        openDemo("Busy Demo");
        waitFor(AppiumBy.id("busyRefresh")).click();
        waitFor(AppiumBy.xpath("//*[contains(@text, 'generation 2')]"));
    }
}
```

```bash
./mvnw test -Dtest=SteadyTest
```

```
[INFO] Tests run: 6, Failures: 0, Errors: 0, Skipped: 0
```

### Is it fixed?

Six greens aren't a promise. For a test that fails once in 20, six greens in a row happen about 7 times out of 10. So measure before and after with the same number of runs, and make the number bigger when it matters.

Some tools run a failed test again, and call it green if the second try works. Be careful with those. Sometimes the app is what's flaky, and your users don't get a second try.

## Exercise

Build a page object from the test down. Make this work for the Form Demo:

<!-- part: code/section-08/src/test/java/course/PagesTest.java -->
```java
var form = new HomePage(phone).form().turnOnEmail().choosePlan("Team").turnOnDarkMode();
```

Write `FormPage` yourself, with four methods: one that switches on Email me, one that picks a plan, one for dark mode, and one that tells you the line at the bottom.

1. "Turn on" should mean on, even if it was on already.
2. Nothing in the page should check anything.
3. How do the dots work? What does each method have to give back, so that you can keep going?

When it's green, break it, and see if the message tells you which part went wrong.

One answer is in [`FormPage.java`](../code/section-08/src/test/java/course/pages/FormPage.java). Don't open it, or the notes below, before you've tried.

<details>
<summary>Show the notes</summary>

**The dots.** What a method gives back depends on where you end up:

| You end up on | Return |
|---|---|
| the same screen | `this` |
| another screen | the new page |

<!-- part: code/section-08/src/test/java/course/pages/FormPage.java -->
```java
public FormPage turnOnEmail() {
    turnOn(emailMe);
    return this;
}
```

**Turning something on.** Look first, then press. It's one private method, and both switches use it:

<!-- part: code/section-08/src/test/java/course/pages/FormPage.java -->
```java
private static void turnOn(WebElement box) {
    if (!"true".equals(box.getAttribute("checked"))) {
        box.click();
    }
}
```

**The style.** This answer uses the fields that find themselves. Plain `By` is just as good. The test can't tell the difference, and that's the best sign that the page is doing its job.

**No checks.** If `state` compared the line for you, the next test couldn't use it to expect something else. Let the page tell, and let the test judge.

</details>

<!-- quiz -->

## Quiz

**1.** A developer renames a button. With page objects, how many files should you change?

- A. Every test that uses it
- B. One
- C. None
- D. Two: the page and the pom

**2.** Where does `assertEquals("Welcome, mobium!", ...)` belong?

- A. In the test
- B. In the page
- C. In the base class
- D. In the row

**3.** A test passes with the others, and fails alone. What's going on?

- A. The app is flaky
- B. The phone is slow
- C. JUnit runs them backwards
- D. It needs something that an earlier test left behind

**4.** You fixed a flaky test, and it passed three times. It used to fail one time in ten. Is it fixed?

- A. Yes, three out of three
- B. No, it can't be fixed
- C. You can't tell yet. Three greens were likely before the fix, too
- D. Yes, if the runs were fast

<details>
<summary>Show the answers</summary>

1. **B.** The name is written once, in the page for that screen.
2. **A.** The page tells you what the screen says. The test decides if that's right.
3. **D.** Start from an empty app, or set things up inside each test.
4. **C.** Run it enough times that the old version would almost surely have failed.

</details>

---

Next: [Fingers and interruptions](09-fingers-and-interruptions.md)
