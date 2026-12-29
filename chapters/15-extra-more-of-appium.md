# 15. More of Appium

*Optional. Read the parts you need, in any order.*

You'll start Appium from Java, share tests between phones with Selenium Grid, find a button by its picture, keep an agent's work small, and bring an old project up to date.

The code for this section is in [`code/section-15`](../code/section-15).

## Start the server from Java

If starting Appium by hand in its own window has begun to annoy you, Java can do it:

<!-- part: code/section-15/src/test/java/course/OwnServerTest.java -->
```java
static void startServer() {
    var builder = new AppiumServiceBuilder()
            .withIPAddress("127.0.0.1")
            .usingAnyFreePort()
            .withArgument(() -> "--use-plugins", "images")
            .withLogFile(new File("target/appium.log"));
    if (System.getenv("APPIUM_JS") != null) {
        builder.withAppiumJS(new File(System.getenv("APPIUM_JS")));
    }
    server = builder.build();
    server.start();
    System.out.println("server running: " + server.isRunning());
}
```

`127.0.0.1` means only this computer. `usingAnyFreePort` means it never fights with an Appium you've forgotten about. The log goes into a file, so you've still got your diary.

The server starts before the first test, and stops after the last one:

```
server running: true
server running: false
```

This test also needs a plugin, which the next part explains. Install it once, and run the test. You don't have to start Appium yourself:

```bash
appium plugin install images@6.1.0
./mvnw test -Dtest=OwnServerTest
```

It expects the emulator to be `emulator-5554`. If yours has another name:

```bash
PHONE_NAME=emulator-5556 ./mvnw test -Dtest=OwnServerTest
```

Should you do this? It's handy on your own computer. On a team, it's better to keep the two apart. When the server is a separate thing, you can swap it for one that's somewhere else, and your tests don't notice.

## Find it by its looks

Some screens have nothing on their list: a game, a map, a drawing. There's a button, but only in the pixels. For those, Appium can look for a picture. That's what the images plugin is for.

`OwnServerTest` switches it on when it starts the server. If you start Appium yourself, do it like this:

```bash
appium --address 127.0.0.1 --use-plugins=images
```

The test takes a picture of the Login Demo button, and then asks where it is:

<!-- part: code/section-15/src/test/java/course/OwnServerTest.java -->
```java
var button = phone.findElement(AppiumBy.accessibilityId("Login Demo"));
var picture = Base64.getEncoder().encodeToString(button.getScreenshotAs(OutputType.BYTES));

var found = phone.findElement(AppiumBy.image(picture));
System.out.println("real: " + button.getRect().getPoint() + ", by picture: " + found.getRect().getPoint());
found.click();
```

```
real: (42, 749), by picture: (42, 749)
```

The same spot, to the pixel. The test taps what it found, and the login screen opens.

Now the bad news. That picture was a second old, from the same phone. Keep it for a month, and a new color, dark mode, a sharper screen or a different font may stop it from matching.

So it's for when there's nothing else. And if there's nothing else, that's worth a word with the developers. A blind person can't find that button either.

