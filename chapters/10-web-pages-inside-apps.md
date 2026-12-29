# 10. Web pages inside apps

Some screens in an app are really web pages. In this chapter you'll learn to spot one, step into it, work there, and step safely back out.

The code for this section is in [`code/section-10`](../code/section-10).

## What a WebView is

Open the WebViews screen in the practice app. The bar at the top belongs to the app. Everything below it is a web page. It's a browser without an address bar, sitting inside the app like a picture in a frame. It's called a **WebView**.

You'll meet them a lot: help pages, terms and conditions, and very often the part where you pay, because it's the same page that the website uses.

How can you tell?

- Hold your finger on some text. If it behaves like a web page, it probably is one.
- Print the page source. If something has WebView in its class, that's the frame.
- Best of all, ask the team. They know.

It matters because a web page has a different kind of list. Outside, there are buttons with resource IDs. Inside, there's HTML. Appium can work with both, but not at the same time. You have to say which world you're in.

## Get the right ChromeDriver

When you step into the page, UiAutomator2 steps aside and [ChromeDriver](https://developer.chrome.com/docs/chromedriver/) takes over. It's the same tool that people use to test websites in Chrome.

It's picky. It wants to match the version of the browser inside the phone. If they don't match, you get a message that says no Chromedriver was found.

You can let Appium fetch the right one. For this section, start Appium like this:

```bash
appium --address 127.0.0.1 --allow-insecure=uiautomator2:chromedriver_autodownload
```

Why is it called insecure? Because you're allowing a program to download another program and run it. On your own computer, for your own tests, that's a fair deal, if you know you've made it. On a shared server, put the right file there yourself, and leave this off.

The front part, `uiautomator2:`, gives the permission to one driver, not to all of them.

Then run the tests:

```bash
./mvnw test -Dtest=WebTest
```

```
[INFO] Tests run: 3, Failures: 0, Errors: 0, Skipped: 0
```

## Step into the page

Appium calls the worlds **contexts**. First ask which ones there are, then step in:

<!-- part: code/section-10/src/test/java/course/WebTest.java -->
```java
void stepInAndOut() {
    openDemo("WebViews");
    waitFor(AppiumBy.id("webviewBtn")).click();
    waitFor(AppiumBy.id("webview"));
    waiting().until(p -> phone.getContextHandles().contains(PAGE));
    System.out.println("contexts: " + phone.getContextHandles());
    phone.context(PAGE);
    System.out.println("link: " + phone.findElement(By.cssSelector("a")).getText());
    System.out.println("app's back button, from inside: " + phone.findElements(By.cssSelector("#backBtn")).size());
    System.out.println("AppiumBy.id in a page: " + assertThrows(InvalidArgumentException.class,
            () -> phone.findElement(AppiumBy.id("backBtn"))).getMessage().lines().findFirst().orElse(""));
    phone.context("NATIVE_APP");
    System.out.println("app's back button, from outside: " + phone.findElements(AppiumBy.id("backBtn")).size());
}
```

```
contexts: [NATIVE_APP, WEBVIEW_dev.mobium.mobiumapp]
link: Learn more
app's back button, from inside: 0
AppiumBy.id in a page: invalid argument: invalid locator
app's back button, from outside: 1
```

`NATIVE_APP` is where you've been all along. The other one is the page, and it's named after the app. It isn't there until the page has loaded, so the test waits for it.

Inside, you use what web testers use: CSS selectors. Two things may surprise you:

- **The app's own Back button is gone.** It's right there on the screen, but from inside the page, it doesn't exist. When something you can clearly see can't be found, ask yourself which side of the glass you're on.
- **`AppiumBy.id` doesn't work at all.** ChromeDriver doesn't take that kind of request. Use a CSS selector with a hash sign in front of the ID.

| | Outside, the app | Inside, the page |
|---|---|---|
| Go there | `phone.context("NATIVE_APP")` | `phone.context("WEBVIEW_dev.mobium.mobiumapp")` |
| Find by ID | `AppiumBy.id("backBtn")` | `By.cssSelector("#theId")` |
| Find by test ID | `AppiumBy.id("backBtn")` | `By.cssSelector("[data-testid=fText]")` |
| `executeScript` | Appium's extras, `mobile: ...` | Real JavaScript |

## Fill in a form, and come back out

This page has a box to write in, and a tick:

<!-- part: code/section-10/src/test/java/course/WebTest.java -->
```java
void fillInAWebForm() {
    openDemo("WebViews");
    waitFor(AppiumBy.id("webformBtn")).click();
    waitFor(AppiumBy.id("formWebview"));
    waiting().until(p -> phone.getContextHandles().contains(PAGE));
    phone.context(PAGE);
    try {
        phone.findElement(By.cssSelector("[data-testid=fText]")).sendKeys("hello web");
        phone.findElement(By.cssSelector("[data-testid=fCheck]")).click();
        assertEquals("hello web", phone.executeScript("return formState().text"));
        assertEquals(true, phone.executeScript("return formState().checked"));
    } finally {
        phone.context("NATIVE_APP");
    }
    phone.findElement(AppiumBy.id("backBtn")).click();
    waitFor(AppiumBy.id("webformBtn"));
}
```

`data-testid` is a name that a developer put there for tests, and that users never see. In CSS, it goes in square brackets.

In here, `executeScript` really does run a script. This page has a small function of its own, `formState`, that says what it thinks happened. Yours may not. Then read a text on the page, as always.

The important bit is the `finally`. If you forget to step out, the next line looks for the app's Back button inside the page, and you know how that ends. In a `finally`, it happens even if a check fails. **Go in, do one job, come out.**

If you test pages like this a lot, give them a [page object](08-a-suite-you-can-trust.md) of their own, and let it do the stepping in and out.

## Two pages on one screen

One screen of the app shows two web pages, one above the other. How many contexts would you expect?

```
contexts: [NATIVE_APP, WEBVIEW_dev.mobium.mobiumapp]
```

One web context, not two. The app has one web world, and both pages live in it, like two tabs in the same browser. In Java, they're called windows:

<!-- part: code/section-10/src/test/java/course/WebTest.java -->
```java
waiting().until(p -> phone.getWindowHandles().size() == 2);
var titles = new TreeSet<String>();
for (var page : phone.getWindowHandles()) {
    phone.switchTo().window(page);
    titles.add(phone.findElement(By.cssSelector("h1")).getText());
}
```

```
pages: [Plain page, Second page]
```

Don't take the first one because it's the one at the top. Nothing promises that they come in that order. Go in, look at the heading, and decide. It's the same lesson as `findElement`: when there are two, don't take whichever comes first.

## What the message tells you

| It says | It means |
|---|---|
| `invalid argument: invalid locator` | You're inside a page, and used `AppiumBy.id` |
| `no such element`, for something you can see | You may be on the wrong side. Print `phone.getContext()` |
| `No Chromedriver found` | Start Appium with the option above |
| Only `NATIVE_APP` in the list | The page hasn't loaded, or the app doesn't let anyone look inside |

For the last one, ask your developers: "Could we have a test build with WebView debugging on?" On Android, that's `WebView.setWebContentsDebuggingEnabled(true)`.

## Exercise

Open the WebViews screen, and then the web form.

1. Step into the page, write your name in the box, and check that the page has it.
2. Step out, and press the app's Back button. Check that you're on the screen before.
3. Now do it wrong on purpose. Leave out the step out, and look at the message. Which error is it?

And a question to think about. Say the page is your shop's payment page, and it belongs to a bank. How much of it would you test? Whose bugs would you find?

<details>
<summary>Show the notes</summary>

One and two are `fillInAWebForm`, with your name in it. The proof that you're back is a button that only that screen has, `webformBtn`.

Three: if you stayed inside and asked for the button by its ID, you got `invalid argument: invalid locator`, not the message about nothing being found. If you ever see that one, check two things. Am I inside a page? And am I using `AppiumBy.id`?

As for the bank, test up to the glass, and just after it. Do we send the right amount? When the bank says yes, do we say thank you? When it says no, can people try again? What happens inside is the bank's job.

</details>

<!-- quiz -->

## Quiz

**1.** You can see the app's Back button, and Appium says there are none. What's the likely reason?

- A. The button is broken
- B. The phone is slow
- C. You're still inside the web page
- D. The ID has a surname

**2.** An app shows two web pages at once. What do you usually find?

- A. One web context with two windows
- B. Two web contexts
- C. No contexts at all
- D. One context for each word

**3.** Why does Appium call the ChromeDriver download insecure?

- A. ChromeDriver has a virus
- B. It needs your password
- C. It's an old word for slow
- D. It lets a program download another one and run it

**4.** Inside a page, how do you find the element with the ID `total`?

- A. `AppiumBy.id("total")`
- B. `By.cssSelector("#total")`
- C. `AppiumBy.accessibilityId("total")`
- D. You can't

<details>
<summary>Show the answers</summary>

1. **C.** From inside the page, the app doesn't exist.
2. **A.** Both pages live in the app's one web world.
3. **D.** It's off until you decide that's fine on this computer.
4. **B.** The page is driven by ChromeDriver, which doesn't take Appium's ID requests.

</details>

---

Next: [The phone around the app](11-the-phone-around-the-app.md)
