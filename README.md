# Mobile test automation with Appium, Java and MCP

A free course on testing phone apps with [Appium](https://appium.io), Java and JUnit, with help from AI agents. It has short videos, written chapters, code you can run, and one practice app. You don't need any testing experience, a phone, or a paid AI agent.

**[Watch the videos](https://www.daisyladybug.com/courses/mobile-testing-with-appium-java/)** · **[Start reading](chapters/00-welcome.md)** · [Practice app](https://github.com/mobiumdev/mobium-app)

## Run it

[Chapter 1](chapters/01-your-first-tap.md) sets up a phone on your computer, Appium and the practice app. Then, with the phone and Appium running:

```bash
cd code/section-01
./mvnw test -Dtest=FirstTapTest
```

Each section's folder is a project of its own, with Maven included. Some tests fail on purpose, and the chapter says which.

## Chapters

| | Read | Code |
|---|---|---|
|  | [Introduction](chapters/00-welcome.md) |  |
| 1 | [Your first tap](chapters/01-your-first-tap.md) | [code/section-01](code/section-01) |
| 2 | [How Appium works](chapters/02-how-appium-works.md) | [code/section-02](code/section-02) |
| 3 | [Finding things](chapters/03-finding-things.md) | [code/section-03](code/section-03) |
| 4 | [Give an agent the phone](chapters/04-give-an-agent-the-phone.md) | [code/section-04](code/section-04) |
| 5 | [Doing and waiting](chapters/05-doing-and-waiting.md) | [code/section-05](code/section-05) |
| 6 | [Your first test](chapters/06-your-first-test.md) | [code/section-06](code/section-06) |
| 7 | [Write a test with an agent](chapters/07-write-a-test-with-an-agent.md) | [code/section-07](code/section-07) |
| 8 | [A suite you can trust](chapters/08-a-suite-you-can-trust.md) | [code/section-08](code/section-08) |
| 9 | [Fingers and interruptions](chapters/09-fingers-and-interruptions.md) | [code/section-09](code/section-09) |
| 10 | [Web pages inside apps](chapters/10-web-pages-inside-apps.md) | [code/section-10](code/section-10) |
| 11 | [The phone around the app](chapters/11-the-phone-around-the-app.md) | [code/section-11](code/section-11) |
| 12 | [Tests that run without you](chapters/12-tests-that-run-without-you.md) | [code/section-12](code/section-12) |
| 13 | [What's next](chapters/13-whats-next.md) | [code/section-13](code/section-13) |
| 14 | [Real phones and iPhones](chapters/14-extra-real-phones-and-iphones.md) (optional) | [code/section-14](code/section-14) |
| 15 | [More of Appium](chapters/15-extra-more-of-appium.md) (optional) | [code/section-15](code/section-15) |

## Changing a lesson

Code in the lessons comes from `code/`. Edit the file there, then run `python3 tools/lessons.py`. CI runs it with `--check` and fails if a lesson is out of date.

## License

- **Code:** [MIT](LICENSE). Use it however you like, including the samples in the lessons.
- **Lessons:** [all rights reserved](LICENSE-LESSONS.md). Read them and learn from them, but please ask before you republish them.