More: [the images plugin](https://github.com/appium/appium/tree/master/packages/images-plugin).

## A grid of phones

In [chapter 12](12-tests-that-run-without-you.md), the tests kept a list of phones and passed them around. That's fine for two. With ten, on three computers, somebody else should do it. That's [Selenium Grid](https://www.selenium.dev/documentation/grid/).

- The **hub** is the front desk. Your tests only talk to the hub.
- Each **node** stands next to one Appium, and tells the hub what kind of phone it's got.

<!-- code: code/section-15/grid/node1.toml -->
```toml
[server]
port = 6601

[node]
detect-drivers = false

[relay]
url = "http://127.0.0.1:4723"
status-endpoint = "/status"
configs = ["1", '{"platformName": "android", "appium:automationName": "UIAutomator2"}']
```

`relay` means: pass it on to Appium. `configs` says what's there: Android, one phone at a time. The second file, `node2.toml`, has its own port, and points to the second Appium.

You need the two emulators from chapter 12, and one Appium for each. Every Appium gets its own port and its own phone, and its own terminal:

```bash
appium --address 127.0.0.1 --port 4723 --default-capabilities '{"appium:udid":"emulator-5554","appium:systemPort":8201}'
```

```bash
appium --address 127.0.0.1 --port 4724 --default-capabilities '{"appium:udid":"emulator-5556","appium:systemPort":8202}'
```

Download `selenium-server-4.55.0.jar` from [Selenium's releases](https://github.com/SeleniumHQ/selenium/releases) into the `grid` folder. From there, start the hub and the nodes, again each in its own terminal:

```bash
java -jar selenium-server-4.55.0.jar hub --host 127.0.0.1
```

```bash
java -jar selenium-server-4.55.0.jar node --host 127.0.0.1 --config node1.toml
```

```bash
java -jar selenium-server-4.55.0.jar node --host 127.0.0.1 --config node2.toml
```

What changes in the tests? Nothing. `PhoneTest` has read the server's address from a variable all along:

<!-- part: code/section-15/src/test/java/course/PhoneTest.java -->
```java
var server = System.getenv().getOrDefault("APPIUM_URL", "http://127.0.0.1:4723");
```

So change the address, and run them from `code/section-15`:

```bash
APPIUM_URL=http://127.0.0.1:4444 ./mvnw test -Dtest=LoginTest,EdgesTest
```

```
[INFO] Tests run: 7, Failures: 0, Errors: 0, Skipped: 0
```

The hub shared them out:

```
node 1: 3 sessions
node 2: 4 sessions
```

You can run the Grid [in Docker](https://github.com/SeleniumHQ/docker-selenium), too. But careful. The hub is happy in a container. An Android emulator needs a Linux computer that lets it use the hardware. And an iPhone simulator can't live in there at all.

Like Appium, the Grid has no password unless you give it one. Keep it on a network you trust.

## Smaller answers for an agent

Everything an agent reads costs time, money and attention. With a phone, the big thing it reads is the page source. So ask for less:

- **One thing, by its ID.** Not "look at the screen, and tell me what's there", but "find the button with the ID `loginBtn`". One question, one short answer.
- **One job for each conversation.** An agent that's carrying around six old screens gets slower, and starts to mix them up.
- **Once you know the way, write it in Java.** Use the agent for finding its way around something new. A test doesn't read anything it doesn't need.

Fewer tools help too, and they're safer. Your agent may let you allow some tools and refuse others, so look there first. Appium MCP can cut the list on its own side, but in the version this course uses, that's marked as experimental. Don't build on it yet.

## Move an old project to Java client 11

One day, you'll be handed an older Appium project. You raise the version, and it goes red from top to bottom. Don't panic. It's mostly the same few things.

**1. Raise the version of the Java client, and get it to compile.** Change nothing else.

**2. `WebDriverWait` isn't there:**

```
package org.openqa.selenium.support.ui does not exist
```

Add Selenium's support library yourself:

<!-- part: code/section-15/pom.xml -->
```xml
<dependency>
  <groupId>org.seleniumhq.selenium</groupId>
  <artifactId>selenium-support</artifactId>
  <version>4.55.0</version>
  <scope>test</scope>
</dependency>
```

[Chapter 5](05-doing-and-waiting.md) shows where it goes.

**3. Page objects with fields that find themselves.** If they import `PageFactory` from Selenium, use the one from the Appium client, as in [chapter 8](08-a-suite-you-can-trust.md):

<!-- part: code/section-08/src/test/java/course/pages/FormPage.java -->
```java
import io.appium.java_client.support.PageFactory;
```

**4. Get one test green. Then the rest.** Nobody can find anything in a change that touches two hundred files at once.

**5. Scrolling.** `UiScrollable` still works today, but the server's log says it won't forever:

```
Google is going to remove UiScrollable and UiSelector from the UiAutomator framework, so scrolling via the '-android uiautomator' locator strategy will stop working.
```

Use `mobile: scroll`:

```java
phone.executeScript("mobile: scroll", Map.of("strategy", "accessibility id", "selector", "Table Demo", "direction", "down"));
```

This is a good job for an agent. It's boring, there's a lot of it, and you've got tests that tell you when it's wrong.

Keep these two open while you work: [what changed in the Java client](https://github.com/appium/java-client/blob/master/CHANGELOG.md), and [from Appium 3 to 4](https://appium.io/docs/en/latest/guides/migrating-3-to-4/).

<!-- quiz -->
