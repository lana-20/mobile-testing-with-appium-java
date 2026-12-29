# 5. Doing and waiting

You can find things now. In this chapter, you'll type, tick and tap, and wait for the result without guessing. You'll also see Appium press the wrong thing and call it a success.

The examples are in [`code/section-05`](../code/section-05):

```bash
cd code/section-05
./mvnw test -Dtest=WaitingTest
```

## Type and clear

A quick guess before you start. You type "mob", and then you type "ium". What's in the box?

<!-- part: code/section-05/src/test/java/course/WaitingTest.java -->
```java
box.sendKeys("mob");
box.sendKeys("ium");
```

```
typed twice: ium
```

Only the second half. If you've tested websites with Selenium, you'd have said "mobium", and you'd have been right, over there. It's the same method, with the same name. On Android, it replaces what was in the box.

That's worth remembering when you bring habits from another tool: look. And if a test must work on both phones, clear the box first. Then you don't have to care.

<!-- part: code/section-05/src/test/java/course/WaitingTest.java -->
```java
box.clear();
box.sendKeys("ladybug");
```

And the keyboard? When Appium types like this, it usually doesn't open one. When you tap into a box yourself, it does, and it covers half of the screen. You saw what that did in [chapter 4](04-give-an-agent-the-phone.md). If you need it gone, use `phone.hideKeyboard()`.

## Is it ticked?

You want a box to be ticked, so you tap it. But a tap doesn't mean "on". It means "the other way round". If it was ticked already, you've just switched it off.

So look first:

<!-- part: code/section-05/src/test/java/course/WaitingTest.java -->
```java
if (!"true".equals(box.getAttribute("checked"))) {
    box.click();
}
```

`checked` is something the phone tells you about the box. It comes back as text, so you compare it with the word "true". With `"true"` in front, it doesn't matter if the answer is empty.

The Form Demo prints what it believes at the bottom of the screen. Here it is after running that code twice in a row, without leaving the screen:

```
notify=true terms=false plan=free theme=light
notify=true terms=false plan=free theme=light
```

With two plain taps, the second line would say `notify=false`.

This works on switches, too. The round ones, where you pick one of three, just need a tap. You can't switch those off by tapping again.

## The class that isn't there

To wait for things, you need a class called `WebDriverWait`. Every guide uses it. So you copy the line into a new project, and Java says this:

```
package org.openqa.selenium.support.ui does not exist
```

You didn't do anything wrong. That class was never part of Appium. It belongs to Selenium. For years, the Appium client brought it along, so nobody noticed. Since version 11, it doesn't. So ask for it yourself, in the dependencies in your `pom.xml`:

<!-- part: code/section-05/pom.xml -->
```xml
<dependency>
  <groupId>org.seleniumhq.selenium</groupId>
  <artifactId>selenium-support</artifactId>
  <version>4.55.0</version>
  <scope>test</scope>
</dependency>
```

The code for this course already has it. It's worth knowing because of who else makes this mistake. The Java example that ships with Appium MCP, the one an agent gets when it asks how to write Java, gives this same error. So an agent can hand you code that looks perfect and doesn't compile. Now you know what to say to it.

## Wait for one thing

Log in, and ask for the welcome message straight away:

<!-- part: code/section-05/src/test/java/course/WaitingTest.java -->
```java
phone.findElement(AppiumBy.id("welcomeText"));
```

```
too soon: An element could not be located on the page using the given search parameters.
```

It isn't there yet. The app takes about a second to sign in.

Plenty of people fix this with a sleep. Three seconds, just to be safe. On a good day, you've wasted two. On a bad day, three isn't enough.

This is better. It's in `PhoneTest.java`:

<!-- part: code/section-05/src/test/java/course/PhoneTest.java -->
```java
WebDriverWait waiting() {
    return new WebDriverWait(phone, Duration.ofSeconds(10));
}

WebElement waitFor(By target) {
    return waiting().until(visibilityOfElementLocated(target));
}
```

Wait until you can see it. For ten seconds at most.

```
waited: 987 ms
```

Ten was the limit. It took one. It looks twice a second, and stops as soon as it's happy.

That's the difference. A sleep is a guess about time. A wait is a question about the app.

### What are you waiting for?

These all go inside `waiting().until(...)`, and come from `ExpectedConditions`:

| Wait until | Use |
|---|---|
| you can see it | `visibilityOfElementLocated(AppiumBy.id("welcomeText"))` |
| it says something | `textToBePresentInElementLocated(AppiumBy.id("formState"), "theme=dark")` |
| it's gone | `invisibilityOfElementLocated(AppiumBy.id("loginError"))` |
| it can be pressed | `elementToBeClickable(AppiumBy.id("loginBtn"))` |
| a dialog is open | `alertIsPresent()` |

"Can be pressed" means it's visible and switched on. It doesn't notice something lying on top.

## Two kinds of waiting

Chapter 1 used a different line:

<!-- part: code/section-01/src/test/java/course/FirstTapTest.java -->
```java
phone.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
```

That's an **implicit** wait. You say it once, and from then on, every time something can't be found, Appium keeps looking for ten seconds. It's easy, and it got you started. But it has two problems:

- **It's slow when you want something to be gone.** Is the error message away? Appium looks for it, doesn't find it, and keeps looking for ten seconds, just in case.
- **It can only wait for a thing to exist.** Not for a text to change. Not for a button to wake up.

The other kind is `waitFor`. It's called **explicit**, because you say what you're waiting for, right where you need it.

You could use both. Please don't. One waits inside the other, the times add up in ways you don't expect, and Selenium's own guide warns about it. From here on, there's no implicit wait in the course's code.

