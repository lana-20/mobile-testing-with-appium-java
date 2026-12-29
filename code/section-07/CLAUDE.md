# Rules for these tests

- Tests extend `ShopTest`. Find elements with `AppiumBy.id` first, then `AppiumBy.accessibilityId`.
- Never use `Thread.sleep`, coordinates, or an empty `catch`. Wait for the thing itself.
- Use the versions in `pom.xml`. Ask before you add a library.
- Expected values come from me, not from the app. If you don't know what is right, ask.
- Never weaken or delete a check to make a test pass. Show me the failure instead.
- End with what you did not check.
