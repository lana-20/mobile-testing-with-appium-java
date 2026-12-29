# 9. Fingers and interruptions

A finger does more than tap, and a phone keeps interrupting. In this chapter you'll hold, drag and swipe, answer dialogs and permission questions, and check what's left when somebody leaves the app and comes back.

The code for this section is in [`code/section-09`](../code/section-09). Every example here comes from [`FingersTest.java`](../code/section-09/src/test/java/course/FingersTest.java):

```bash
./mvnw test -Dtest=FingersTest
```

## More than a tap

Java's own methods only know click. For the rest, you ask the driver directly:

<!-- part: code/section-09/src/test/java/course/FingersTest.java -->
```java
void longPress() {
    openGesture("Tap and Press");
    phone.executeScript("mobile: longClickGesture", Map.of("elementId", waitFor(AppiumBy.id("pressTarget")), "duration", 1000));
    waitForText("lastGesture", "long press");
}
```

It's called `executeScript`, but there's no script. It's the door that Appium uses for its extras. You give it a name that starts with `mobile:`, and then the details in a map: what to press, and for how long. A thousand milliseconds is one second.

How do you know it was a long press, and not a tap? The app keeps a note of the last thing it felt. Do it, and then ask the app.

There's a whole family of these on Android:

| Name | For |
|---|---|
| `longClickGesture` | Press and hold. `duration` is in milliseconds |
| `doubleClickGesture` | Two quick taps |
| `dragGesture` | Pick up at `elementId`, let go at `endX` and `endY` |
| `scrollGesture` | Move and stop. `direction` is where you want to look |
| `swipeGesture` | Move and let go. `direction` is where the finger goes |
| `flingGesture` | A hard, fast swipe |
| `pinchOpenGesture`, `pinchCloseGesture` | Two fingers, apart or together |

