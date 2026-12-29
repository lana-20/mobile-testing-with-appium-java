# 2. How Appium works

In chapter 1, you started two things and installed a third. In this chapter, you'll see why there are so many. You'll follow one tap through all of them, read the server's log, and tell from an error message which part is broken.

## Client, server, driver, phone

Think of a restaurant.

| In the restaurant | In Appium | What it does |
|---|---|---|
| You, at the table | The **client**, your Java test | Knows what it wants |
| The waiter | The **server** | Takes orders from anyone, in a form everybody agreed on |
| The cook | The **driver** | Does the cooking. UiAutomator2 cooks Android, XCUITest cooks iPhone |
| The stove | The **phone** | Where something really happens |

It looks like a lot of people for one plate. But see what it gives you:

- The table can speak Java, Python or JavaScript, and the waiter doesn't mind.
- You can change the cook and keep the table.
- The kitchen can be in another building.

That's also why AI agents fit in so easily, as you'll see in [chapter 4](04-give-an-agent-the-phone.md). An agent is just somebody new at the next table.

If you want to read more, there's a page for [Appium's drivers](https://appium.io/docs/en/latest/ecosystem/drivers/), and one each for the [Android driver](https://appium.github.io/appium-uiautomator2-driver/latest/), the [iPhone driver](https://appium.github.io/appium-xcuitest-driver/latest/) and the [Java client](https://github.com/appium/java-client).

## What is a session?

When your test says `new AndroidDriver`, the server gets the phone ready and gives you a number. That's a **session**. From then on, every request carries that number, so the server knows which phone you mean.

When you say `quit()`, the session ends, and the phone is free.

If you forget, the server waits. After a minute with no new requests, it gives up and ends the session itself. That's the default. But in that minute, the next test may already want the same phone.

Start two sets of tests on one phone by mistake, and they take it away from each other. The errors make no sense at all, and neither test is wrong.

So: **one phone, one session**. If you want two tests at once, you need two phones. That comes in [chapter 12](12-tests-that-run-without-you.md).

## Telling Appium what you want

Before the phone does anything, you say what kind of phone, and what should be on it. This is from your first test:

<!-- part: code/section-01/src/test/java/course/FirstTapTest.java -->
```java
var options = new UiAutomator2Options()
        .setAppPackage("dev.mobium.mobiumapp")
        .setAppActivity(".MainActivity");
```

Choosing `UiAutomator2Options` already says a lot. It means Android, and it means that driver. The package is the app's ID. The activity is the door you go in by. An Android app can have several, and this is the front one.

On the way to the server, those turn into this:

```
"appium:appPackage":"dev.mobium.mobiumapp"
```

People call these **capabilities**. You'll see that word in every guide. The `appium:` in front means it's one of Appium's own, and not part of the general standard. In Java, the options class puts it there for you.

Older guides set capabilities one at a time, by name, as text. That still works, but a typing mistake only shows up when the phone does something strange. With the options class, Java won't even compile it.

## Read the server's log

Look at the window where Appium is running. It looks like noise. It's a diary.

Look for the arrows. This way is a request:

```
[HTTP] --> POST /session/<session>/element {"using":"accessibility id","value":"Login Demo"}
```

Find an element, by accessibility ID, Login Demo. That's your line of Java, word for word. And this way is the answer:

```
[HTTP] <-- POST /session/<session>/element 200
```

| In the log | It means |
|---|---|
| `[HTTP] -->` | What your test asked for |
| `[HTTP] <--` | The answer |
| `200` | Yes |
| `404` | The phone looked, and it wasn't there |

When a test fails, find the last arrow going in. That's what you asked for last. Then look at what came back.

It settles arguments, too. Your test says it couldn't find the button. Did it ask for the right one? The log knows. And when an agent tells you what it did, this is where you check.

One warning. If a test types a password, the password is in the log as well. Take it out before you send a log to anybody, and don't paste a whole log into a chat.

## Who else can reach your server?

In chapter 1, you typed an address when you started Appium. Here's what it says without one:

```
You can provide the following URLs in your client code to connect to this server:
http://127.0.0.1:4723/ (only accessible from the same host)
http://<your network address>:4723/
```

Two addresses. The first is only for this computer. The second is for everyone on the same network, and there's no password. Anyone who can reach it can ask it for a phone. They can open apps on it, read the screen, and take pictures.

If that's an empty emulator, it's a nuisance. If it's a phone with somebody's messages on it, it's a lot worse. That's one reason to test only on phones that hold nothing personal.

```bash
appium --address 127.0.0.1
```

```
Appium REST http interface listener started on http://127.0.0.1:4723
```

One address, and it's yours. Make it a habit. Open it up only when another computer really needs it, on a network you trust.

## Emulator, simulator, real phone

Which phone should you test on? It depends what you want to know.

| Phone | Good for | Keep in mind |
|---|---|---|
| **Emulator** (Android) | Does the login still work after today's change? | It's a whole Android system on your computer. It's free, and you can wipe it |
| **Simulator** (iPhone) | The same question, on a Mac | It's lighter, because it borrows a lot from the Mac underneath |
| **Real phone** | Does it feel fast? Does the camera work? What happens in a tunnel? | An emulator is as quick as your computer, and never has a bad day. A real phone does |
| **Rented phone** | Real phones that you don't own | Companies keep shelves full of them. Appium talks to those over the network |

Most teams use emulators for every change, and a few real phones before a release. If you only have the first, you're not doing it wrong. Just be honest about what you haven't checked.

## Other tools you'll meet

Appium isn't the only way to test a phone. The author of this course also wrote one of the others, Mobium, so keep that in mind as you read.

| Tool | What it's like | Look at it when |
|---|---|---|
| **Espresso** and **XCUITest** | Google's and Apple's. Each works on its own phones only. They're quick, and live next to the app's code | Your developers write the tests |
| **Maestro** | You write steps in a file, with no programming | You want something running in an afternoon |
| **Mobium** | One program for both phones, from the command line or Python. It's young, and there are fewer people to ask | You use Python or the command line, and want both phones |
| **Appium** | Works on both phones, in many languages, and has been around for more than ten years. It has more parts, and it leaves the waiting to you | Your team already writes Java, or you want one set of tests that can run on rented phones |

"The job ad says so" is also a perfectly good reason to learn Appium. And what you learn here about finding, waiting and checking goes with you to any of them.

## Exercise

Here's a setup broken in four ways, with the same test each time. For each message, who has the problem? The server, the driver, the phone, or the app? And what would you do?

One:

```
Could not start a new session. Possible causes are invalid address of the remote server or browser start-up failure. Connection refused
```

Two:

```
Could not find a driver for automationName 'Espresso' and platformName 'ANDROID'.
```

Three:

```
Device emulator-5999 was not in the list of connected devices
```

Four:

```
Either provide 'app' option to install 'dev.mobium.mobiumap' or consider setting 'noReset' to 'true' if 'dev.mobium.mobiumap' is supposed to be preinstalled.
```

Say who, and say what you'd do. Then get the messages yourself, with the code for this section:

```bash
cd code/section-02
./mvnw test -Dtest=BrokenTest#one
```

Do `#two`, `#three` and `#four` as well. They're always green. They print the messages, and don't check anything. You can read how each one is broken in [`BrokenTest.java`](../code/section-02/src/test/java/course/BrokenTest.java).

Better still, break your own setup. Stop the server, and run a test from chapter 1. You'll meet that message again one day, and it'll be an old friend.

<details>
<summary>Who has the problem?</summary>

The parts answer in this order. Each message means that everything above it works.

| Part | The message has this in it | Try |
|---|---|---|
| Server | `Connection refused` | Start Appium. Compare the port |
| Driver | `Could not find a driver for automationName` | `appium driver list --installed` |
| Phone | `was not in the list of connected devices` | `adb devices` |
| App | `Either provide 'app' option to install` | Install the app, or correct its name |

1. **The server.** Nobody answered the call. It isn't running, or it's at another address.
2. **The driver.** The server is there, but it doesn't know how to cook this. Install the driver you asked for, or ask for the one you have.
3. **The phone.** The server and the driver are fine, and that phone isn't there. Is the emulator on? Did it get another number today?
4. **The app.** The phone's there, and it can't find the app. Either it isn't installed, or the name's wrong. Look at the end: `mobiumap`, with one P.

So a new error isn't always bad news. Sometimes it means you've got one step further.

</details>

<!-- quiz -->

## Quiz

**1.** What does the driver do?

- A. Runs your Java
- B. Knows how to work one kind of phone
- C. Opens the network
- D. Writes the report

**2.** Two test runs on one phone both fail in odd ways. What's the likely reason?

- A. Java is out of date
- B. The app has two bugs
- C. The network is slow
- D. They're taking the phone away from each other

**3.** A test says it couldn't find a button. Where can you see exactly what it asked for?

- A. In the server's log
- B. In the app's settings
- C. In Android Studio
- D. In the pom file, under plugins

**4.** Yesterday the error was "connection refused". Today it's "was not in the list of connected devices". What happened?

- A. It got worse
- B. Nothing changed
- C. The server is running now, and the phone is the next thing to fix
- D. The app is broken

<details>
<summary>Show the answers</summary>

1. **B.** The server takes the request. The driver knows how to carry it out.
2. **D.** One phone can only do one session's work.
3. **A.** Every request and answer is written there.
4. **C.** You only hear about the phone once the server answers.

</details>

---

Next: [Finding things](03-finding-things.md)
