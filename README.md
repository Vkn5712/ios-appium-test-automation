# iOS Test Automation: Appium + XCUITest

[![ios](https://github.com/Vkn5712/ios-appium-test-automation/actions/workflows/ios.yml/badge.svg)](https://github.com/Vkn5712/ios-appium-test-automation/actions/workflows/ios.yml)

Automated tests for **PocketStore**, a small SwiftUI shopping app for iPhone and iPad included in
this repo. The app is tested at three levels, and every push runs all of them on an iPhone simulator
and an iPad simulator in GitHub Actions:

| Level | Tool | Language | Tests | What they check |
|---|---|---|---|---|
| Unit | XCTest | Swift | 13 | Bag maths (subtotal, 8% tax rounded half-up, quantity cap), sign-in rules, checkout validation |
| Native UI | XCUITest | Swift | 5 | Sign-in, locked account, bag totals, a full order, invalid email |
| Black-box UI | Appium (XCUITest driver) + TestNG | Java | 27 | Every screen in depth: sign-in cases, catalogue search and filters, product quantity, bag totals as quantities change, checkout validation, a full order, landscape |

The app: sign in → browse and search a catalogue → product page → bag with totals → checkout →
order confirmation.

## How the tests are built

- **Stable locators.** Every element a test touches has an `accessibilityIdentifier`
  (`bag.total`, `product.add.mug`, …), so tests don't break when wording or layout change. Values
  next to a label, like the bag count, are exposed as accessibility values.
- **Screen objects.** The Appium tests use one class per screen in
  [`screens/`](src/test/java/com/vknair/ios/screens). Tests read like the user journey and never
  hold a locator.
- **Explicit waits only.** No sleeps. Each step waits for the element it needs.
- **Test hooks in the app.** Launch arguments turn off animations (`-uiTesting`) and skip sign-in
  (`-uiTestingSignedIn`), so only the sign-in tests pay for signing in.
- **A clean app for every test, one Appium session for the run.** Starting a session builds
  WebDriverAgent, which takes minutes, so the suite starts one session and relaunches the app with
  `mobile: launchApp` before every test.
- **Data-driven cases.** Sign-in failures, category filters and checkout errors come from TestNG
  data providers.
- **iPhone and iPad.** The same suites run on both, and a landscape test rotates the device mid-journey.
- **Failure evidence.** A failed Appium test saves a screenshot and the accessibility tree
  (`build/reports/appium`). CI uploads them with the Appium server log, and the `.xcresult` bundle
  for XCUITest failures.
- **Retries made visible.** A failed Appium test is retried once. The first attempt's evidence is
  saved as `*-retried`, so flaky tests can be found rather than hidden.
- **CI that survives Xcode updates.** [`pick_simulator.py`](scripts/pick_simulator.py) asks
  `xcodebuild -showdestinations` which simulators the installed Xcode supports, instead of
  hard-coding a device name.
- **No checked-in Xcode project.** [`ios/project.yml`](ios/project.yml) is an XcodeGen spec; the
  `.xcodeproj` is generated, so there are no project-file merge conflicts.

## Running it on a Mac

You need Xcode, Homebrew, Node.js and JDK 21.

```bash
brew install xcodegen
xcodegen generate --spec ios/project.yml

# Unit + XCUITest
xcodebuild test -project ios/PocketStore.xcodeproj -scheme PocketStore \
  -destination "platform=iOS Simulator,name=iPhone 17"

# Appium
npm install -g appium && appium driver install xcuitest
appium &                                     # server on http://127.0.0.1:4723
xcodebuild build -project ios/PocketStore.xcodeproj -scheme PocketStore \
  -destination "platform=iOS Simulator,name=iPhone 17" -derivedDataPath build/DerivedData CODE_SIGNING_ALLOWED=NO
UDID=$(xcrun simctl list devices available | grep "iPhone 17 (" | head -1 | grep -oE '[0-9A-F-]{36}')
./gradlew test \
  -PappPath="$PWD/build/DerivedData/Build/Products/Debug-iphonesimulator/PocketStore.app" \
  -Pudid="$UDID" -PdeviceName="iPhone 17"
```

Use a simulator name that your Xcode has (`xcrun simctl list devices available`).
Sign-in for manual testing: `shopper` / `retail-123` (`locked` / `retail-123` is a locked account).

## Layout

```
ios/
├── project.yml              XcodeGen spec (app, unit-test and UI-test targets)
├── PocketStore/             SwiftUI app
├── PocketStoreTests/        XCTest unit tests
└── PocketStoreUITests/      XCUITest UI tests
src/test/java/com/vknair/ios/
├── screens/                 Appium screen objects
├── support/                 driver session, settings, retry, failure evidence
└── tests/                   Appium tests
scripts/pick_simulator.py    chooses a simulator for CI
.github/workflows/ios.yml    CI: XCTest + XCUITest and Appium, each on iPhone and iPad
```

Built with Claude Code as a pair programmer.
