import XCTest
@testable import PocketStore

final class CartTests: XCTestCase {

    private func product(_ id: String) -> Product {
        Catalog.products.first { $0.id == id }!
    }

    func testEmptyCartIsZero() {
        let cart = Cart()
        XCTAssertEqual(cart.itemCount, 0)
        XCTAssertEqual(cart.subtotal, 0)
        XCTAssertEqual(cart.tax, 0)
        XCTAssertEqual(cart.total, 0)
    }

    func testAddingSameProductIncreasesQuantity() {
        let cart = Cart()
        cart.add(product("mug"))
        cart.add(product("mug"), quantity: 2)
        XCTAssertEqual(cart.lines.count, 1)
        XCTAssertEqual(cart.lines[0].quantity, 3)
        XCTAssertEqual(cart.itemCount, 3)
    }

    func testTotalsWithExactTax() {
        let cart = Cart()
        cart.add(product("mug"), quantity: 3) // 3 x 14.25 = 42.75, tax 3.42
        XCTAssertEqual(cart.subtotal, Decimal(string: "42.75"))
        XCTAssertEqual(cart.tax, Decimal(string: "3.42"))
        XCTAssertEqual(cart.total, Decimal(string: "46.17"))
    }

    func testTaxRoundsHalfUpToCents() {
        let cart = Cart()
        cart.add(product("speaker")) // 79.50
        cart.add(product("charger")) // 29.95 -> subtotal 109.45, tax 8.756 -> 8.76
        XCTAssertEqual(cart.subtotal, Decimal(string: "109.45"))
        XCTAssertEqual(cart.tax, Decimal(string: "8.76"))
        XCTAssertEqual(cart.total, Decimal(string: "118.21"))
    }

    func testQuantityIsCappedAtMaximum() {
        let cart = Cart()
        cart.add(product("tote"), quantity: 8)
        cart.add(product("tote"), quantity: 8)
        cart.increment("tote")
        XCTAssertEqual(cart.lines[0].quantity, Cart.maxQuantity)
    }

    func testDecrementingLastUnitRemovesLine() {
        let cart = Cart()
        cart.add(product("lamp"))
        cart.decrement("lamp")
        XCTAssertTrue(cart.lines.isEmpty)
    }

    func testRemoveAndClear() {
        let cart = Cart()
        cart.add(product("lamp"))
        cart.add(product("case"))
        cart.remove("lamp")
        XCTAssertEqual(cart.lines.map(\.id), ["case"])
        cart.clear()
        XCTAssertEqual(cart.itemCount, 0)
    }

    func testMoneyFormatting() {
        XCTAssertEqual(Money.format(Decimal(string: "1234.5")!), "$1,234.50")
        XCTAssertEqual(Money.format(0), "$0.00")
    }
}

final class AuthTests: XCTestCase {

    func testValidUserCanSignIn() {
        XCTAssertNil(Auth.check(username: "shopper", password: "retail-123"))
        XCTAssertNil(Auth.check(username: "  shopper ", password: "retail-123"))
    }

    func testSignInErrors() {
        XCTAssertEqual(Auth.check(username: "", password: ""), "Enter your username and password.")
        XCTAssertEqual(Auth.check(username: "shopper", password: "nope"), "Incorrect username or password.")
        XCTAssertEqual(Auth.check(username: "someone", password: "retail-123"), "Incorrect username or password.")
        XCTAssertEqual(Auth.check(username: "locked", password: "retail-123"), "This account is locked. Contact support.")
    }
}

final class CheckoutFormTests: XCTestCase {

    private func form(_ name: String, _ email: String, _ postalCode: String) -> CheckoutForm {
        CheckoutForm(name: name, email: email, postalCode: postalCode)
    }

    func testValidForm() {
        XCTAssertNil(form("Asha Menon", "asha@example.com", "560001").validationError())
        XCTAssertNil(form("Sam Lee", "sam@example.co.uk", "95014").validationError())
    }

    func testInvalidForms() {
        XCTAssertEqual(form(" ", "a@b.co", "560001").validationError(), "Enter your full name.")
        XCTAssertEqual(form("Asha", "asha.example.com", "560001").validationError(), "Enter a valid email address.")
        XCTAssertEqual(form("Asha", "asha@example", "560001").validationError(), "Enter a valid email address.")
        XCTAssertEqual(form("Asha", "asha@example.com", "56A001").validationError(), "Enter a valid postal code.")
        XCTAssertEqual(form("Asha", "asha@example.com", "1234").validationError(), "Enter a valid postal code.")
    }

    func testOrderNumberFormat() {
        XCTAssertNotNil(Order.newNumber().range(of: #"^PS-\d{6}$"#, options: .regularExpression))
    }
}
