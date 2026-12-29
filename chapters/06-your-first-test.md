# 6. Your first test

You've been running tests since chapter 1. In this chapter, you'll see what they're made of, choose what to check, and spot a test that can't fail.

The code for this section is in [`code/section-06`](../code/section-06):

```bash
cd code/section-06
./mvnw test -Dtest=LoginTest
```

```
[INFO] Tests run: 3, Failures: 0, Errors: 0, Skipped: 0
```

You can also run one test out of a class:

```bash
./mvnw test -Dtest=LoginTest#wrongPassword
```

Plain `./mvnw test` runs everything in the folder, so it ends in red. Three classes in there are meant to surprise you: `CantFailTest` is green and shouldn't be, `PictureTest` fails on purpose, and `BugHuntTest` is one of your exercises.

## What makes a test

<!-- part: code/section-06/src/test/java/course/LoginTest.java -->
```java
@Test
void rightPassword() {
    logIn("mobium", "hunter2");
    assertEquals("Welcome, mobium!", waitFor(AppiumBy.id("welcomeText")).getText());
}
```

Four things:

1. **`@Test`** tells [JUnit](https://docs.junit.org/current/user-guide/) to run this. JUnit is the part that finds your tests, runs them, and keeps the score. [Maven's test runner](https://maven.apache.org/surefire/maven-surefire-plugin/) starts it.
2. **The name** says what's being checked. When it fails at night, the name is the first thing anybody reads. So `rightPassword` is good, and `test1` is not.
3. **You do something.**
4. **You check something.**

`assertEquals` takes two things. First what you expect, and then what you got. Put them the wrong way round, and it still works, but the message will say it expected the mistake. That's an annoying way to lose ten minutes.

When the score isn't all green, look at the words:

- A **failure** means a check said no.
- An **error** means it never got as far as the check.

That's your first clue, before you read anything else.

## Start clean, stop clean

Where did the options, the driver and the `quit()` go? They're in one class, `PhoneTest`, and the tests are built on top of it.

`@BeforeEach` runs before every single test. Here, that's the `openApp` method. Each time, Appium empties the app and opens it, as if you'd only just installed it. And `@AfterEach` runs after every test, even if the test failed:

<!-- part: code/section-06/src/test/java/course/PhoneTest.java -->
```java
@AfterEach
void closeApp() {
    if (phone != null) {
        phone.quit();
    }
}
```

That's what the `finally` block did, and now you only write it once. Why the question about `null`? If the phone never started, there's nothing to quit, and you'd get a second error that hides the first.

Isn't it slow, starting again each time? It is. It can take about eight seconds. You could keep one session for all the tests, and save most of it. But then the second test starts wherever the first one stopped. If the first one crashed on some odd screen, the second one fails too, and it's innocent. The eight seconds are worth it.

## Watch it fail

When they fit a smoke alarm, they hold a bit of smoke under it. If it stays quiet, they don't leave. Do the same with your tests.

`PictureTest` uses a wrong password, and still expects a welcome:

<!-- part: code/section-06/src/test/java/course/PictureTest.java -->
```java
logIn("mobium", "wrongpass");
assertEquals("Welcome, mobium!", waitFor(AppiumBy.id("loginError")).getText());
```

```
org.opentest4j.AssertionFailedError: expected: <Welcome, mobium!> but was: <Incorrect username or password.>
```

Expected this, but was that. If you can tell what went wrong from that line alone, it's a good check. If it only says "expected true, but was false", it isn't telling you much.

So there's a rhythm to it:

1. Write the test.
2. See it green.
3. Break it, and see it red, for the reason you expected.
4. Put it back.

If you skip a step, don't let it be one of the last two.

## The test that can't fail

This one even has a check in it. See if you can spot the trouble before you read on.

<!-- part: code/section-06/src/test/java/course/CantFailTest.java -->
```java
logIn("mobium", "wrongpass");
assertTrue(phone.getPageSource().contains("mobium"));
```

It logs in with a wrong password, and then it makes sure the screen says "mobium". So it should fail.

```
[INFO] Tests run: 1, Failures: 0, Errors: 0, Skipped: 0
```

It passes. The test typed "mobium" into the username box itself, so of course it's on the screen. It's even in the app's own ID, on every line of the page source. This check would pass on any screen in the app.

It's an easy mistake. You think, if I see the name, I'm logged in. But you have to ask the other question as well: could I see it if I weren't?

Before you trust a check, ask:

- Could I see this if it hadn't worked?
- Does it look at one place, and not the whole page?
- Does what I expect come first, and what I got come second?
- If something should be gone, what did I wait for first?

The welcome text isn't there on the login screen. That's what makes it worth checking.

## Test the mistakes

How often does somebody type their password correctly the first time? The wrong password isn't a rare case. It's Tuesday.

<!-- part: code/section-06/src/test/java/course/LoginTest.java -->
```java
@Test
void wrongPassword() {
    logIn("mobium", "wrongpass");
    assertEquals("Incorrect username or password.", waitFor(AppiumBy.id("loginError")).getText());
}
```

The message doesn't say which half was wrong. Somebody decided that, for safety. One day, a kind person will want to be more helpful, and change it to "wrong password". This test will stop them and ask, are you sure? That's a good job for a test. It remembers why.

When you look for mistakes to test, don't start with strange ones. Start with what a tired person does on a train. They leave a box empty. They press the button twice. They put a space after their name, because the keyboard added one.

## Values on the edge

The app wants at least three letters in a username. Which names do you try?

Think of a step in the dark. You don't trip in the middle of the floor. You trip at the edge. So try two letters, and try three.

<!-- part: code/section-06/src/test/java/course/EdgesTest.java -->
```java
@ParameterizedTest
@ValueSource(strings = {"abc", "abcd"})
void threeLettersOrMoreIsFine(String username) {
    logIn(username, "hunter2");
    assertEquals("Incorrect username or password.", waitFor(AppiumBy.id("loginError")).getText());
}
```

That's one test that runs twice, once for each name in the list. The next value costs you one word.

There's no user called "abc". So how can you say that it's fine? Because the complaint changed. The app has stopped talking about how long the name is, and has gone off to check the password. It let you past that door.

There's another edge on this screen, for the password. It wants six, so try five:

<!-- part: code/section-06/src/test/java/course/EdgesTest.java -->
```java
@Test
void passwordOfFiveIsTooShort() {
    logIn("mobium", "12345");
    assertEquals("Password must be at least 6 characters.", waitFor(AppiumBy.id("passError")).getText());
}
```

```bash
./mvnw test -Dtest=EdgesTest
```

```
[INFO] Tests run: 4, Failures: 0, Errors: 0, Skipped: 0
```

You can find a rule like that by reading what the app says. "At least", "up to" and "no more than" are all edges. Go and stand on them:

| The rule says | Try |
|---|---|
| at least 3 | 2 and 3 |
| no more than 10 | 10 and 11 |
| from 3 to 10 | 2, 3, 10 and 11 |

## Take a picture when it fails

A test fails at three in the morning. By the time you sit down with your coffee, the phone's long gone. What would you give for one look at that screen?

JUnit lets you add something that runs right after each test. This one asks if the test went wrong. If it did, it takes a picture:

<!-- code: code/section-06/src/test/java/course/PictureOnFailure.java -->
```java
package course;

import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.extension.AfterTestExecutionCallback;
import org.junit.jupiter.api.extension.ExtensionContext;

class PictureOnFailure implements AfterTestExecutionCallback {

    @Override
    public void afterTestExecution(ExtensionContext context) throws Exception {
        if (context.getExecutionException().isPresent() && context.getRequiredTestInstance() instanceof PhoneTest test) {
            var picture = Path.of("target", "failed-" + context.getRequiredTestMethod().getName() + ".png");
            Files.write(picture, test.phone.getScreenshotAs(org.openqa.selenium.OutputType.BYTES));
            System.out.println("Picture: " + picture);
        }
    }
}
```

You switch it on with one line above your test class: `@ExtendWith(PictureOnFailure.class)`.

```
Picture: target/failed-failsOnPurpose.png
```

It runs after the test, but before the phone is handed back. That order matters. One step later, and you'd have a picture of nothing.

Look at the picture before you read the error. Very often, there it is. A question from Android, sitting in the middle of the screen. Or a different screen altogether.

And think about what's in it. If your test app has real customers in it, so does the picture.

## One test, two phones (optional)

Can one test work on both Android and an iPhone? Yes, if the developers used the same IDs on both. In MobiumApp, they did. This line, from `BothPhonesTest.java`, doesn't care which phone it is:

<!-- part: code/section-06/src/test/java/course/BothPhonesTest.java -->
```java
waitFor(phone, AppiumBy.id("username")).sendKeys("mobium");
```

Two things did need care. The first is finding something by its spoken name, so that has a small method of its own:

<!-- part: code/section-06/src/test/java/course/BothPhonesTest.java -->
```java
static By spoken(String name) {
    return IPHONE ? AppiumBy.iOSNsPredicateString("label == '" + name + "'") : AppiumBy.accessibilityId(name);
}
```

The second is the keyboard. On the iPhone, it was covering the button, and the button counted as invisible. So the test closes it first, and on the iPhone, it has to say which key does that.

The simulator setup is in [chapter 1](01-your-first-tap.md#the-same-thing-on-an-iphone-optional).

```bash
./mvnw test -Dtest=BothPhonesTest
PLATFORM=ios ./mvnw test -Dtest=BothPhonesTest
```

```
Logged in on an Android
```

```
Logged in on an iPhone
```

One test, and two differences. Keep those in one place, and out of the tests. If you see the word iPhone all over your code, it's time to stop, and have two sets.

Do you need this at all? If your team only tests Android, no. Don't build a bridge to a place where nobody's going.

## Exercise

### Bug hunt

[`BugHuntTest.java`](../code/section-06/src/test/java/course/BugHuntTest.java) has three tests, and each has one thing wrong with it. The app is fine. Here's what they mean to do:

1. Log in, and check the welcome message.
2. Switch on Email me, pick a plan, make sure Email me is on, and check.
3. Log in with a wrong password, and check that you're still on the login screen, with the button there.

Read them before you run them. That's how you'd do it when somebody asks you to look over their work. Two of them fail, and one is green. Which is which? And which one would you worry about most? Write down your answers, and then run them:

```bash
./mvnw test -Dtest=BugHuntTest
```

<details>
<summary>Show the answers</summary>

```
[ERROR] Tests run: 3, Failures: 1, Errors: 1, Skipped: 0
```

1. **The error.** It doesn't wait. The login takes a second, and the test looks too soon. Use `waitFor`, and it's done.
2. **The failure.** All it says is `expected: <true> but was: <false>`. It pressed Email me twice. The first press switched it on, and the second switched it off again. Look first, then press.
3. **The green one.** How many buttons are there? Zero or more. That's always true. Somebody meant to type one.

The third is the worst, by a long way. The first two made a noise, and you'd have fixed them before lunch. The third will sit there for years, being green, while everybody feels safe.

When you read somebody's tests, don't only ask if they pass. Ask what it would take to make them fail.

</details>

### Your turn

Write two tests about the login:

1. **Logging out really closes the door.** After you've logged out, the welcome message mustn't be there. Careful. Checking that something isn't there is easy to get wrong. What do you have to wait for first?
2. **The app says it forgives spaces and capitals in the username.** So a space, then Mobium with a big M, then another space, should get in. Does it?

Then break both of them. For the first one, that's harder than it sounds. How would you make a test fail that says something is gone?

Stuck, or finished? Compare with [`TurnTest.java`](../code/section-06/src/test/java/course/TurnTest.java).

<details>
<summary>What to notice in the answers</summary>

- **Wait for the login screen first.** Without that, you might be looking at a blank moment between two screens. Nothing's there, so the welcome isn't either, and the test is happy for the wrong reason.
- **To break the first one,** take out the line that logs out, and the one that waits. Now the welcome's still there, and the check has to say no. If it doesn't, you've probably got the ID wrong. A thing with a wrong name is always gone.
- **The second one gets in.** Phone keyboards love to add a space and a capital letter, so somebody thought about real people here.

</details>

<!-- quiz -->

## Quiz

**1.** JUnit reports an error, not a failure. What does that tell you?

- A. The app has a bug
- B. The check said no
- C. Something went wrong before the check could decide
- D. JUnit is broken

**2.** A discount starts at 10 items. Which two values do you try first?

- A. 9 and 10
- B. 1 and 100
- C. 10 and 20
- D. 0 and 5

**3.** Your test checks that an error message is gone, and it passes. What could still be wrong?

- A. Nothing
- B. The ID might be misspelled, so it was never found in the first place
- C. The phone was too fast
- D. The message was too short

**4.** Which of these tests is the most dangerous?

- A. One that fails every time
- B. One that's slow
- C. One with a long name
- D. One that's always green, whatever the app does

<details>
<summary>Show the answers</summary>

1. **C.** A failure is a check that said no.
2. **A.** Mistakes sit right at the edge.
3. **B.** A wrong name is always "gone". Make it fail once.
4. **D.** Everybody trusts it, and it isn't looking.

</details>

---

Next: [Write a test with an agent](07-write-a-test-with-an-agent.md)
