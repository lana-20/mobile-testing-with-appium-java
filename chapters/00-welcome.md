# Mobile test automation with Appium, Java and MCP

Learn to test phone apps with Appium and Java, and with an AI agent as your helper. By the end of this chapter, you'll know what you need, where the course is going, and where to look first when something breaks.

## Is this for you?

Yes, if you can read a little Java. If you've written a class with a couple of methods in it, that's enough. You don't need to know testing, or Appium, or anything about AI.

A few more things you don't need:

- **A real phone.** You'll make one that lives on your computer.
- **An iPhone.** Android is the main path. The iPhone steps are optional, and they need a Mac.
- **A paid AI agent.** Whenever the course uses one, you can read what it did, and there's a free way to do the same steps yourself.

## Why write the test at all?

Picture the same login, done twice on the same phone.

First, a Java program does it, using a tool called Appium. It tries a wrong password. Then it logs in. Then it tries a name that's too short. Each time, it checks what the app says:

```
[INFO] Tests run: 3, Failures: 0, Errors: 0, Skipped: 0
```

Then an AI agent does it. There's no program. Somebody asked it to log in, in plain English, and it got in, too.

So why would you still write the Java? Because of tomorrow. The program will do the same thing tomorrow, and it'll tell you when the app has changed. The agent will do something. Probably the right thing.

In this course, you'll use both. The agent helps you explore. You decide what matters. And what you keep is a test that runs without the agent.

## Where the course is going

| Chapters | What happens |
|---|---|
| [1](01-your-first-tap.md) | You get one tap to work |
| [2](02-how-appium-works.md) and [3](03-finding-things.md) | You see what Appium is doing, and how to find things on a screen |
| [4](04-give-an-agent-the-phone.md) | An agent gets the phone |
| [5](05-doing-and-waiting.md) and [6](06-your-first-test.md) | You learn to wait properly, and write real tests |
| [7](07-write-a-test-with-an-agent.md) | The agent writes a test, and you take it apart |
| [8](08-a-suite-you-can-trust.md) to [12](12-tests-that-run-without-you.md) | You build a whole set of tests that people believe |
| [13](13-whats-next.md) | You finish with a project of your own |

Most chapters have a folder with code, such as [`code/section-01`](../code/section-01). Run it, and then change something. Change a word, take out a line, and guess what happens before you look. You learn very little from code that works the first time.

## Meet the app, like a tester

You'll practice on [MobiumApp](https://github.com/mobiumdev/mobium-app), a small app made for testing. You'll install it in [chapter 1](01-your-first-tap.md).

One of its screens is called Form Demo. It has a few boxes to tick, three plans, and a switch for dark mode. You press them, and they change. Somebody who made this would say it works.

A tester starts asking:

- If I pick a plan, does my tick stay?
- If I leave and come back, what's still there?
- If I turn on dark mode, is it dark everywhere, or just here?

Another screen, the Interruption Demo, has two boxes to write in. What if the phone asks you something while you're in the middle of a sentence?

Those questions come in three kinds:

1. Does it do what it should?
2. What does it do when I get it wrong?
3. What does it do when the phone gets in the way?

Most people only test the first kind.

## When something goes wrong

Something will break. With Appium, there are three places it can happen, and it saves a lot of time to ask which one first.

| Place | What to look at |
|---|---|
| Your test | The first line of the error, then the first line below it that names your own file. Skip everything else |
| The server | The window where Appium runs. It writes down everything it was asked to do, and what the phone answered. Find the last arrow going in, `-->`, and the answer to it, `<--` |
| The phone | The screen. Is there a message? Is it still starting? Is it on a different screen from the one in your head? |

You'll read a server log in [chapter 2](02-how-appium-works.md). And you'd be surprised how often it's the phone.

A busy computer makes a slow phone, and a slow phone fails tests that are fine. If things fail that passed a minute ago, close something heavy, and try again before you change any code.

Compare versions, too. The ones this course uses are listed in [chapter 1](01-your-first-tap.md#versions). For anything else, there are [Appium's own guides](https://appium.io/docs/en/latest/).

## Exercise

Pick an app you use. You don't need any tools, just a piece of paper. Write one question of each kind:

1. Does it do what it should?
2. What does it do when I get it wrong?
3. What does it do when the phone gets in the way?

Keep the paper. You'll want it in [chapter 11](11-the-phone-around-the-app.md).

<!-- quiz -->

## Quiz

**1.** Why keep a Java test, when an agent can do the same login?

- A. Java is faster to write
- B. Agents can't log in
- C. It checks the same thing the same way every time
- D. The app needs it

**2.** Which question is about the phone getting in the way?

- A. Is the total right?
- B. What happens to my message if a call comes in?
- C. What if I leave the box empty?
- D. Can I choose two plans?

**3.** Five tests that passed a minute ago all fail. You changed nothing. What do you check first?

- A. The phone, and how busy your computer is
- B. The Java code
- C. The Appium version
- D. The app's code

<details>
<summary>Show the answers</summary>

1. **C.** You want to notice when the app changes, not when the agent does.
2. **B.** The others would be the same on a website.
3. **A.** When everything fails at once, look at what they share.

</details>

---

Next: [Your first tap](01-your-first-tap.md)