The driver's guide has [the full list, with all the details](https://appium.github.io/appium-uiautomator2-driver/latest/reference/execute-methods/). The iPhone's driver has [its own names](https://appium.github.io/appium-xcuitest-driver/latest/reference/execute-methods/), so this is one of the places where one test for two phones gets harder.

## Drag and drop

To drag something, you need two answers. What do I pick up? And where do I let go?

<!-- part: code/section-09/src/test/java/course/FingersTest.java -->
```java
void drag() {
    openGesture("Drag");
    var from = waitFor(AppiumBy.id("dragSource"));
    var to = phone.findElement(AppiumBy.id("dropZone")).getRect();
    phone.executeScript("mobile: dragGesture", Map.of("elementId", from,
            "endX", to.x + to.width / 2, "endY", to.y + to.height / 2));
    waitForText("lastDrag", "dropped yes");
    System.out.println(phone.findElement(AppiumBy.id("lastDrag")).getText());
}
```

`getRect` tells you where the drop zone is, and how big. Its middle is the left edge plus half the width, and the top plus half the height.

Aren't coordinates a bad idea? They are when you type them in, because those numbers belong to one phone. These came from the screen a moment ago. On another phone, the answer will be different, and still right.

The app says a lot about what it felt:

```
drag: holdBefore 838 moves 4 travel 131 holdAfter 6 dropped yes
```

The finger waited, moved, and let go in the right place. `dropped yes` is what the test checks.

If a drag doesn't work in your own app, look at the first part. Many apps want you to hold for a moment before things come loose, as you would with a real finger.

## Swipe sideways

The Pager Demo has a row of cards that goes sideways. Start at card 1 and swipe twice:

```
cards after one swipe: [card7, card8]
cards after two swipes: [card7, card8]
```

One swipe went all the way to the end of the row, and the second had nowhere left to go. If you were looking for card 3, it flew past.

A **scroll** is a finger that moves and stops. A **swipe** is a finger that lets go while it's still moving, so things keep rolling. To find something, use the calm one, and look after every step:

<!-- part: code/section-09/src/test/java/course/FingersTest.java -->
```java
void swipeToACard() {
    openDemo("Pager Demo");
    var pager = waitFor(AppiumBy.id("pager"));
    for (int i = 0; i < 8 && phone.findElements(AppiumBy.id("card3")).isEmpty(); i++) {
        phone.executeScript("mobile: scrollGesture", Map.of("elementId", pager, "direction", "right", "percent", 0.5));
    }
    waitFor(AppiumBy.id("card3")).click();
    waitForText("pagerTapped", "Card 3");
}
```

The loop has a limit. If the card isn't there at all, the test should fail, not scroll all night.

### Left or right?

With a swipe, you say where the finger goes. With a scroll, you say where you want to look. Your finger goes left, and you see what's on the right. Everybody gets that wrong once.

## Answer a dialog

A dialog stops everything until you answer. It takes a moment to show up, so wait for it, and read it before you press anything:

<!-- part: code/section-09/src/test/java/course/FingersTest.java -->
```java
void answerADialog() {
    openDemo("Dialog Demo");
    waitFor(AppiumBy.id("twoButtonBtn")).click();
    var alert = waiting().until(alertIsPresent());
    System.out.println("dialog: " + alert.getText().replace('\n', '|'));
    phone.executeScript("mobile: acceptAlert", Map.of("buttonLabel", "KEEP EDITING"));
    waitForText("dialogOutcome", "Keep");
    System.out.println(phone.findElement(AppiumBy.id("dialogOutcome")).getText());
}
```

```
dialog: Discard changes?|They will be lost.
two-button: Keep Editing
```

There's a short way to answer: accept, or dismiss. But which button is accept here? Keep editing, or discard? Don't guess when somebody's work is at stake. Name the button.

The label is in capitals because Android draws its buttons that way here, and the label is what's drawn.

Test the other button as well. Discard is the one that throws things away. If the two were ever mixed up, you'd want to be the first to know.

| You want to | Do |
|---|---|
| Read a dialog | `waiting().until(alertIsPresent()).getText()` |
| Press one button by name | `mobile: acceptAlert`, with `buttonLabel` written the way the phone shows it |
| Make Android ask for a permission again | `mobile: changePermissions`, with `action` set to `revoke` |
| Never see the permission question | `mobile: changePermissions`, with `action` set to `grant` |

## May this app use your location?

This question doesn't come from your app. It comes from Android. So it has other IDs, and once you've answered, it doesn't ask again.

A test would like the same thing every time. Appium empties the app before each session, and that brings the question back. If your project has that switched off, it won't. So take the permission away yourself, and be sure:

<!-- part: code/section-09/src/test/java/course/FingersTest.java -->
```java
void sayNoToLocation() {
    phone.terminateApp(APP);
    phone.executeScript("mobile: changePermissions", Map.of("appPackage", APP, "action", "revoke",
            "permissions", List.of("android.permission.ACCESS_FINE_LOCATION", "android.permission.ACCESS_COARSE_LOCATION")));
    phone.activateApp(APP);
    openDemo("Dialog Demo");
    waitFor(AppiumBy.id("locationBtn")).click();
    waitFor(AppiumBy.xpath("//*[contains(@resource-id, 'permission_deny')]")).click();
    waitForText("dialogOutcome", "location: denied");
}
```

The test looks for part of the ID, not for the words on the button. Those words change with the version of Android, and with the language of the phone.

Why test the no? Because everybody tests the yes. Plenty of people say no. Does your app still work for them? Does it tell them what they're missing, or does it just sit there?

Tests that don't care about the question can `grant` the permission first, and never see it.

## Go away and come back

You're writing a message. Something else pops up, so you go and look, and then you come back. Is your message still there?

<!-- part: code/section-09/src/test/java/course/FingersTest.java -->
```java
void goAwayAndComeBack() {
    openDemo("Interruption Demo");
    waitFor(AppiumBy.id("keptDraft")).sendKeys("Dear Dana");
    phone.runAppInBackground(Duration.ofSeconds(3));
    waitForText("keptDraft", "Dear Dana");
}
```

It writes something, leaves for three seconds, and comes back. It's a short test for something your users do fifty times a day.

Three seconds is kind, though. When a phone runs low on memory, it throws away apps that are waiting in the back. Then yours starts again from nothing, and that's a much harder test. You'll meet the Interruption Demo again in [the final project](13-whats-next.md).

With all eight tests in the class, the run ends like this:

```
[INFO] Tests run: 8, Failures: 0, Errors: 0, Skipped: 0
```

## A button that's clearly there

Sometimes a test can't find a button that you know is on the screen. Look at the saved picture first. Is there a dialog on top?

## Exercise

In the Dialog Demo, there's a button that opens an alert in two seconds. Press it, and nothing happens. Then a dialog says your session is about to expire.

1. Write a test that stays: press the button (`lateAlertBtn`), wait for the dialog, choose stay, and check that the app agrees.
2. In real life, nobody presses a button to get that dialog. It just comes, in the middle of some other test. What would that test's error look like? How would you find out what really happened?

One answer is `theLateDialog`, at the end of [`FingersTest.java`](../code/section-09/src/test/java/course/FingersTest.java).

<details>
<summary>Show the notes</summary>

Wait for the dialog's title, not for two seconds. A sleep of two seconds would work most of the time, and you know what that's called.

The answer finds the button with `translate`, which turns capitals into small letters. That way it matches whether the button says Stay or is drawn in capitals. Writing the word the way your phone shows it is fine, too.

As for the dialog that nobody asked for: the other test would say that it can't find its button. It would be right, and it would send you looking in the wrong place. The picture shows a dialog on top of everything. That's why you save one every time.

</details>

<!-- quiz -->

## Quiz

**1.** You want to see the card to the right. Which way does the finger swipe?

- A. Right
- B. Left
- C. Up
- D. It doesn't matter

**2.** Your app's permission question appears the first time, and never again. How do you test it every time?

- A. Buy a new phone
- B. Wait a day
- C. Press Back twice
- D. Take the permission away before the test

**3.** When are coordinates all right in a test?

- A. When you've just asked the screen for them
- B. When the phone is new
- C. When you write them down carefully
- D. Always

**4.** A dialog has two buttons, and one of them deletes work. What's the safest way to answer it?

- A. `accept()`
- B. Tap in the middle
- C. Name the button you mean
- D. Press Back

<details>
<summary>Show the answers</summary>

1. **B.** With a swipe, you name the finger's direction. With a scroll, the direction you want to look.
2. **D.** Then Android has to ask again.
3. **A.** Numbers you typed in belong to one phone. Numbers you asked for belong to this one.
4. **C.** "Accept" might be the one you don't want.

</details>

---

Next: [Web pages inside apps](10-web-pages-inside-apps.md)