## Wait until it stops moving

Things slide in on a phone. If you tap a button while it's moving, you can miss. The Motion Demo has one that takes two seconds to arrive. Start it, and tap it at once:

```
moving: Ignoring: tapped 2628ms after replay
```

The app has a stopwatch. The tap came about two and a half seconds after the start, and nothing in the test waits between the two. So who did?

The Android driver. Before it looks at the screen, it lets things go quiet. By default, it gives them up to ten seconds.

Most of the time, that's a gift. Then one day, you meet a screen that's never quiet. A video. A little advert that keeps spinning. Now every single step takes ten seconds, and nobody knows why. If that happens to you, give it less time, in milliseconds:

```java
phone.setSetting("waitForIdleTimeout", 1000);
```

And then the waiting is your job again. The rule stays the same. Don't count on luck, and don't add a sleep. Know who is waiting, and for what.

## Something's in the way

The Obstruction Demo has a button under a panel. You can't press it with your finger, because the panel's on top. What will Appium do?

<!-- part: code/section-05/src/test/java/course/WaitingTest.java -->
```java
waitFor(AppiumBy.id("fullTarget")).click();
```

No error. The test goes on. Then it asks the app what it felt:

```
covered: 1: cover fullCover
```

It felt a touch on the cover. The button never knew.

Appium found the button on its list, worked out where the middle was, and touched that spot. It's a real touch, so it landed on whatever was on top. `click()` means "I touched the middle of it". You heard "the button was pressed". Those are two different sentences.

You can't switch this off, but you can stop trusting it. After every click that matters, ask the app what changed. A new screen, a new text, something that's gone.

And if something was in the way, don't just work around it. Your users have the same finger.

## The element went stale

Find a row, and keep it. Then refresh the screen, so new rows come in. Then press the one you kept.

<!-- part: code/section-05/src/test/java/course/WaitingTest.java -->
```java
var row = waitFor(AppiumBy.id("busyRowA"));
phone.findElement(AppiumBy.id("busyRefresh")).click();
```

```
old row: StaleElementReferenceException
```

Stale, like old bread. When Appium finds something, it gives you a ticket for that exact thing. The app threw the old rows away and made new ones. They look the same, but your ticket is for one that's gone.

The fix is to look again:

<!-- part: code/section-05/src/test/java/course/WaitingTest.java -->
```java
phone.findElement(AppiumBy.id("busyRowA")).click();
```

```
found again: row A, generation 2: current
```

So keep the directions, and not the ticket. In Java, that means keeping the `By`, and finding the thing right when you need it. [Chapter 8](08-a-suite-you-can-trust.md) builds on that.

Some people catch this error and try again until it works. That hides it. The screen changed, and your test didn't know. That's worth understanding first.

## Surprises on Android

| You do | What happens |
|---|---|
| `sendKeys` twice | The second replaces the first. Use `clear()` first if the test also runs on an iPhone |
| `click()` on a covered button | It presses what's on top, and reports no error |
| `click()` on a ticked box | It's switched off. Look at `checked` first |
| Keep an element, and refresh the screen | `StaleElementReferenceException`. Keep the `By`, and find it again |

## Exercise

Use the Form Demo. The line at the bottom has the ID `formState`. No sleeps, please.

1. Turn on Email me, pick the Team plan, and turn on dark mode. Then check the whole line at the bottom. Not just one word of it.
2. There's a box you can't write in. Its ID is `readOnlyField`. Find out from Java, without typing, that it's locked.
3. Take out your wait, and run the test five times. Does it still pass? If it does, was that luck, or is there a reason? You've got everything you need to answer that.

Stuck, or finished? Compare with `yourTurn` at the end of [`WaitingTest.java`](../code/section-05/src/test/java/course/WaitingTest.java), and with [`NoWaitTest.java`](../code/section-05/src/test/java/course/NoWaitTest.java) for the third one.

<details>
<summary>What to notice in the answers</summary>

- **Wait for the last thing you did, then check the whole line.** Why all of it? Because of `terms`. You never touched it, and it should still say false. A check on the thing you didn't touch finds bugs that nobody was looking for.
- **Don't try to type in the locked box.** Ask it `isEnabled()`. It answers `false`.
- **It can pass without the wait.** The form changes at once, and the driver lets the screen settle before it looks. So it isn't luck, but it's a loan. The day somebody saves that form to a server first, the test starts failing now and then. The wait costs you nothing. Leave it in.

</details>

<!-- quiz -->

## Quiz

**1.** On Android, a box says "Ana". You call `sendKeys("Bo")`. What does it say now?

- A. AnaBo
- B. Bo
- C. BoAna
- D. Ana

**2.** Your wait has a limit of 10 seconds, and the message shows up after 1. How long do you wait?

- A. About 1 second
- B. 10 seconds
- C. 11 seconds
- D. It depends on the phone's battery

**3.** `click()` gave no error. What do you know?

- A. The button was pressed
- B. The next screen is open
- C. Nothing was in the way
- D. The middle of the button was touched, or whatever lay on top of it

**4.** You get a `StaleElementReferenceException`. What happened?

- A. The phone went to sleep
- B. The ID is wrong
- C. The app replaced the thing you were holding
- D. Appium stopped

<details>
<summary>Show the answers</summary>

1. **B.** It replaces the text. Clear first if the test must also run on an iPhone.
2. **A.** It stops as soon as the answer is yes.
3. **D.** Ask the app what changed.
4. **C.** Find it again, right before you use it.

</details>

---

Next: [Your first test](06-your-first-test.md)
