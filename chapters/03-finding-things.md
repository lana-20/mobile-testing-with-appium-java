# 3. Finding things

You look at a screen and see a button. Appium sees a list. In this chapter, you'll read that list, choose names that will still work next month, and catch Appium when it quietly picks the wrong thing.

The examples are in [`code/section-03`](../code/section-03). With the phone and the server running:

```bash
cd code/section-03
./mvnw test -Dtest=FindingTest
```

## See what Appium sees

`phone.getPageSource()` asks the phone for the whole list. Here's part of one line out of many. It's the username box:

```
<android.widget.EditText index="9" package="dev.mobium.mobiumapp" class="android.widget.EditText" text="username" content-desc="username" resource-id="username"
```

It's long, but only three parts matter today:

| Part | What it is |
|---|---|
| `content-desc` | What a screen reader says |
| `resource-id` | The name the developer gave it |
| `text` | What's written on it |

Three names for one box. The rest of this chapter is about which one to pick.

Where does the list come from? The phone keeps it for people who can't see the screen. So when something is missing from it, that's not only your problem. Somebody using a screen reader can't find it either.

### Appium Inspector

You don't have to read the list in a terminal. [Appium Inspector](https://github.com/appium/appium-inspector/releases) is a free program that shows a picture of the phone next to the list, and you click on what you want. It has its own [guide](https://appium.github.io/appium-inspector/latest/).

Start Appium first. In the Inspector, use host `127.0.0.1`, port `4723` and path `/`, and these capabilities:

```json
{
  "platformName": "Android",
  "appium:automationName": "UiAutomator2",
  "appium:appPackage": "dev.mobium.mobiumapp",
  "appium:appActivity": ".MainActivity"
}
```

End its session before you run a test. One phone, one session.

## The name for a screen reader

You've used this one since your first tap:

<!-- part: code/section-01/src/test/java/course/FirstTapTest.java -->
```java
phone.findElement(AppiumBy.accessibilityId("Login Demo")).click();
```

On Android, the **accessibility ID** is the `content-desc`, the words that a screen reader says. It's quick, and it's usually easy to read. And if it's there, somebody thought about blind users, which is a good sign for the app.

The weak spot is that people hear it. It's real language. If the app gets translated into Spanish, the name changes, and your test can't find Login Demo any more. So it's a fine choice for an app in one language. For anything else, or for text that marketing likes to change, you want a name nobody sees.

The iPhone has an accessibility ID, too, but there it means something else. If the developer gave the button an ID, you get that, and not the words. So don't expect the same line to work on both. [Chapter 14](14-extra-real-phones-and-iphones.md) shows you.

## The name from the developer

<!-- part: code/section-01/src/test/java/course/LoginTest.java -->
```java
phone.findElement(AppiumBy.id("loginBtn")).click();
```

That's the **resource ID**. A developer wrote it, and users never see it. You can translate the app, move the button, or paint it green, and it's still `loginBtn`. It's also the only one on the screen:

```
loginBtn matches: 1
```

That number is the thing to care about. One. Not zero, and not two.

### Ask your developers for IDs

What if there's no ID? Ask: "Could you put a test ID on these buttons?" In most apps, it's one short line for each. It takes them ten minutes, and it saves you hours of clever tricks. A lot of testers never ask. They think it's their job to manage without. It isn't.

This is what it's called in their world:

| The app is made with | They add |
|---|---|
| React Native | `testID` |
| Android views | `android:id` |
| Jetpack Compose | `Modifier.testTag`, with `testTagsAsResourceId` switched on |
| UIKit or SwiftUI | An accessibility identifier |
| Flutter | `Semantics(identifier: ...)` |

## AppiumBy.id finds nothing, and you can see the ID

The list says the box has the ID `username`. You ask for the ID `username`. And you get nothing:

```
usual setting: 0
```

Here's why. In older Android apps, an ID has the app's name in front of it, like a surname. So the driver tries to help. You say `username`, and it goes looking for `dev.mobium.mobiumapp:id/username`.

But MobiumApp is made with React Native, and its test IDs come without a surname. The driver is looking for somebody who doesn't exist. One line switches the help off:

<!-- part: code/section-03/src/test/java/course/PhoneTest.java -->
```java
phone.setSetting("disableIdLocatorAutocompletion", true);
```

```
setting turned on: 1
```

That line has been in your login test since chapter 1. Look at the list first. If the IDs there have no `your.app.name:id/` in front, you need it. If they do, you don't.

Remember this one. In the [next chapter](04-give-an-agent-the-phone.md), an AI tool is going to walk right into it.

## When two things match

What does Appium do when your words fit two things? The login screen has a heading that says "Log in", and a button that says "Log In". This looks for anything that contains "Log ":

<!-- part: code/section-03/src/test/java/course/FindingTest.java -->
```java
var words = AppiumBy.xpath("//*[contains(@text, 'Log ')]");
System.out.println("matches: " + phone.findElements(words).size());
System.out.println("findElement took: " + phone.findElement(words).getText());
```

```
matches: 2
findElement took: Log in
```

It took the first one, and said nothing about the second. That's the heading. If you tapped it, nothing would happen, and Appium would tell you the tap was fine.

There are two methods, and one letter between them:

- `findElement` gives you the first match.
- `findElements` gives you all of them, so you can count.

So count while you're choosing a name:

```java
phone.findElements(AppiumBy.id("loginBtn")).size()
```

If it's more than one, your name isn't good enough yet. Do it once. You don't have to leave it in the test.

## The button in this row

The Table Demo is a list of thirty items. Each row has a Delete button, and they all have the same ID. You want to delete Item 3.

