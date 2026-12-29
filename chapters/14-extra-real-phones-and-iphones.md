# 14. Real phones and iPhones

*Optional. Read it when you have a spare test phone, or a Mac and an iPhone to test.*

You'll run a test on a real Android phone and on a real iPhone, and learn three ways an iPhone answers differently. The last part also works on a simulator, so you don't need a real iPhone for it.

The code for this section is in [`code/section-14`](../code/section-14).

## Test phones only

Don't use your personal phone for any of this. Use a test phone, one with nothing personal on it.

- Reset it first, and don't sign in to your own accounts.
- A test can tap anything, and by default, Appium wipes the data of the app it opens.
- Pictures and films show everything on the screen, and that includes messages. If an agent is driving, it reads all of it too.
- Each phone has an ID. Keep it out of your code, your screenshots and your bug reports.

## Plug in an Android phone

1. Open Settings, then About phone, and tap Build number seven times. Some phones keep it one level deeper. That turns on a new menu, Developer options.
2. In Developer options, switch on USB debugging. On a Pixel, that menu is under Settings, System.
3. Plug the phone in, unlock it, and allow the computer.
4. Check that the computer sees it:

```bash
adb devices
```

```
<phone-id>	device
```

If it says `unauthorized`, look at the phone. It's still waiting for your answer.

5. Install the practice app, the same way as in [chapter 1](01-your-first-tap.md).
6. Start Appium. In the `section-14` folder, run the login test. It's the same file as in section 1:

```bash
./mvnw test -Dtest=LoginTest
```

```
[INFO] Tests run: 1, Failures: 0, Errors: 0, Skipped: 0
```

Is an emulator running as well? Then say which phone you want. Add `.setUdid(System.getenv("PHONE_NAME"))` to the options, and put the ID in the variable `PHONE_NAME`.

### When you're done

Appium leaves its helpers on the phone. To remove them:

```bash
adb uninstall io.appium.settings
adb uninstall io.appium.uiautomator2.server
adb uninstall io.appium.uiautomator2.server.test
```

Then switch USB debugging off again.

More from Android's own guides: [developer options and USB debugging](https://developer.android.com/studio/debug/dev-options), and [connecting a phone, also on Windows and Linux](https://developer.android.com/studio/run/device).

## Get an iPhone ready

An iPhone asks for more before it lets a test in. You need a Mac, Xcode, a cable and an Apple developer account. And the same rule as before: a test phone, never your own.

1. Plug the phone in, unlock it, and trust the computer.
2. In Xcode, open Window, Devices and Simulators. Wait until the phone is ready. Its identifier is there too.
3. On the phone, switch on **Developer Mode**: Settings, Privacy & Security. The phone restarts, and asks if you're sure.
4. On the phone, switch on **Enable UI Automation**: Settings, Developer. People miss this one. Then the helper app gets onto the phone, and can't do anything there.
5. Set Auto-Lock to Never while you work. A phone that falls asleep in the middle of a test looks a lot like a bug.
6. In Xcode's settings, add your Apple account.

## Sign the helper app

The helper that Appium puts on an iPhone is called WebDriverAgent. A simulator runs it as it is. A real iPhone only runs apps that somebody has signed, so you sign it with your Apple account.

You need three things: the phone's ID, your team ID from your Apple developer account, and a new ID for the helper, one that nobody else uses.

<!-- part: code/section-14/src/test/java/course/RealIPhoneTest.java -->
```java
.setUdid(System.getenv("IPHONE_ID"))
.setBundleId("com.apple.calculator")
.setXcodeCertificate(new XcodeCertificate(System.getenv("TEAM_ID")))
.setUpdatedWdaBundleId(System.getenv("HELPER_ID"))
.setAllowProvisioningDeviceRegistration(true)
```

All three come from variables. They say who you are, so they don't belong in your code. The last line lets Xcode add this phone to your account, if it isn't there yet.

The test uses Apple's calculator, because it's already on the phone:

<!-- part: code/section-14/src/test/java/course/RealIPhoneTest.java -->
```java
for (var key : new String[] {"AllClear", "Six", "Multiply", "Seven", "Equals"}) {
    phone.findElement(AppiumBy.accessibilityId(key)).click();
}
```

It clears the calculator first. An old answer could still be on it, and a test can be fooled by that.

Set the variables, and run it:

```bash
export IPHONE_ID=<the phone's identifier>
export TEAM_ID=<your team ID>
export HELPER_ID=<something like com.example.helper>
./mvnw test -Dtest=RealIPhoneTest
```

The first run takes longer, because Xcode has to build the helper.

```
The iPhone says 42
[INFO] Tests run: 1, Failures: 0, Errors: 0, Skipped: 0
```

Six times seven, on a real iPhone.

