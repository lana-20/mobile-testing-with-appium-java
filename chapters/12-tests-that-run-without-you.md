# 12. Tests that run without you

So far, your tests run when you remember to run them. In this chapter you'll run them on GitHub every time the code changes, sort a failure before you fix it, and share the work between two phones.

The code for this section is in [`code/section-12`](../code/section-12).

## A computer with no phone

You push your code. GitHub finds a fresh machine, does what you wrote down, and throws the machine away.

Fresh means empty. Java, Node, Appium, the driver, the emulator, the app: everything you installed over an afternoon, it has to install in a few minutes, every time. And there's nobody there to press yes.

That sounds like a pain, and it's also a present. If your tests run there, you know exactly what they need. It's written down, and the next person on your team can read it.

## One file that does it all

<!-- code: code/section-12/.github/workflows/phone-tests.yml -->
```yaml
name: Phone tests

on: [push, pull_request]

permissions:
  contents: read

jobs:
  android:
    runs-on: ubuntu-latest
    timeout-minutes: 30
    steps:
      - uses: actions/checkout@v7

      - uses: actions/setup-java@v6
        with:
          distribution: temurin
          java-version: 21
          cache: maven

      - uses: actions/setup-node@v7
        with:
          node-version: 24

      - name: Let the emulator use the hardware
        run: |
          echo 'KERNEL=="kvm", GROUP="kvm", MODE="0666", OPTIONS+="static_node=kvm"' | sudo tee /etc/udev/rules.d/99-kvm.rules
          sudo udevadm control --reload-rules
          sudo udevadm trigger --name-match=kvm

      - name: Install Appium and its Android driver
        run: |
          npm install -g appium@4.1.0
          appium driver install uiautomator2@10.12.5

      - name: Download the practice app
        run: curl -fsSLO "$APP_URL"
        env:
          APP_URL: https://github.com/mobiumdev/mobium-app/releases/download/v1.0.0/MobiumApp-android.apk

      - name: Run the tests on a phone
        uses: reactivecircus/android-emulator-runner@v2
        with:
          api-level: 36
          target: google_apis
          arch: x86_64
          profile: pixel_7
          script: |
            adb shell settings put global hide_error_dialogs 1
            adb install MobiumApp-android.apk
            appium --address 127.0.0.1 > appium.log 2>&1 &
            timeout 60 sh -c 'until curl -s http://127.0.0.1:4723/status; do sleep 1; done'
            ./mvnw -B test

      - name: Keep the pictures and the log
        if: failure()
        uses: actions/upload-artifact@v7
        with:
          name: what-happened
          path: |
            target/*.png
            appium.log
```

You already know what most of it is for. These are the lines to notice:

| Line | Why |
|---|---|
| `on: [push, pull_request]` | It runs every time somebody pushes, or asks for their change to be taken in |
| `timeout-minutes: 30` | A stuck phone could keep going all day, and somebody pays for that |
| `appium@4.1.0`, `uiautomator2@10.12.5` | Exact versions. Without them you get whatever came out last night, and one morning your tests fail though nobody changed anything |
| `profile: pixel_7` | Say which phone you want. Without it you can get one with a tiny screen, and what you need is below the edge |
| `hide_error_dialogs 1` | The computer is slow. When Android can't keep up, it puts a box on top of your app that says something isn't responding, and every test gets stuck behind it |
| `appium ... > appium.log 2>&1 &` | Appium goes in the background, and its log goes in a file |
| `timeout 60 sh -c 'until curl ...'` | Waits until Appium answers. Not five seconds. Until it answers |
| `if: failure()` | Keeps the pictures and the log. The machine is about to be thrown away, so take what you need before the door closes |

