# 13. What's next

You've got all the parts. In this chapter you'll test an app against its rules with nobody helping, tell the team if it can ship, and write a bug report that a developer can use.

The code for this section is in [`code/section-13`](../code/section-13).

## Five habits

There were a lot of moments in this course where something said it was fine, and it wasn't. Each one left a habit.

| What happened | The habit |
|---|---|
| We asked for Delete on Item 3, and it pressed the one for Item 1 | Count your matches, and check which one you got |
| We clicked a button that was under a panel, and Appium was happy | After you do something, ask the app what changed |
| We logged in with a wrong password, and the test stayed green | See every test fail once |
| A test passed only when another one went first | Start from a place you know, and clean up after yourself |
| An agent can tell you that it's done | Look at what it did, and keep a test that works without it |

They're all the same habit. Don't take somebody's word for it. Not Appium's, not the agent's, not a green line's. Go and look.

## Your final project

A new version of the practice app is ready. Tomorrow, it goes out. The team gives you one page with five rules, and asks: can we ship it?

1. When you log out, the password box is empty again.
2. On the form, choosing one thing never changes another.
3. In the OTP Demo, the screen with the six-digit code, three wrong codes lock it.
4. A code works once.
5. If the phone asks for a permission while you're writing, nothing you've written is lost.

Write one test for each rule. Give each a name that says the rule. Use an agent to look around if you like, but the tests have to run without it. And every test has to fail once, for a reason you chose.

`PhoneTest` in `code/section-13` gives you the usual start. The OTP Demo wants to send notifications, so allow that first:

```java
phone.executeScript("mobile: changePermissions", Map.of("appPackage", APP, "action", "grant",
        "permissions", List.of("android.permission.POST_NOTIFICATIONS")));
```

Then write three sentences for the team:

- Can we ship it? ______________________
- I checked ______________________
- I didn't check ______________________

The app doesn't keep all five rules.

### Compare your answer

Stop here until you've tried. One answer is in [`FinalTest.java`](../code/section-13/src/test/java/course/FinalTest.java). It ends in red, because the app breaks one rule:

```bash
./mvnw test -Dtest=FinalTest
```

<details>
<summary>Show which rule is broken, and why (spoiler)</summary>

```
[ERROR] Tests run: 5, Failures: 1, Errors: 0, Skipped: 0
org.opentest4j.AssertionFailedError: expected: <Dear Sam> but was: <lost draft>
```

Four rules hold, and rule five doesn't. The test wrote "Dear Sam" in the second box of the Interruption Demo. Afterward the words were gone, and the box was back to its hint, "lost draft".

<!-- part: code/section-13/src/test/java/course/FinalTest.java -->
```java
assertEquals("Dear Dana", phone.findElement(AppiumBy.id("keptDraft")).getText());
assertEquals("Dear Sam", phone.findElement(AppiumBy.id("lostDraft")).getText());
```

There are two boxes on that screen. If you only tested the first, you've got five green tests, and a bug on its way to your users. The rule said *nothing* you've written. So you have to write in everything.

Rule three has a trap, too. After one wrong code, the app says you have two left. If you only check that it's locked at the end, you'll miss it when it locks after two.

Three sentences for the team could be:

> No, not yet, because the second box on the Interruption screen loses its text when Android asks a question. I checked the five rules on one Android 16 emulator. I didn't check an iPhone, a real phone, or an older Android.

**The bug report** for it, using the shape in the next part:

- **Title:** Text in the second box is lost after a permission question
- **Steps:** 1. Open the Interruption Demo. 2. Write "Dear Sam" in the second box. 3. Press the button that asks for permission.
- **I expected:** Dear Sam. **I got:** an empty box.

</details>

The sentence about what you didn't check can feel like admitting something. It isn't. It's what makes people believe the first two.

## Write it down, so somebody fixes it

You've found a bug. It isn't fixed yet. Between those two, there's a piece of writing.

What people often send is "This screen doesn't work. Please check." The developer opens it, and it works, because they don't know what to do to break it. Send this instead:

```
Title: [what is lost or wrong, and when]

Steps
1. [from the first screen]
2.
3.

I expected:
I got:

Phone:            Android version:            App version:
Picture:
```

- **The title** says who loses what.
- **The steps** are numbered, and start from the first screen.
- **What you expected, and what you got**, side by side.
- **The place:** which phone, which Android, which version of the app.
- **The picture**, because you save one now.

Before you send it, follow your own steps by hand, exactly as they're written. If it doesn't happen, you've left something out, and it's better that you find out than they do.

An agent can write a nice report for you. It can also add a step that never happened. So the last check is still yours.

## Where you go from here

You came in with a bit of Java. Now you have tests that you've seen fail, a suite that people can read, and an agent that works for you, and not the other way round.

- **Got a spare test phone, or a Mac?** [Chapter 14](14-extra-real-phones-and-iphones.md) shows what changes on real phones and iPhones.
- **Need something unusual?** [Chapter 15](15-extra-more-of-appium.md) covers finding a picture on the screen, and phones on another computer.
- **When Appium changes, and it will,** read [Appium's guides](https://appium.io/docs/en/latest/) and [what changed in the Java client](https://github.com/appium/java-client/blob/master/CHANGELOG.md). The versions in this course are the ones at the end of 2026.

## Exercise

Take an app you use, or the one your team makes. Pick the one thing in it that must never break. Write one test for it. See it fail. And run it again tomorrow.

One test that somebody believes is worth more than two hundred that nobody looks at.

<!-- quiz -->

## Quiz

**1.** Four of your five tests are green. What do you tell the team?

- A. "Eighty percent ready"
- B. "Ship it"
- C. Which rule is broken, who it hurts, and what you didn't check
- D. Nothing, until it's five

**2.** A rule says "nothing you've written is lost". The screen has two boxes. What do you test?

- A. Both boxes
- B. The first box
- C. The bigger box
- D. That the screen opens

**3.** What makes a bug report quick to fix?

- A. A strong title
- B. The word "urgent"
- C. A guess at the cause
- D. Steps that somebody else can follow and see it happen

**4.** An agent wrote your bug report. What do you do before you send it?

- A. Make it longer
- B. Follow its steps by hand
- C. Ask the agent if it's right
- D. Send it

<details>
<summary>Show the answers</summary>

1. **C.** They have to decide, and a number doesn't help them.
2. **A.** "Nothing" means all of it.
3. **D.** A developer has to see it before they can fix it.
4. **B.** It may have added a step that never happened.

</details>

---

Next: [Real phones and iPhones](14-extra-real-phones-and-iphones.md)
