# 11. The phone around the app

Your app lives on a phone that turns, rings, travels and loses its network. In this chapter you'll make all of that happen from Java, and put the phone back the way you found it.

The code for this section is in [`code/section-11`](../code/section-11).

## Before you start

You need a second app, a small practice shop called [Morpho Market](https://github.com/mobiumdev/morpho-market). You have it already if you did [chapter 7](07-write-a-test-with-an-agent.md). If not:

```bash
curl -LO https://github.com/mobiumdev/morpho-market/releases/download/v1.0.0/MorphoMarket-android.apk
adb install -g MorphoMarket-android.apk
```

Open the Location Demo in the practice app once, by hand. Google may ask about Location Accuracy. Press "Turn on". It asks once per phone, and covers the screen until you do.

Then run the two test classes:

```bash
./mvnw test -Dtest=AroundTest
./mvnw test -Dtest=ShopTest
```

`ShopTest` ends with one red test, `sideways`. That's a real bug in version 1.0.0 of the shop. More about it below.

## The phone, in Java

| | |
|---|---|
| Stop the app, and keep its data | `phone.terminateApp(APP)` |
| Open it again | `phone.activateApp(APP)` |
| Empty it, permissions too | `mobile: clearApp`, with `appId` |
| Leave it for a while | `phone.runAppInBackground(Duration.ofSeconds(3))` |
| Open a link in it | `mobile: deepLink`, with `url` and `package` |
| Turn the phone | `phone.rotate(ScreenOrientation.LANDSCAPE)` |
| Go somewhere else | `phone.setLocation(new Location(48.8584, 2.2945))`, north first, then east |
| Ring it, emulator only | `mobile: gsmCall`, with `phoneNumber` and `action` |
| Network off and on | `mobile: setConnectivity`, with `wifi` and `data` |

**Whatever you change, change it back in a `finally`.**

## Stop it, or empty it

You can stop an app, empty it, or take it off the phone. They sound alike, and they leave very different things behind.

<!-- part: code/section-11/src/test/java/course/AroundTest.java -->
```java
void startEmpty() {
    phone.executeScript("mobile: clearApp", Map.of("appId", APP));
    phone.activateApp(APP);
    waitFor(AppiumBy.accessibilityId("Login Demo"));
}
```

<!-- part: code/section-11/src/test/java/course/AroundTest.java -->
```java
void stoppingKeepsYourThings() {
    startEmpty();
    openDemo("Storage Demo");
    waitFor(AppiumBy.id("saveOneMoreBtn")).click();
    waitForText("storedCount", "stored: 1");
    phone.terminateApp(APP);
    phone.activateApp(APP);
    openDemo("Storage Demo");
    waitForText("storedCount", "stored: 1");
    startEmpty();
    openDemo("Storage Demo");
    waitForText("storedCount", "stored: 0");
}
```

Stopping an app is like closing a book. The words are still in it. Clearing wipes its memory: logins, settings, drafts, and permissions too. The app thinks it's the first day of its life. Appium does the same for you at the start of each session.

| To test | Do |
|---|---|
| That something's been saved | Stop the app, and open it again |
| Something from nothing | Clear it |
| An update | Install the new version on top of the old one, and don't clear anything |

The last one is what happens to your users, and it's where the surprises are.

## A link that sets the scene

A **deep link** is an address that goes straight into an app, the way a link in an email opens your order. The shop has them. The practice app doesn't.

Every shop test wants an empty cart to start with. You could open the cart and take things out one by one. Or you do this:

<!-- part: code/section-11/src/test/java/course/ShopTest.java -->
```java
void aLinkEmptiesTheShop() {
    addAMug();
    System.out.println("before: " + cart());
    openLink("mobiumshop://reset");
    waitFor(AppiumBy.accessibilityId("Cart, 0 items"));
    System.out.println("after: " + cart());
}
```

```
before: Cart, 1 item
after: Cart, 0 items
```

`openLink` is one line around `mobile: deepLink`:

<!-- part: code/section-11/src/test/java/course/ShopTest.java -->
```java
void openLink(String url) {
    phone.executeScript("mobile: deepLink", Map.of("url", url, "package", SHOP));
}
```

The app's own developer decided what reset means, so it's quicker and safer than anything you could click together.

That's the idea to keep. Do the thing you're testing through the screen, like a person would. Do everything else the shortest way you can. If a test is about paying, don't make it click through signing up.

But links are doors, and strangers can use them. So test a bad one, too:

```
wrong link: Not a bug: banana
```

It says no, politely. That's what you want. If your app has no links, ask for one, and say it's for testing.

## Turn it sideways

People turn their phones, mostly by accident, in bed. In Java, it's one line. First, the practice app:

```
our app: Screen rotation cannot be changed to ROTATION_270 after 2000ms. Is it locked programmatically?
```

Yes, it is. That app only stands upright. Nothing's broken. Somebody decided it. So before you test what happens when an app turns, ask if it should.

Now the shop. Put a mug in the cart, go to the checkout, type a name, and turn the phone:

<!-- part: code/section-11/src/test/java/course/ShopTest.java -->
```java
void sideways() {
    addAMug();
    waitFor(AppiumBy.id("viewCart")).click();
    waitFor(AppiumBy.id("checkoutBtn")).click();
    waitFor(AppiumBy.id("ship_pickup")).click();
    waitFor(AppiumBy.id("continueDelivery")).click();
    waitFor(AppiumBy.id("field_name")).sendKeys("Ada Lovelace");
    System.out.println("upright: " + phone.manage().window().getSize());
    try {
        phone.rotate(ScreenOrientation.LANDSCAPE);
        System.out.println("sideways: " + phone.manage().window().getSize()
                + ", screen: " + waitFor(AppiumBy.id("screenTitle")).getText());
        assertEquals("Ada Lovelace", waitFor(AppiumBy.id("field_name")).getText());
    } finally {
        phone.rotate(ScreenOrientation.PORTRAIT);
    }
}
```

```
upright: (1080, 2400)
sideways: (2400, 1080), screen: Morpho Market
```

It turns. But look at the screen: Morpho Market is the front page of the shop. You were at the checkout, halfway through your address, and now you're back where you started. The last check looks for the name, and can't even find the box. So this test is red, and it should be. The bug has been fixed since, but it was in a real version.

Why does that happen? When you turn a phone, Android often throws the screen away and builds a new one. If nobody saved what was on it, it's gone. It's one of the oldest bugs on Android, and you can find it with one line of Java.

## Somewhere else in the world

Let's go to Paris:

<!-- part: code/section-11/src/test/java/course/AroundTest.java -->
```java
void paris() {
    allowLocation();
    openDemo("Location Demo");
    waitFor(AppiumBy.id("coords"));
    phone.setLocation(new Location(48.8584, 2.2945));
    waitForText("coords", "48.858");
    System.out.println(phone.findElement(AppiumBy.id("coords")).getText());
}
```

```
48.858400,2.294508
```

That's the Eiffel Tower, as far as this phone's concerned. The first number is how far north, and the second is how far east. Mix them up, and you're in the sea near Somalia.

- The app needs permission, so the test grants it first with `mobile: changePermissions`. Then no question pops up.
- The phone keeps telling the app where it is, so it can take a moment before the new place arrives. Wait for the number, as you'd wait for anything else.

What would you test with this? A shop that doesn't deliver to where you are. Prices in the wrong money. A map, when you're standing right on a border.

## The phone rings

You're halfway through a message, and your mother calls. It's the oldest interruption there is, and people still forget to test it:

<!-- part: code/section-11/src/test/java/course/AroundTest.java -->
```java
void thePhoneRings() {
    openDemo("Interruption Demo");
    waitFor(AppiumBy.id("keptDraft")).sendKeys("Dear Dana");
    phone.executeScript("mobile: gsmCall", Map.of("phoneNumber", "5551234567", "action", "call"));
    phone.executeScript("mobile: gsmCall", Map.of("phoneNumber", "5551234567", "action", "cancel"));
    waitForText("keptDraft", "Dear Dana");
}
```

The phone rings, and then whoever it was gives up. After that, the question is always the same: what did I have before, and do I still have it? Here the message is still there, so the test passes.

This only works on an emulator, which has a pretend phone line. For a real phone you'd need a second phone, and a friend.

A list for interruptions: a call, a message that slides in at the top, an alarm, a low battery, and the person switching to something else and forgetting about you for an hour.

## No network

You step into an elevator, and your phone goes quiet. What does the app do?

<!-- part: code/section-11/src/test/java/course/AroundTest.java -->
```java
void noNetwork() {
    phone.executeScript("mobile: setConnectivity", Map.of("wifi", false, "data", false));
    try {
        System.out.println("network: " + phone.executeScript("mobile: getConnectivity", Map.of("services", List.of("wifi", "data"))));
        logIn("mobium", "hunter2");
        assertEquals("Welcome, mobium!", waitFor(AppiumBy.id("welcomeText")).getText());
    } finally {
        phone.executeScript("mobile: setConnectivity", Map.of("wifi", true, "data", true));
    }
}
```

Wifi off, and mobile data off. Before you believe it, ask:

```
network: {wifi=false, data=false}
```

Then the test logs in, and it works. The practice app doesn't talk to any server. It checks the password right there, on the phone. In your own app, the same test should end quite differently: a clear message, a button to try again, and nothing lost.

The most important part is the `finally`. If the check fails and nobody switches the network back on, every test after this one fails too, for a reason that isn't theirs.

If you think the network is still off, bring it back by hand:

```bash
adb shell svc wifi enable
adb shell svc data enable
```

## Exercise

This one starts on paper. Think of an app you know well, perhaps the one you wrote questions about in [chapter 1](01-your-first-tap.md). Pick one thing people do in it that would really hurt to lose. For each row, write what *should* happen, not what does happen:

What would hurt most to lose? ______________________

| | What should happen |
|---|---|
| Stopped halfway | |
| Turned sideways | |
| In another country | |
| A call comes in | |
| No network | |

An empty box is a question for your team. Those are often the most useful thing on the page.

Want more rows? My [mobile app testing checklist](https://www.daisyladybug.com/blog/mobile-testing-checklist/) has twelve things to look at, and you can tick them off in your browser as you go.

Then do one in Java, on the practice app. Save something in the Storage Demo, switch the network off, stop the app, and open it again. Is it still there? Leave the phone the way you found it.

One answer is `yourTurn`, at the end of [`AroundTest.java`](../code/section-11/src/test/java/course/AroundTest.java).

<details>
<summary>Show an example plan</summary>

For an app that sells train tickets, what would hurt is paying and not getting the ticket.

- **Stopped halfway:** when you open it again, it should say whether you paid.
- **A call comes in:** nothing changes.
- **No network, right after you press pay:** it mustn't say failed, because maybe it didn't. It should say that it's checking, and that you shouldn't press again.
- **In another country:** which time does it show for the train? That's not a test yet. It's a question for the team, and it's better to ask it today than on the platform.

And your Java: is your `finally` there? Is the network really back on? Look at the top of the phone, and check.

</details>

<!-- quiz -->

## Quiz

**1.** You want to check that a saved item is still there tomorrow. What do you do to the app in between?

- A. Clear it
- B. Remove it
- C. Stop it, and open it again
- D. Turn it sideways

**2.** Appium says the rotation can't be changed, and asks if it's locked. What do you do first?

- A. Ask the team if the app is meant to turn
- B. Reinstall Appium
- C. Try ten times
- D. Report a bug in the phone

**3.** A test switches the network off, and its check fails. Nothing switches it back on. What happens next?

- A. Nothing
- B. The app fixes it
- C. JUnit turns it on
- D. The tests after it fail, for a reason that isn't theirs

**4.** Your app has a link that empties the cart. When should a test use it?

- A. Never. It isn't what users do
- B. To get ready, when the test is about something else
- C. Only on an iPhone
- D. To check that the Remove button works

<details>
<summary>Show the answers</summary>

1. **C.** Clearing wipes what you're trying to find.
2. **A.** Staying upright may be a decision, and then it's a rule to test.
3. **D.** Put things back in a `finally`.
4. **B.** Test one thing through the screen, and set up everything else the short way.

</details>

---

Next: [Tests that run without you](12-tests-that-run-without-you.md)