- [About GitHub Actions](https://docs.github.com/en/actions)
- [The step that starts the emulator](https://github.com/ReactiveCircus/android-emulator-runner)

## Your first green run

Copy everything in `code/section-12` to the top of your own repository. `.github` and `.mvn` are hidden folders, and they need to come along.

New to GitHub? Start with its own guides: [create a repository](https://docs.github.com/en/repositories/creating-and-managing-repositories/quickstart-for-repositories), then [add your files to it](https://docs.github.com/en/migrations/importing-source-code/using-the-command-line-to-import-source-code/adding-locally-hosted-code-to-github).

Then push:

```bash
git add .
git commit -m "Add phone tests"
git push
```

Open your project on GitHub, and look for the tab called Actions. The yellow dot is a computer somewhere, making a phone for you. Click on it, and you can read along:

```
03:28:27  Launch Emulator
03:29:42  Emulator booted.
```

```
[INFO] Tests run: 7, Failures: 0, Errors: 0, Skipped: 0
[INFO] Total time:  03:09 min
```

That whole run took seven minutes, and more than half of it was getting ready. That's fine, because you're not waiting for it.

If yours goes red, open the step with the red cross, and read the last few lines. Fix one thing, and push again.

## See it catch a mistake

If this thing can't go red, it's worse than having nothing, because everybody trusts it. And it happens: tests get skipped, or they fail and nobody notices. So prove it.

Use the shop from [chapter 7](07-write-a-test-with-an-agent.md), where you can buy ten mugs at most. This is the test:

<!-- part: code/section-12/shop/LimitTest.java -->
```java
void tenMugsAtMost() {
    waitFor(AppiumBy.id("product_mug")).click();
    for (int mugs = 1; mugs < 10; mugs++) {
        waitFor(AppiumBy.id("qtyPlus")).click();
    }
    assertEquals("10", waitFor(AppiumBy.id("qtyValue")).getText());
    assertFalse(phone.findElement(AppiumBy.id("qtyPlus")).isEnabled(), "Plus still works at 10");
}
```

Do this on a branch of its own, so nobody else sees red:

1. Copy `shop/LimitTest.java` to `src/test/java/course/`.
2. In `phone-tests.yml`, add these two lines after `adb install MobiumApp-android.apk`:

```
curl -fsSLO https://github.com/mobiumdev/morpho-market/releases/download/v1.0.0/MorphoMarket-android.apk
adb install MorphoMarket-android.apk
```

3. Push. All eight tests should pass:

```
[INFO] Tests run: 8, Failures: 0, Errors: 0, Skipped: 0
```

4. Now play the developer who makes a mistake. The shop has one built in. Change the last line of the script to `BUG=qty-eleven ./mvnw -B test`, and push again.

It goes red:

```
LimitTest.tenMugsAtMost
Plus still works at 10
```

Pretend you're a colleague who's just got the email. The test's name says what should be true, and the message says what's wrong. The other seven still pass, so it's only this.

The picture and Appium's log are at the bottom of the run's page, under Artifacts, in a file called `what-happened`. The picture shows ten mugs, and a plus that isn't gray. So the test is right, and the app is wrong.

Now you can trust it. Throw the branch away.

## Is it the app, the test, or the place?

It's morning, and there's a red cross. Before you open any code, put it in one of three boxes: the app is wrong, the test is wrong, or the place where it ran is wrong.

| Ask | It's probably |
|---|---|
| Did all of them fail, and fast? | The place. Look at the first failure, and at Appium's log |
| Did one fail, at a check? | The app or the test. Find out who's right |
| Did one fail, looking for something? | You don't know yet. Open the picture |
| Did it pass the second time? | Not good news. Write it down, and count |

This is a place problem. There's no phone, so the test never got a chance:

```
Device emulator-5999 was not in the list of connected devices
```

This one got all the way to the check, so the phone and Appium are fine. The app said something other than you expected. Now it's worth finding out who's wrong:

```
org.opentest4j.AssertionFailedError: expected: <Welcome, mobium!> but was: <Incorrect username or password.>
```

You may run a failed test again, once, to learn something. If it passes, that's a clue. If you see it three times in a month, it's a job.

## Ask an agent about the failure

An agent is good at this, if you give it two things: the failure, and the phone. Use Appium MCP from [chapter 4](04-give-an-agent-the-phone.md), and ask like this:

> This test failed: [the error, whole]. This is the line: [the line]. Use Appium MCP on [the app] to find out why. Is it the app, the test, or the phone? Show me the evidence. If it's the test, give me one line that works, and try it on this screen first.

Remember the line that asked for Item 3, and deleted Item 1? Given that line, an agent pressed the button, saw the same thing, and looked at how the screen is built:

```
So in your XPath, `..` goes up to the whole table, not to Item 3's row.
```

That's right. It also pointed out something about the line that fixes it, the one that takes the next Delete after Item 3. If one day Item 3 had no Delete button, that line would press the one for Item 4.

It went well because the request asked for a box to put the failure in, and for evidence, so the agent had to look. It didn't ask for a green test. **Don't ask an agent to make the test green.** There are many ways to do that, and most of them are bad.

It ended by saying what it hadn't done:

```
I ran these XPaths and taps through Appium MCP, not your Java code.
```

So the last step is yours. Put the line in, and run the test.

## Two phones at once

A phone test is slow, and you can't do much about it. But two phones can work at the same time, like two tills in a shop. Each test must know which phone is its own, and nobody else may touch it.

So the phones go in a queue. A test takes one when it starts:

<!-- part: code/section-12/src/test/java/course/PhoneTest.java -->
```java
static final List<String> PHONES = List.of(System.getenv().getOrDefault("PHONES", "emulator-5554").split(","));
static final BlockingQueue<String> FREE = new LinkedBlockingQueue<>(PHONES);
```

<!-- part: code/section-12/src/test/java/course/PhoneTest.java -->
```java
name = FREE.take();
var options = new UiAutomator2Options()
        .setUdid(name)
        .setSystemPort(8200 + PHONES.indexOf(name))
        .setAppPackage(APP)
        .setAppActivity(".MainActivity");
```

If there's no phone left, the test waits for one. It puts its phone back when it's done, even if it failed:

<!-- part: code/section-12/src/test/java/course/PhoneTest.java -->
```java
void closeApp() {
    try {
        if (phone != null) {
            phone.quit();
        }
    } finally {
        FREE.add(name);
    }
}
```

`setSystemPort` is the line that people forget. Appium talks to each phone through a little door on your computer, with a number. Two phones can't use the same door. If they do, you get errors that seem to come from nowhere.

JUnit has to be told to run classes side by side, two at a time:

<!-- code: code/section-12/src/test/resources/junit-platform.properties -->
```properties
junit.jupiter.execution.parallel.enabled=true
junit.jupiter.execution.parallel.mode.default=same_thread
junit.jupiter.execution.parallel.mode.classes.default=concurrent
junit.jupiter.execution.parallel.config.strategy=fixed
junit.jupiter.execution.parallel.config.fixed.parallelism=2
```

### Try it

Make a second phone, once. On a computer without an Apple chip, you probably need `x86_64` in place of `arm64-v8a`:

```bash
avdmanager create avd -n appium-test-2 -d pixel_7 \
  -k "system-images;android-36;google_apis;arm64-v8a"
```

Turn on both, each in its own terminal:

```bash
emulator -avd appium-test -port 5554
```

```bash
emulator -avd appium-test-2 -port 5556
```

Put the app on the second one, too:

```bash
adb -s emulator-5556 install -g MobiumApp-android.apk
```

One Appium is enough. Run it with one phone, and then with two:

```bash
PHONES=emulator-5554 ./mvnw test
```

```
[INFO] Total time:  01:48 min
```

```bash
PHONES=emulator-5554,emulator-5556 ./mvnw test
```

```
[INFO] Total time:  01:16 min
```

The same seven tests. It's faster, but it isn't twice as fast, and it never quite will be. One phone got four tests and the other got three, so one stood around at the end. And both phones live on one computer, so they slow each other down. Two emulators need a lot of memory. If both get slow, you won't gain anything.

This only works because every test stands on its own. If one of them [leans on another](08-a-suite-you-can-trust.md), two phones will find it for you, very quickly.

## Exercise

These are three real failures. For each one, say which box it goes in: the app, the test, or the place. Then say what you'd look at next. Don't fix them. Just sort them. It's a skill of its own, and it's the one that saves the most time.

**One.** A test about turning the phone:

```
our app: Screen rotation cannot be changed to ROTATION_270 after 2000ms. Is it locked programmatically?
```

**Two.** A test that presses a row it found a moment ago:

```
old row: StaleElementReferenceException
```

**Three.** All four tests in one file, one after the other, within two seconds:

```
Could not start a new session. Possible causes are invalid address of the remote server or browser start-up failure. Connection refused
```

<details>
<summary>Show the answers</summary>

1. **The test.** The app is made to stay upright, and the test expected it to turn. But you can only say that after asking the team. If the app was meant to turn, the very same message would go in the app's box.
2. **The test.** The screen brought in new rows, as it should, and the test was holding on to an old one. Find it again, right before you use it.
3. **The place.** Everything failed at once, and very fast. Nobody even reached a phone. Connection refused means that Appium wasn't there, so look at Appium's own log, and see why it didn't start.

Notice how much you could tell without looking at any code. How many failed? How fast? And how far did they get? Ask those three, and you'll usually be in the right box.

</details>

<!-- quiz -->

## Quiz

**1.** All forty tests failed overnight, in under a minute. Where do you look first?

- A. At the newest test
- B. At what was supposed to start before them
- C. At the app's code
- D. At the slowest test

**2.** Why write `appium@4.1.0` in the workflow file, and not just `appium`?

- A. It downloads faster
- B. GitHub asks for it
- C. So that nothing changes until you decide it should
- D. The newest one costs money

**3.** Two phones, one Appium. What must be different for each phone?

- A. The phone's name and its system port
- B. The app
- C. The Java version
- D. The test names

**4.** A failed test passes when you run it again. What have you learned?

- A. It's fixed
- B. The app is fine
- C. The computer was tired
- D. That something changes from run to run, and you don't know what yet

<details>
<summary>Show the answers</summary>

1. **B.** When everything fails at once and fast, the place is wrong.
2. **C.** Otherwise a new release can break your tests while you sleep.
3. **A.** Two sessions can't use the same port.
4. **D.** That's a clue, not a fix.

</details>

---

Next: [What's next](13-whats-next.md)
