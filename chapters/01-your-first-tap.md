# 1. Your first tap

By the end of this chapter, a Java program you can read will tap a phone for you. Then you'll log in to an app with it, and meet a green test that proves nothing.

## What you need

Four things:

- **An Android phone that lives on your computer.** It's called an emulator.
- **Appium**, which does the tapping.
- **A driver**, the part of Appium that knows Android.
- **A small Java project.** It's in [`code/section-01`](../code/section-01).

That's more pieces than some tools have. Each one has a job, and [chapter 2](02-how-appium-works.md) shows you what it is. For now, you just want them talking to each other.

You need a Mac, a Linux computer or a Windows one, with about 20 gigabytes free. The commands below are for a Mac with [Homebrew](https://brew.sh). For the others, see [Linux and Windows](#linux-and-windows).

You don't need a real phone or an AI agent, and you don't need to pay for anything.

## Get the Android tools

Java first. If you have version 17 or newer, keep it, and skip this line:

```bash
brew install --cask temurin
```

Now Google's Android tools:

```bash
brew install --cask android-commandlinetools
```

Then tell the computer where both of them are:

```bash
export JAVA_HOME="$(/usr/libexec/java_home)"
export ANDROID_HOME="$(brew --prefix)/share/android-commandlinetools"
export PATH="$ANDROID_HOME/emulator:$ANDROID_HOME/platform-tools:$PATH"
```

Those three lines matter more than they look. Appium doesn't search your computer. It reads the names `JAVA_HOME` and `ANDROID_HOME`, and trusts them. When Appium won't start, check these first.

Add the same three lines to the end of `~/.zshrc`, so that every new terminal has them.

### You already have Android Studio

Keep it. The tools are the same, just in another folder. In its SDK Manager, under SDK Tools, tick Command-line Tools, Build-Tools, Emulator and Platform-Tools. Then set `ANDROID_HOME`:

| | `ANDROID_HOME` |
|---|---|
| Mac | `$HOME/Library/Android/sdk` |
| Linux | `$HOME/Android/Sdk` |
| Windows | `%LOCALAPPDATA%\Android\Sdk` |

`sdkmanager` and `avdmanager` are in its `cmdline-tools/latest/bin` folder.

### Linux and Windows

Install the same parts from their own guides:

- [Java 21](https://adoptium.net/temurin/releases/)
- [Node](https://nodejs.org/en/download)
- [The Android tools](https://developer.android.com/studio), under "Command line tools only"
- [`JAVA_HOME`, `ANDROID_HOME` and the `PATH`](https://developer.android.com/tools/variables)
- [Making the emulator fast enough](https://developer.android.com/studio/run/emulator-acceleration)

Then go on with the next step.

## Make a phone

A phone needs two things: a system, and a body to put it in. The system is the big download:

```bash
yes | sdkmanager --licenses
sdkmanager --install "emulator" "platform-tools" "build-tools;36.0.0" \
  "system-images;android-36;google_apis;arm64-v8a"
```

`arm64-v8a` is for a Mac with an Apple chip. On an Intel Mac, and on most other computers, use `x86_64` in its place, here and in the next command.

36 is the number developers use. People call it Android 16.

Now the body:

```bash
avdmanager create avd -n appium-test -d pixel_7 \
  -k "system-images;android-36;google_apis;arm64-v8a"
```

And switch it on:

```bash
emulator -avd appium-test
```

The first start is slow. Leave this terminal open, because closing it turns the phone off. From here on, use a second one.

Wait until you see the home screen, and then give it another minute. A phone that has only just started is still busy, and a busy phone makes good tests fail.

## Install Appium and its driver

Appium runs on Node, so you need that first:

```bash
brew install node
npm install -g appium@4.1.0
```

Ask for that exact version, and what you see will match this chapter.

Appium by itself can't touch a phone. It needs a driver for each kind. This is the one for Android:

```bash
appium driver install uiautomator2@10.12.5
```

UiAutomator2 is a mouthful. It's named after the tool Google made for testing Android, which does the work underneath.

Before you use it, ask if anything's missing:

```bash
appium driver doctor uiautomator2
```

```
info Doctor  ✔ JAVA_HOME is set to: /Library/Java/JavaVirtualMachines/jdk-23.jdk/Contents/Home
info Doctor  ✔ adb, emulator exist in '~/Library/Android/sdk'
info Doctor ### Diagnostic completed, 0 required fixes needed, 1 optional fix possible. ###
```

These are a few of its lines. Zero required fixes is the one you want. An optional one is fine. The one above is about streaming video of the screen, which you won't do.

If something is required, it also says how to fix it. It's nearly always `JAVA_HOME` or `ANDROID_HOME`.

## Add the app, start the server

First, something to test:

```bash
curl -LO https://github.com/mobiumdev/mobium-app/releases/download/v1.0.0/MobiumApp-android.apk
adb install -g MobiumApp-android.apk
```

```
Success
```

MobiumApp has buttons that hide, lists that never end, and a few things broken on purpose. The `-g` gives it every permission it might ask for. Later, you'll take them back.

Now start Appium:

```bash
appium --address 127.0.0.1
```

```
Appium REST http interface listener started on http://127.0.0.1:4723
```

It's not doing anything yet. It's waiting. Appium is a server. It sits at that address until a program comes along and says, tap this.

The address part is worth typing. `127.0.0.1` means this computer, and nobody else. Leave it out, and Appium listens to the whole network you're on.

Leave this terminal open, too.

## Your first tap

In a third terminal, go to the code for this section. Then run this, and watch the phone, not the terminal:

```bash
cd code/section-01
./mvnw test -Dtest=FirstTapTest
```

```
The login screen is open
[INFO] BUILD SUCCESS
```

You just tapped a phone from Java. Here's the whole file:

<!-- code: code/section-01/src/test/java/course/FirstTapTest.java -->
```java
package course;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.options.UiAutomator2Options;
import java.net.URI;
import java.time.Duration;
import org.junit.jupiter.api.Test;

class FirstTapTest {

    @Test
    void openLoginDemo() throws Exception {
        var options = new UiAutomator2Options()
                .setAppPackage("dev.mobium.mobiumapp")
                .setAppActivity(".MainActivity");
        var server = System.getenv().getOrDefault("APPIUM_URL", "http://127.0.0.1:4723");
        var phone = new AndroidDriver(URI.create(server).toURL(), options);
        try {
            phone.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
            phone.findElement(AppiumBy.accessibilityId("Login Demo")).click();
            phone.findElement(AppiumBy.accessibilityId("Log In"));
            System.out.println("The login screen is open");
        } finally {
            phone.quit();
        }
    }
}
```

It starts by saying what you want: an Android phone, and this app. The long name, `dev.mobium.mobiumapp`, is the app's ID. Every app has one.

`new AndroidDriver(...)` does the most work. It goes to the server, hands over the options, and comes back with a phone.

`implicitlyWait` says: if something isn't there yet, look for up to ten seconds. Then the test finds Login Demo, and taps it. Appium says `click`, because it grew up with web browsers.

`quit()` gives the phone back. It's in a `finally` block, so it happens even when something goes wrong.

Ask for a phone. Find something. Do something. Give the phone back. Every test in this course has that shape.

### Open the code in an editor

Any editor will do. If you haven't got one, [IntelliJ IDEA](https://www.jetbrains.com/idea/download/) is a good choice for Java, and there's a free version. To open the project, pick `pom.xml` in the `section-01` folder. JetBrains has guides for [opening a Maven project](https://www.jetbrains.com/help/idea/maven-support.html) and [running a test in the editor](https://www.jetbrains.com/help/idea/performing-tests.html).

The course runs tests from the terminal, because the same line works everywhere.

## Log in, and get it wrong

`LoginTest.java` fills in the login form. Find the username, type. Find the password, type. Tap the button.

Try an experiment. Take out the line that starts with `assertEquals`, and change the password to a wrong one:

```java
phone.findElement(AppiumBy.id("username")).sendKeys("mobium");
phone.findElement(AppiumBy.id("password")).sendKeys("wrongpass");
phone.findElement(AppiumBy.id("loginBtn")).click();
```

The real password is `hunter2`, so this shouldn't work. Run it:

```bash
./mvnw test -Dtest=LoginTest
```

```
[INFO] Tests run: 1, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

Green. The login failed, and the test passed. Why? Because you never asked. The test tapped the button, the tap worked, and that's all it knows.

So ask. Put the check back:

<!-- part: code/section-01/src/test/java/course/LoginTest.java -->
```java
assertEquals("Welcome, mobium!", phone.findElement(AppiumBy.id("welcomeText")).getText());
```

With the same wrong password, you get:

```
[INFO] BUILD FAILURE
```

Red, and that's good news. Now put the right password back:

```
[INFO] BUILD SUCCESS
```

Remember that first green. A test without a check is a robot pressing buttons. In [chapter 4](04-give-an-agent-the-phone.md), an AI agent will tell you it's done, in a very sure voice. You'll ask it the same question: how do you know?

## The same thing on an iPhone (optional)

This needs a Mac, Xcode, and an iPhone 17 Pro simulator with iOS 26.5. If you haven't got them, skip it. None of the main chapters depend on it.

Android had its driver. The iPhone has another one:

```bash
curl -LO https://github.com/mobiumdev/mobium-app/releases/download/v1.0.0/MobiumApp-ios-simulator.zip
unzip MobiumApp-ios-simulator.zip
xcrun simctl boot "iPhone 17 Pro"
open -a Simulator
xcrun simctl install booted MobiumApp.app
appium driver install xcuitest@13.16.0
```

Start Appium again after you add a driver.

The test looks almost the same. You say which phone you want, and which app:

<!-- part: code/section-01/src/test/java/course/IPhoneTapTest.java -->
```java
var options = new XCUITestOptions()
        .setDeviceName("iPhone 17 Pro")
        .setPlatformVersion("26.5")
        .setBundleId("dev.mobium.mobiumapp");
```

On an iPhone, the app's ID is called a bundle ID, and there's no activity. Another iPhone, or another iOS? Change `setDeviceName` and `setPlatformVersion`. `xcrun simctl list devices` shows what you have.

The line that finds the button is different, too:

<!-- part: code/section-01/src/test/java/course/IPhoneTapTest.java -->
```java
phone.findElement(AppiumBy.iOSNsPredicateString("label == 'Login Demo'")).click();
```

It says, find the thing that's called Login Demo. The two phones don't agree on what a name is. More on that in [chapter 3](03-finding-things.md).

```bash
./mvnw test -Dtest=IPhoneTapTest
```

```
The login screen is open
```

Be patient the first time. Appium has to build a small helper app and put it on the phone, and that can take a few minutes. After that, it's seconds.

## Every time you come back

You need three terminals. The phone:

```bash
emulator -avd appium-test
```

The server:

```bash
appium --address 127.0.0.1
```

And your tests:

```bash
cd code/section-01
./mvnw test -Dtest=LoginTest
```

Plain `./mvnw test` runs every test in the folder. On a Mac, that includes the iPhone one.

## When it doesn't start

| It says | Try |
|---|---|
| `Could not find a connected Android device` | Is the emulator on? `adb devices` should list it |
| `Connection refused` | Appium isn't running, or it's at another address |
| `System UI isn't responding`, on the phone | The computer is busy. Choose Wait, close something heavy, and try again |
| `command not found` | Open a new terminal. If it stays, check the `PATH` line |

## Versions

| Part | Version |
|---|---|
| Appium | 4.1.0 |
| UiAutomator2 driver | 10.12.5 |
| XCUITest driver, optional | 13.16.0 |
| Appium Java client | 11.1.0 |
| Selenium support | 4.55.0 |
| JUnit | 6.1.3 |
| Java | 17 or newer |
| Node | 22.23.4+ (22.x), 24.22.1+ (24.x), or 26.12.1+ |
| MobiumApp | 1.0.0 |

Appium itself accepts slightly older Node versions. These also suit Appium MCP, which you need in [chapter 4](04-give-an-agent-the-phone.md).

## Exercise

Three small jobs, all in `LoginTest.java`:

1. Log in with a wrong password, and check that the app says so. The message has the ID `loginError`. Find out what it says, and write the check.
2. Try a username with just two letters, and the right password. There's a different message now. Its ID is `userError`.
3. Open another demo from the home screen. Any one. Check one thing on it.

Before you run each one, say out loud what you think will happen. Green or red? If you're surprised, you've learned something. If you're never surprised, make it harder.

Then make each check fail once. Change a word in the message, and run it again. A check you've never seen fail is one you're only hoping about.

Stuck, or finished? Compare the first two with [`LoginTest.java` in section 6](../code/section-06/src/test/java/course/LoginTest.java). It says `waitFor` where yours says `findElement`. That's a small helper, and you'll meet it in [chapter 5](05-doing-and-waiting.md).

<details>
<summary>What to notice in the answers</summary>

- The wrong-password message doesn't say which half was wrong. That's on purpose. If it told you the password was wrong, it would also be telling a stranger that the username was right.
- The other message says "at least 3 characters". A tester reads that and wonders what happens with exactly 3. Keep that thought for [chapter 6](06-your-first-test.md).

</details>

<!-- quiz -->

## Quiz

**1.** A test taps Log In and ends there. It's green. What do you know?

- A. The login works
- B. The password was right
- C. The button could be tapped
- D. The app has no bugs

**2.** Appium says it can't find your Android tools. Where do you look first?

- A. At `ANDROID_HOME`
- B. At the app
- C. At your Java code
- D. At the phone's settings

**3.** Why start Appium with `--address 127.0.0.1`?

- A. It runs faster
- B. The phone needs it
- C. Java can't connect without it
- D. So other computers on the network can't use it

**4.** Your test fails halfway through. Why should `quit()` be in a `finally` block?

- A. To hide the error
- B. So the phone is given back anyway
- C. To make the test pass
- D. To run it twice

<details>
<summary>Show the answers</summary>

1. **C.** The test never looked at what came next.
2. **A.** Appium doesn't search. It goes where that name points.
3. **D.** Without it, Appium listens to the whole network.
4. **B.** `finally` runs whether the test worked or not.

</details>

---

Next: [How Appium works](02-how-appium-works.md)
