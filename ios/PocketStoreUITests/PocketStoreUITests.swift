import XCTest

/// Native XCUITest checks of the main journeys. The Appium suite (Java) covers the same app
/// in more depth from outside the project; these run inside Xcode with no extra tooling.
final class PocketStoreUITests: XCTestCase {

    private var app: XCUIApplication!

    override func setUpWithError() throws {
        continueAfterFailure = false
        app = XCUIApplication()
    }

    private func launch(signedIn: Bool) {
        app.launchArguments = ["-uiTesting"] + (signedIn ? ["-uiTestingSignedIn"] : [])
        app.launch()
    }

    private func type(_ text: String, into field: XCUIElement) {
        XCTAssertTrue(field.waitForExistence(timeout: 10))
        field.tap()
        field.typeText(text)
    }

    func testValidUserSignsIn() {
        launch(signedIn: false)
        type("shopper", into: app.textFields["login.username"])
        type("retail-123", into: app.secureTextFields["login.password"])
        app.buttons["login.submit"].tap()

        XCTAssertTrue(app.buttons["nav.bag"].waitForExistence(timeout: 10))
        XCTAssertEqual(app.buttons["nav.bag"].value as? String, "0")
    }

    func testLockedAccountIsRefused() {
        launch(signedIn: false)
        type("locked", into: app.textFields["login.username"])
        type("retail-123", into: app.secureTextFields["login.password"])
        app.buttons["login.submit"].tap()

        let error = app.staticTexts["login.error"]
        XCTAssertTrue(error.waitForExistence(timeout: 10))
        XCTAssertEqual(error.label, "This account is locked. Contact support.")
    }

    func testBagShowsCorrectTotals() {
        launch(signedIn: true)
        app.buttons["product.add.speaker"].tap()
        app.buttons["product.add.charger"].tap()
        XCTAssertEqual(app.buttons["nav.bag"].value as? String, "2")

        app.buttons["nav.bag"].tap()

        XCTAssertTrue(app.staticTexts["bag.total"].waitForExistence(timeout: 10))
        XCTAssertEqual(app.staticTexts["bag.subtotal"].label, "$109.45")
        XCTAssertEqual(app.staticTexts["bag.tax"].label, "$8.76")
        XCTAssertEqual(app.staticTexts["bag.total"].label, "$118.21")
    }

    func testCheckoutPlacesOrder() {
        launch(signedIn: true)
        app.buttons["product.add.lamp"].tap()
        app.buttons["nav.bag"].tap()
        app.buttons["bag.checkout"].tap()

        type("Asha Menon", into: app.textFields["checkout.name"])
        type("asha@example.com", into: app.textFields["checkout.email"])
        type("560001", into: app.textFields["checkout.postalCode"])
        app.buttons["checkout.placeOrder"].tap()

        let title = app.staticTexts["confirmation.title"]
        XCTAssertTrue(title.waitForExistence(timeout: 10))
        XCTAssertNotNil(app.staticTexts["confirmation.orderNumber"].label
            .range(of: #"^PS-\d{6}$"#, options: .regularExpression))
        XCTAssertEqual(app.staticTexts["confirmation.total"].label, "$48.60")

        app.buttons["confirmation.continue"].tap()
        XCTAssertEqual(app.buttons["nav.bag"].value as? String, "0")
    }

    func testCheckoutRejectsInvalidEmail() {
        launch(signedIn: true)
        app.buttons["product.add.mug"].tap()
        app.buttons["nav.bag"].tap()
        app.buttons["bag.checkout"].tap()

        type("Asha Menon", into: app.textFields["checkout.name"])
        type("not-an-email", into: app.textFields["checkout.email"])
        type("560001", into: app.textFields["checkout.postalCode"])
        app.buttons["checkout.placeOrder"].tap()

        let error = app.staticTexts["checkout.error"]
        XCTAssertTrue(error.waitForExistence(timeout: 10))
        XCTAssertEqual(error.label, "Enter a valid email address.")
    }
}