| It says, or does | Try this |
|---|---|
| A signing error in Appium's log | Check the team ID, and use another helper ID |
| The developer isn't trusted | Settings, General, VPN & Device Management |
| The helper opens, then nothing happens | Switch on Enable UI Automation |

Your own app needs signing for this phone too. Ask your developers for a build that is.

When you're done, delete WebDriverAgentRunner from the phone, and switch Developer Mode off.

The driver's own guides go deeper: [get an iPhone ready](https://appium.github.io/appium-xcuitest-driver/latest/getting-started/device-setup/), [sign the helper app](https://appium.github.io/appium-xcuitest-driver/latest/getting-started/provisioning-profile/auto-config/), and [everything else about the iPhone driver](https://appium.github.io/appium-xcuitest-driver/latest/).

## Finding things on an iPhone

Your Android habits are good, and three of them will trip you up on an iPhone. You need a Mac, and the simulator setup from [chapter 1](01-your-first-tap.md).

```bash
./mvnw test -Dtest=IPhoneFindingTest
```

### Names

```
accessibilityId "Login Demo": 0
label "Login Demo": 1
its name: loginBtn
```

On an iPhone, accessibility ID gives you the developer's ID, if there is one. The words that people hear are called the label. So to find something by its words, ask for the label:

<!-- part: code/section-14/src/test/java/course/IPhoneFindingTest.java -->
```java
var spoken = AppiumBy.iOSNsPredicateString("label == 'Login Demo'");
```

That's called a predicate. It's quick, and much nicer to read than XPath.

### Typing

The test types `mob`, and then `ium`:

```
typed twice: mobium
```

Android throws the first half away. The iPhone keeps it. Clear the box first, and you're right on both.

### What's further down

```
Table Demo, before scrolling: found 1, visible false
```

Android says it isn't there. The iPhone says it's here, but you can't see it. So on an iPhone, finding something isn't enough. Wait until it's visible.

### Side by side

| | Android | iPhone |
|---|---|---|
| Accessibility ID finds | The words a screen reader says | The developer's ID, if there is one |
| To find something by its words | `AppiumBy.accessibilityId("Login Demo")` | `AppiumBy.iOSNsPredicateString("label == 'Login Demo'")` |
| `sendKeys` twice | The second replaces the first | The second is added |
| Things below the screen | Usually not found | Often found, but not visible |
| Close the keyboard | `mobile: hideKeyboard` | `mobile: hideKeyboard`, with the `keys` that may close it |

On both: use the developer's ID, clear the box before you type, and wait until things are visible.

## Exercise

Take the wrong password test from [chapter 6](06-your-first-test.md), and make it run on an iPhone simulator.

Start with `BothPhonesTest` in [`code/section-06`](../code/section-06). It already gets you as far as the button. You only need another password, and another check. The file has an answer as well, called `wrongPassword`. Cover it up until you've tried.

Before you run it, guess. Which lines will work as they are, and which won't? Then run it from the `section-06` folder, and see how many you got right:

```bash
PLATFORM=ios ./mvnw test -Dtest=BothPhonesTest
```

<details>
<summary>Show the notes</summary>

The steps are in one method. It takes a password, the ID to look at, and the words you expect. So each test is one line:

<!-- part: code/section-06/src/test/java/course/BothPhonesTest.java -->
```java
logInAndRead("wrongpass", "loginError", "Incorrect username or password.");
```

Everything that uses an ID works as it is: the boxes, the button, the message. What doesn't is opening the screen by its words, and closing the keyboard. You didn't have to touch either, because they were already kept in one place.

```
[INFO] Tests run: 2, Failures: 0, Errors: 0, Skipped: 0
```

If you forgot the keyboard, you got a message that the button isn't there, or isn't visible. It was under the keys. A picture would have shown you that in a second.

</details>

<!-- quiz -->

## Quiz

**1.** On an iPhone, `accessibilityId("Login Demo")` finds nothing, and you can see the button. What's likely?

- A. The button has a developer's ID, and you got that instead of its words
- B. The app is broken
- C. iPhones don't have names
- D. The simulator is too slow

**2.** You call `sendKeys("mob")` and then `sendKeys("ium")`. What's in the box?

- A. "ium" on both phones
- B. "mobium" on both phones
- C. "mob" on an iPhone
- D. "ium" on Android, and "mobium" on an iPhone

**3.** An iPhone finds a button that's far down the list. What do you still need to check?

- A. Its color
- B. That it's visible
- C. Its XPath
- D. Nothing

<details>
<summary>Show the answers</summary>

1. **A.** Ask for the label if you want the words.
2. **D.** Android replaces, and an iPhone adds. Clear the box first.
3. **B.** On an iPhone, things below the screen can already be on the list.

</details>

---

Next: [More of Appium](15-extra-more-of-appium.md)
