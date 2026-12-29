# 7. Write a test with an agent

In this chapter, an agent writes a test, and you're the one who reads it. You'll learn to ask well, to spot the shortcuts, and to find out which bugs the test would miss. You can follow along without an agent: the test it wrote is in [`code/section-07`](../code/section-07).

## Get the shop

You'll test Morpho Market, a small practice shop. With your emulator running:

```bash
curl -LO https://github.com/mobiumdev/morpho-market/releases/download/v1.0.0/MorphoMarket-android.apk
adb install -g MorphoMarket-android.apk
```

The setup is already done. In [chapter 6](06-your-first-test.md), a class called `PhoneTest` opened the app before each test and closed it after. [`ShopTest`](../code/section-07/src/test/java/course/ShopTest.java) is the same idea, for the shop. It opens an empty shop, and it has `waitFor` in it. A new test can build on that.

## A good request

Here's a lazy request:

```
Write a Java test for the cart.
```

To be fair, the agent did well with it. It wandered around the shop, and came back with five tests. They're in [`FirstTryTest.java`](../code/section-07/src/test/java/course/FirstTryTest.java). But it had to guess everything the request didn't say. It guessed which version of the Java client to use, and it guessed an old one:

```
`io.appium:java-client:9.4.0`
```

This project is on version 11. And it wrote all the setup again, because nobody told it about `ShopTest`.

A careful request has four parts:

> **Do this on the phone, with Appium MCP:** [the steps, one by one].
>
> **Then write a JUnit test in Java. Build on:** [your class, and the helpers in it]. Use the versions in this pom.xml: [paste it].
>
> **I don't want:** sleeps, coordinates, XPath, or empty catch blocks.
>
> **At the end, tell me:** what would make each test fail, and what you didn't check.

For the cart, the steps were: put a mug in the cart, change how many, and take it out again.

The last part is the one people leave out. It's also the one that will find a hole, further down.

Give it the rules yourself, such as "ten at most". If it finds them out from the app, it will also believe the app's bugs.

## From a visit to a test

With the careful request, the agent put a mug in the cart, and read what changed:

```
says: The mug was added: the cart tab's description went from "Cart, 0 items" to "Cart, 1 item". Next I'm opening the cart.
```

It pressed plus. It pressed minus. And at one mug, minus asks a question, which it didn't expect:

```
says: At quantity 1, − opens a "Remove Wait For It Mug?" dialog instead of removing the line. I'll check Cancel first, then confirm the removal.
```

That's what you're paying for. If it had written the test from what it knows about shops, it would've missed that dialog. It went and looked. And what it saw went into a test:

<!-- part: code/section-07/src/test/java/course/CartTest.java -->
```java
waitFor(AppiumBy.id("lineMinus_mug")).click();
waitFor(AppiumBy.id("removeCancel")).click();
expect("lineQty_mug", "1");
```

Minus, cancel, and there's still one. The request said `By`, so the agent wrote `By`. The rest of the course says `AppiumBy`, so that's the one thing I changed.

But notice what kind of test this is. It says, the app should do what it did today. If there's a bug in there today, the test will now protect it. An agent can tell you what the app does. Only a person can tell you what it should do.

## Read it before you run it

You've got a page of Java that you didn't write. Don't run it yet. Once it's green, you won't read it any more. Nobody does.

Open [`CartTest.java`](../code/section-07/src/test/java/course/CartTest.java), and ask four questions.

**1. Can I say what each test is for?** The names help. `removingTheMugAsksFirstThenEmptiesTheCart` is one you could read to your manager.

**2. What does it check? Did I work out the expected value myself?**

<!-- part: code/section-07/src/test/java/course/CartTest.java -->
```java
expect("sumTotal", "$48.00");
waitFor(AppiumBy.accessibilityId("Cart, 3 items"));
```

Three mugs, at sixteen dollars. Forty-eight. And the little number on the tab. Those are things a customer would notice. Do the sum yourself. Don't let the agent mark its own homework.

**3. Does it wait, or does it hope?** It uses `waitFor`, and a helper that waits for a text. Good.

**4. What isn't here?** That's the hard one, because you can't see it. But the request asked, so the agent said:

```
- **Limits:** I didn't go above 3, so I don't know if there is a maximum or a stock limit.
```

Keep that line. You'll need it.

## The code that doesn't compile

This agent's code compiled the first time. Yours may not. An agent learned to write Java from what's on the internet. Most of the Appium code out there is years old, and Appium has changed a lot. So it writes what was right, once.

You've seen this one, in [chapter 5](05-doing-and-waiting.md):

```
package org.openqa.selenium.support.ui does not exist
```

Here's a sneakier one. It's from the first try. It compiles, and it works:

<!-- part: code/section-07/src/test/java/course/FirstTryTest.java -->
```java
return AppiumBy.androidUIAutomator("new UiSelector().resourceId(\"" + id + "\")");
```

But `UiSelector` is on its way out. Appium's log says so. Today it's fine, and one day, all of it stops at once.

What do you do? Send back the whole error, and your `pom.xml` with it. Then the agent can see which versions you have. Don't describe the problem in your own words. The error is better at it.

And if it fixes the problem by adding a library you've never heard of, stop, and look it up first. Does it really exist? Who makes it? You're about to run it on your computer.

## Shortcuts to send back

An agent wants to finish the job. If you say, make it pass, it'll find a way. Send it back if you see:

| Shortcut | Why it's bad |
|---|---|
| A sleep | Something was slow, so it waits for five seconds. It's a guess |
| A tap on a pair of numbers | It tapped where the button was. On your phone. Today |
| A check that got softer | It used to say "equals $48.00". Now it says "contains a dollar sign", or "isn't empty". It's easy to miss, because it looks like a small change |
| An empty `catch` | If the check fails, nothing happens. It's the test that can't fail, with extra steps |
| A library you've never heard of | Send it back until you've looked it up |

So when an agent repairs a test, don't read the test. Read what changed. Ask one thing about each line: does this make the test better at finding bugs, or better at being green?

You can stop a lot of this before it happens. Say what you don't want, in the request.

## Break it on purpose

Now run it:

```bash
cd code/section-07
./mvnw test -Dtest=CartTest
```

```
[INFO] Tests run: 3, Failures: 0, Errors: 0, Skipped: 0
```

All green. Which bugs can it catch? Morpho Market has bugs built in, and a switch for each of them. Nothing on the screen tells you when one is on. Each test switches all the bugs off before it starts, and `BUG` turns one on. Leave out `BUG`, and the shop is well again. There's a list in [the shop's README](https://github.com/mobiumdev/morpho-market/tree/v1.0.0).

**First bug.** When you take things out, the little number on the cart tab doesn't go down.

```bash
BUG=stale-badge ./mvnw test -Dtest=CartTest
```

```
[ERROR] Tests run: 3, Failures: 0, Errors: 2, Skipped: 0
```

Two tests go red. They waited for the number to change, and it never did. Well done, agent.

**Second bug.** You should be able to buy ten of something, and no more. With this one on, you can buy eleven.

```bash
BUG=qty-eleven ./mvnw test -Dtest=CartTest
```

```
[INFO] Tests run: 3, Failures: 0, Errors: 0, Skipped: 0
```

All green. The bug is right there, and nobody noticed. Or did they? Remember the line you kept: "I didn't go above 3, so I don't know if there is a maximum". It told you exactly where the hole was, before you fell in.

Your own app has no switch for bugs. But you can break something for a minute. Change the price in the test. Take out the step that presses plus. If it stays green, you've found your hole.

## Write your rules down

You don't want to say "no sleeps" every single day. So write it down once. Most agents read a file with your rules each time they start. Claude Code reads [`CLAUDE.md`](https://code.claude.com/docs/en/memory). Many others read [`AGENTS.md`](https://agents.md).

Here's the one for this project:

<!-- code: code/section-07/CLAUDE.md -->
```md
# Rules for these tests

- Tests extend `ShopTest`. Find elements with `AppiumBy.id` first, then `AppiumBy.accessibilityId`.
- Never use `Thread.sleep`, coordinates, or an empty `catch`. Wait for the thing itself.
- Use the versions in `pom.xml`. Ask before you add a library.
- Expected values come from me, not from the app. If you don't know what is right, ask.
- Never weaken or delete a check to make a test pass. Show me the failure instead.
- End with what you did not check.
```

It says how to build, what to stay away from, and how to be honest with you.

Copy it, and keep only what has really gone wrong for you. If there are fifty rules in there, the three that matter get lost. When the agent makes a mistake twice, add a line.

A rule isn't a lock. The agent will follow them most of the time. So you still read what comes back. But there'll be a lot less to send home.

## Exercise

Close the hole. Nobody checks that you can't buy eleven.

1. Write the test that catches it, with an agent or without. Call it `MyLimitTest`, and build on `ShopTest`. Use the page for the mug, not the cart. There's a plus button there, and a number beside it. Look at it first. What happens when you get to ten?
2. Prove it, both ways. It has to be green with the bug off, and red with the bug on:

```bash
./mvnw test -Dtest=MyLimitTest
BUG=qty-eleven ./mvnw test -Dtest=MyLimitTest
```

If you use an agent, tell it the rule: ten at most. Don't let it find out from the app. Why does that matter here, of all places?

Stuck, or finished? Compare with [`LimitTest.java`](../code/section-07/src/test/java/course/LimitTest.java). Don't open it before you've tried.

<details>
<summary>What to notice in the answer</summary>

- **It has two checks.** The number says ten, and the plus button is switched off.
- **The second check has words at the end.** They're for the day it fails. Without them, you'd only see "expected false, but was true". With the bug on, it says:

```
org.opentest4j.AssertionFailedError: Plus still works at 10 ==> expected: <false> but was: <true>
```

- **You had to tell the agent the rule because of the bug.** If the switch had been on, it would have gone to the shop, counted to eleven, and written a test that says eleven is right. Green, forever, and wrong.

So that's how you split the work. The agent finds its way, and does the typing. You bring the rules, and the doubt.

</details>

<!-- quiz -->

## Quiz

**1.** An agent looks at your app and writes a test from what it sees. What can't it know?

- A. Which buttons there are
- B. What the total says
- C. How to write Java
- D. What the app is supposed to do

**2.** An agent "fixed" your red test. What do you read first?

- A. Its summary
- B. What changed in the test
- C. The app's code
- D. The time it took

**3.** All of an agent's tests are green, with a bug switched on. What does that mean?

- A. The bug is harmless
- B. The switch is broken
- C. No test looks at that part
- D. The agent lied

**4.** What's the most useful thing to ask for at the end of a request?

- A. "Tell me what you did not check"
- B. "Be careful"
- C. "Use the latest version"
- D. "Make it pass"

<details>
<summary>Show the answers</summary>

1. **D.** If there's a bug today, the test will protect it.
2. **B.** A softer check also turns a test green.
3. **C.** Green only covers what the tests check.
4. **A.** It shows you where to look next.

</details>

---

Next: [A suite you can trust](08-a-suite-you-can-trust.md)