A first try might be: find Item 3, go up to its row, and take the Delete in there.

<!-- part: code/section-03/src/test/java/course/FindingTest.java -->
```java
phone.findElement(AppiumBy.xpath("//*[@text='Item 3']/..//*[@resource-id='rowDelete']")).click();
```

It reads well. You'll find lines like it all over the internet.

```
asked for Item 3, got Delete: Item 1
```

It deleted the wrong one, with no error. Why? Because there is no row. You see one on the screen, but on Appium's list, everything sits side by side in one long table. Going up leads to the whole table, and the first Delete in there belongs to Item 1.

So say it another way. Start at Item 3, and take the next Delete after it:

<!-- part: code/section-03/src/test/java/course/FindingTest.java -->
```java
phone.findElement(AppiumBy.xpath("//*[@text='Item 3']/following-sibling::*[@resource-id='rowDelete'][1]")).click();
```

This time it's right. How do you know? Because the app writes down what it did, and the test reads it:

<!-- part: code/section-03/src/test/java/course/FindingTest.java -->
```java
assertEquals("Delete: Item 3", phone.findElement(AppiumBy.id("tableOutcome")).getText());
```

Without that last line, the first version would have been green.

## Not on the screen yet

The Table Demo is on the home screen, a bit further down. Count it before you scroll:

```
Table Demo before: 0
```

On Android, what isn't on the screen usually isn't on the list. As far as the phone's concerned, it isn't there yet. So ask the driver to scroll until it is:

<!-- part: code/section-03/src/test/java/course/PhoneTest.java -->
```java
phone.executeScript("mobile: scroll", Map.of("strategy", "accessibility id", "selector", name, "direction", "down"));
```

In words: go down, and stop when you see this name. You write it once, in a helper called `openDemo`, and never look at it again.

In older guides, you'll find something called `UiScrollable` for this. It still works, but Google is taking it away, and Appium's own log warns you about it.

What you shouldn't do is swipe three times and hope. Three swipes is right on your phone today. On a smaller one, it's four. Say what you're looking for, not how far it is.

## XPath, and which name to use

XPath is a way of giving directions through the list. It's the only one that can say next to, or after, or inside. When all you have is a word and a button beside it, nothing else will do. That's what you needed in the table.

But it depends on how the screen is built. Move one thing, and the directions are wrong. The worst kind is what tools make for you when you ask them to copy a path: third box, in the second box, in the first box. It works until anybody changes anything.

So here's the order:

| Try | In Java | It breaks when |
|---|---|---|
| 1. The developer's ID | `AppiumBy.id("loginBtn")` | Somebody renames it |
| 2. Accessibility ID | `AppiumBy.accessibilityId("Login Demo")` | The words change, or get translated |
| 3. XPath, short, starting from words | `AppiumBy.xpath("//*[@text='Item 5']/following-sibling::*[@resource-id='rowDelete'][1]")` | The screen is built differently |

If you write an XPath with more than two steps in it, stop, and go and ask for an ID.

### Read more

[Finding elements with robust locator strategies](https://www.daisyladybug.com/blog/locators/) is my longer guide to choosing locators, for Selenium and Appium. It also covers the iPhone's class chains and predicates.

Its examples are in Python. In Java, `AppiumBy.ACCESSIBILITY_ID` becomes `AppiumBy.accessibilityId(...)`. It also puts the accessibility ID first, because one name can then work on Android and iPhone. This course starts with the developer's ID, because users never see it and translation doesn't change it.

## Exercise

Write two new tests, next to the ones in `FindingTest.java`:

1. Log in, find the button that logs you out, and press it. Then prove you're out. Print the page source to find the button's name, and don't use XPath.
2. Open the Table Demo, and delete Item 5. Check that the app agrees.

For each name you choose, say why. What would have to change in the app for it to break? If the answer is "somebody has to rename it on purpose", you've chosen well.

Stuck, or finished? Compare with `yourTurn` at the end of [`FindingTest.java`](../code/section-03/src/test/java/course/FindingTest.java).

<details>
<summary>What to notice in the answers</summary>

- The proof that you're out is the username box. If it's back, you're out. Don't check that a tap worked. Check where you ended up.
- The table does need XPath, because every Delete looks the same. But it's short, and it starts with Item 5, which is how you'd say it to a friend.
- Did you count, and take the fifth Delete? It works today. Then somebody adds a row at the top, and your test deletes their work.

</details>

<!-- quiz -->

## Quiz

**1.** The list shows `resource-id="username"`, and `AppiumBy.id("username")` finds nothing. What's a likely reason?

- A. The box is hidden
- B. The driver is adding the app's name in front
- C. Java needs a restart
- D. IDs only work on an iPhone

**2.** `findElement` fits three things on the screen. What do you get?

- A. An error
- B. All three
- C. The one in the middle
- D. The first one, with no warning

**3.** The app is about to be translated into four languages. Which name keeps working?

- A. The developer's ID
- B. The text
- C. The accessibility ID
- D. An XPath with the text in it

**4.** Your test deletes a row and stays green. How do you know it was the right row?

- A. The tap didn't fail
- B. The XPath looks right
- C. The app says which one it deleted, and the test checks it
- D. It worked last time

<details>
<summary>Show the answers</summary>

1. **B.** Turn on `disableIdLocatorAutocompletion`, or write the full ID.
2. **D.** Use `findElements` and count while you choose a name.
3. **A.** Users never see it, so nobody translates it.
4. **C.** A wrong tap doesn't raise an error.

</details>

---

Next: [Give an agent the phone](04-give-an-agent-the-phone.md)
