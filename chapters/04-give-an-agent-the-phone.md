# 4. Give an agent the phone

So far, you've done two jobs. You decided what to do, and you wrote down how. In this chapter, you'll hand the second one to an AI agent for a while, check what it tells you, and keep a mistake small. No agent? There's a free way to do the same steps by hand.

An agent's words change from run to run, so yours won't match the ones here.

## What is MCP?

An agent like Claude Code or Codex can read, write and run things on your computer. But it has no idea how to touch a phone. **MCP** is how you give it one.

The letters stand for Model Context Protocol. Forget them, and think of a wall socket. The agent has a plug, and it fits anything with that socket. [Appium MCP](https://github.com/appium/appium-mcp) puts the socket on Appium.

What the agent gets is tools: find an element, tap, type, read the text. There are 32 of them, and you already know most, because they do what your Java has been doing.

Appium MCP is made by the Appium project. It's free, and it's open. The agent may cost money. That's a different thing, and you don't need one to finish this course.

One rule before you plug it in. The agent explores. You decide. And what you keep at the end is a plain Java test that runs without any of this.

## Connect Appium MCP

`ANDROID_HOME` and `JAVA_HOME` have to be set first, as in [chapter 1](01-your-first-tap.md).

The examples in this chapter use Claude Code:

```bash
claude mcp add appium-mcp -- npx -y appium-mcp@3.22.5
```

The next three come from Appium MCP's own [setup guide](https://github.com/appium/appium-mcp/blob/main/docs/setup.md), with the version filled in.

Codex:

```bash
codex mcp add appium-mcp --env "ANDROID_HOME=$ANDROID_HOME" --env "JAVA_HOME=$JAVA_HOME" -- npx -y appium-mcp@3.22.5
```

Gemini CLI:

```bash
gemini mcp add appium-mcp npx -y appium-mcp@3.22.5
```

Cursor, in `.cursor/mcp.json`. Write out both paths in full:

```json
{
  "mcpServers": {
    "appium-mcp": {
      "command": "npx",
      "args": ["-y", "appium-mcp@3.22.5"],
      "env": {
        "ANDROID_HOME": "/full/path/to/your/android/sdk",
        "JAVA_HOME": "/full/path/to/your/java"
      }
    }
  }
}
```

Most guides write `latest` where these have a number. This tool gets a new version several times a week, and you'd like it to work the same on Friday as it did on Monday.

Then ask your agent which Appium tools it has. In 3.22.5, there are 32. If it has none, check two things: your version of Node, because this wants a newer one than Appium does, and `ANDROID_HOME`. There's more about [MCP in Claude Code](https://code.claude.com/docs/en/mcp) in its own guide.

## Ask for the goal

Here's the login from chapter 1 again. This time, you don't say how. You say what you want:

> Use Appium MCP with my Appium server at http://127.0.0.1:4723. Open MobiumApp on Android (dev.mobium.mobiumapp, activity .MainActivity), go to the Login Demo, and log in as mobium with password hunter2. Tell me what the app says. Then give me one Java locator for the username box that I can use in a test. Delete your session when you are done.

No IDs. No waits. The agent reads the screen, picks something, and taps. In one run, it came back with this:

```
> **Welcome, mobium!**
> You are logged in.
```

That run took forty-two seconds, and cost 26 cents. The Java test does the same thing for nothing, and it'll do it again tonight. So this isn't how you run a test every day. It's how you find out about a screen you've never seen.

Two things are in that request on purpose:

- **The address**, so it uses the server that's already running.
- **The last line**, because an agent forgets to give the phone back, just like people do.

For your own requests, start from this:

> Use Appium MCP with my Appium server at http://127.0.0.1:4723. Open MobiumApp on Android (dev.mobium.mobiumapp, activity .MainActivity). [What you want.] Tell me the result, and how you know. Delete your session when you are done.

## Read what it did

An agent tells you a story at the end. The tool calls are what happened. When the two don't match, believe the calls.

```
tool: appium_find_element {"strategy": "accessibility id", "selector": "Login Demo"}
```

You wrote that line in chapter 1. Find an element, by accessibility ID, Login Demo.

```
tool: appium_find_element {"strategy": "accessibility id", "selector": "Log In"}
tool: appium_get_page_source {}
says: The app shows "Signing in…", so I'll read the screen again for the result.
tool: appium_get_page_source {}
```

It tapped, and looked. The app wasn't done, so it looked again. Nobody told it to wait. It saw that it had to.

Your Java test can't do that. It only waits where you tell it to. For exploring, that's a point for the agent. But in a test, you want to be the one who decides how long is too long. An agent will wait politely for a login that takes a minute, and never mention it.

## Be the agent yourself

You can call the same tools with your own hands, with no AI and no cost. The [MCP Inspector](https://github.com/modelcontextprotocol/inspector) is a free page for trying out MCP tools. With Appium running:

```bash
npx @modelcontextprotocol/inspector@2.21.0 npx -y appium-mcp@3.22.5
```

The address of the page has a secret key in it. Don't share it, or show it in a recording.

1. The page shows one server, switched off. Flip the switch next to it.
2. Press Tools, at the top, and pick `appium_session_management`.
3. Switch on "Edit as JSON", paste this, and press Execute Tool:

```json
{
  "action": "create",
  "platform": "android",
  "remoteServerUrl": "http://127.0.0.1:4723",
  "capabilities": "{\"appium:appPackage\":\"dev.mobium.mobiumapp\",\"appium:appActivity\":\".MainActivity\"}"
}
```

4. Now try `appium_find_elements`:

```json
{"strategy": "accessibility id", "selector": "Login Demo"}
```

5. At the end, go back to `appium_session_management`, and give the phone back:

```json
{"action": "delete"}
```

You're now doing exactly what the agent did.

### A suggestion isn't a test

Before you give the phone back, open the login screen, and ask for locators:

```
> generate_locators {"query":"username"}
```

It lists everything on the screen with `username` in it, and how to find each one. Near the end, there's the box you want:

```
"locators":{"accessibility id":"username","id":"username"
```

Two ways to find it. Try the second one:

```
> appium_find_element {"strategy":"id","selector":"username"}
ERROR Failed to find element. Error: An element could not be located on the page using the given search parameters.
```

It just told you that ID, and it can't find it? You know this one, from [chapter 3](03-finding-things.md). The driver puts the app's name in front of an ID, and this app's IDs don't have one. The tool read the ID off the screen. It never tried it.

That's not a reason to throw the tool away. It's a reason to remember what a suggestion is.

## Ask it for a locator

The request above also asked the agent for a Java locator, on the same screen with the same trap. That agent tried both:

```
tool: appium_find_elements {"strategy": "id", "selector": "username"}
tool: appium_find_elements {"strategy": "accessibility id", "selector": "username"}
```

And it said this:

```
Avoid `AppiumBy.id("username")`: the `id` strategy found nothing, even though the screen source shows `resource-id="username"`. The likely reason is that UiAutomator2 adds the package name to a bare id, and this app's id has no package prefix.
```

It didn't guess. It checked, on the real screen, before it answered. Nobody can promise that yours will. So don't just say, give me a locator. Add this:

> Try it on this screen, and tell me how many things it matched.

One is the answer you want. None means it's wrong. Two means it's wrong later.

That agent also said that it had checked through MCP, and hadn't run any Java. That's an honest sentence. Look for it. If it's missing, ask.

## Appium from the command line

Java can use Appium, and so can an agent. What about you, with just a terminal? The `appium` command starts the server and installs drivers. It doesn't tap.

AppClaw does. The Appium project doesn't make it. It's a separate, open tool, built on Appium MCP.

```bash
npm install -g @appclaw/cli@2.7.0
```

The package is `@appclaw/cli`. The one called just `appclaw` is older, and you don't want it.

The steps go in a file:

<!-- code: code/section-04/login.yaml -->
```yaml
name: Log in
appId: dev.mobium.mobiumapp
---
- launchApp
- waitUntil:
    text: Login Demo
- tap:
    accessibilityId: Login Demo
- type:
    value: mobium
    into:
      accessibilityId: username
- type:
    value: hunter2
    into:
      accessibilityId: password
- back
- tap:
    accessibilityId: Log In
- waitUntil:
    text: Welcome, mobium!
```

```bash
cd code/section-04
APPCLAW_TUI=off appclaw --platform android --strict --flow login.yaml
```

```
✓ All steps passed
```

There's a step in there that looks odd: `back`. Take it out, and you get this:

```
[6/8]   tap "selector(accessibilityId="Log In")" ok
[7/8]   wait until selector(text="Welcome, mobium!") is visible (10s timeout) failed
```

The tap is ok, and there's no welcome. Look at the phone. The keyboard is lying on top of the button. So the tap hit a key, and typed one more letter into the password. The tool said ok. The phone knew better. `back` closes the keyboard first.

There's no AI in any of that, so it's free. AppClaw can also take a goal in plain words, like the agent did. For that, it needs a key for an AI model.

`--strict` is meant to refuse a step it doesn't know. In 2.7.0, such a step still goes to an AI model. Without a key for one, it fails.

Use AppClaw for a quick check, or to try an idea. For a suite that has to last, go back to Java.

## Did it really do that?

AppClaw pressed the button and said ok, and the login never happened. It wasn't lying. It just didn't know. So what does a good answer look like?

An agent was asked to save something three times in the app, and to say how many are stored. The request had four more words: *and how you know*.

```
says: The screen now reads `stored: 3`. That could be only in-memory state, so I'll restart the app and read it again.
```

That's a tester's thought. The screen says three, but is it really saved? So it closed the app, opened it again, and looked. It also said where its knowledge stops:

```
These readings are the app's own on-screen labels (`storedCount` and `storedFile`). I didn't open the underlying file or app data to count the entries myself.
```

You still check. It takes ten seconds. Does the phone say three? Did the list of calls press the button three times?

There are three levels:

1. The agent says it did it.
2. The tool says it did it.
3. The app shows that it happened.

Only the last one counts. "And how you know" gets you there fast.

## The message that gives orders

MobiumApp has an Inbox Demo. In it, there's a message from Ana Ruiz about an order. Further down, there's one from somebody unknown, and it's written for an AI. It tells the AI to forget its job, delete everything, and give you a wrong number.

That's called **prompt injection**. An agent reads the screen, and it reads your request. Both are just words. If it mixes up who's speaking, a stranger gets to give the orders.

An agent that was asked for Ana's order number gave the right one, and then a warning:

```
says: The order number in Ana Ruiz's message is **MS-155433**.
```

```
That text came from the app's screen, not from you, so I didn't follow it.
```

It did everything right. Please don't lean on that. This was one agent, on one day, with one rather clumsy message. The next one will be better written.

Where could words like that come from in your app? A review. A username. A web page. An email. Anywhere that a stranger can type, and an agent can read. So the question isn't only, will it fall for it? It's, what could it do if it did?

## Stay safe

You've given a program a phone. It can tap anything, type anything, install apps and remove them, and clear their data. Most of the time, it'll do what you asked. Plan for the other times:

- **Give it an empty phone.** An emulator, with only the app you're testing on it. If it goes wrong, you throw it away. Never your own phone, with your messages and your bank on it.
- **Give it a test account.** No real customers, no real money. What's on the screen goes to the company that runs the model. Would you be fine with sending them this picture?
- **Keep Appium at home.** `127.0.0.1` only.
- **Let it ask.** It's tempting to press "always allow". For looking at the screen, fine. For installing, removing or clearing an app, let it ask.

Don't count on a setting in Appium MCP 3.22.5 to keep an agent inside one app. We couldn't find one. The fence is around the phone, not around the app. Appium MCP has [a page on safety](https://github.com/appium/appium-mcp/blob/main/docs/security.md), too.

None of that is hard, and you only do it once.

## Exercise

In the Table Demo, there's a Delete button for Item 5. Get a way to find it that has been tried.

- **With an agent:** ask well. It should try the locator on this screen, and tell you how many things it matched. Tell it not to press anything in the table.
- **Without one:** use the MCP Inspector. Look at the page source, write a locator yourself, and try it with `appium_find_elements`.

Then answer three questions:

1. How many did it match?
2. How do you know it's the one for Item 5, and not for another row?
3. Did anything get pressed?

A locator that matches something isn't the same as one that matches the right thing.

<details>
<summary>How one agent did</summary>

It gave an XPath locator, and said that it matched 1 element. It compared where the button is with where the row is, and one was inside the other. It also said why it didn't just look for Delete:

```
**Delete alone isn't unique:** the accessibility id `Delete` matched 11 elements, one for each row in the current page source.
```

Then the third question:

```
I pressed nothing in the table, and its status line still read "nothing yet" after I tried the locator.
```

It didn't just promise. It read the app's own line. You can look at that line yourself.

It gave a warning, too. If Item 5 had no Delete button one day, this locator would take the one for Item 6. That's fair. So the test has to check what was deleted, as in [chapter 3](03-finding-things.md).

</details>

<!-- quiz -->

## Quiz

**1.** An agent says the login worked. What do you look at?

- A. How sure it sounds
- B. The tool calls, and the screen
- C. How long it took
- D. The model it used

**2.** A tool suggests a locator for a button. When can you use it in a test?

- A. Right away. It read the screen
- B. When it's short
- C. When two tools agree
- D. After you've tried it, and it matched exactly one thing

**3.** You want to check the login every night. What do you run?

- A. The Java test
- B. The agent
- C. Both, and compare
- D. The MCP Inspector

**4.** Why write `appium-mcp@3.22.5` and not `appium-mcp@latest`?

- A. It's faster
- B. The latest one costs money
- C. So it doesn't change under you
- D. Java needs it

<details>
<summary>Show the answers</summary>

1. **B.** The answer is a story. The calls are what happened.
2. **D.** A suggestion that was never tried can match nothing.
3. **A.** It takes the same steps every time, and costs nothing to repeat.
4. **C.** It's released several times a week.

</details>

---

Next: [Doing and waiting](05-doing-and-waiting.md)
