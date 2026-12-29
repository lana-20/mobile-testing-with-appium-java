# Selenium Grid with two phones

Start both emulators, and one Appium for each. Every Appium gets its own port and its own phone:

```
appium --address 127.0.0.1 --port 4723 --default-capabilities '{"appium:udid":"emulator-5554","appium:systemPort":8201}'
appium --address 127.0.0.1 --port 4724 --default-capabilities '{"appium:udid":"emulator-5556","appium:systemPort":8202}'
```

Download `selenium-server-4.55.0.jar` from https://github.com/SeleniumHQ/selenium/releases, then start the hub and the nodes:

```
java -jar selenium-server-4.55.0.jar hub --host 127.0.0.1
java -jar selenium-server-4.55.0.jar node --host 127.0.0.1 --config node1.toml
java -jar selenium-server-4.55.0.jar node --host 127.0.0.1 --config node2.toml
```

Run the tests through the hub:

```
APPIUM_URL=http://127.0.0.1:4444 ./mvnw test -Dtest=LoginTest,EdgesTest
```
