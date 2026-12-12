import Foundation

enum Category: String, CaseIterable {
    case audio = "Audio"
    case home = "Home"
    case accessories = "Accessories"
}

struct Product: Identifiable, Hashable {
    let id: String
    let name: String
    let category: Category
    let price: Decimal
    let summary: String
}

enum Catalog {
    static let products: [Product] = [
        Product(id: "earbuds", name: "Studio Earbuds", category: .audio, price: Decimal(string: "129.00")!,
                summary: "Wireless earbuds with a pocket-sized charging case."),
        Product(id: "speaker", name: "Pocket Speaker", category: .audio, price: Decimal(string: "79.50")!,
                summary: "A splash-proof speaker that fits in a jacket pocket."),
        Product(id: "headphones", name: "Over-Ear Headphones", category: .audio, price: Decimal(string: "199.99")!,
                summary: "Closed-back headphones for long listening sessions."),
        Product(id: "lamp", name: "Desk Lamp", category: .home, price: Decimal(string: "45.00")!,
                summary: "A dimmable LED lamp with a weighted base."),
        Product(id: "mug", name: "Ceramic Mug", category: .home, price: Decimal(string: "14.25")!,
                summary: "A 350 ml stoneware mug, dishwasher safe."),
        Product(id: "tote", name: "Canvas Tote", category: .accessories, price: Decimal(string: "24.00")!,
                summary: "A heavy cotton tote with an inside pocket."),
        Product(id: "case", name: "Leather Phone Case", category: .accessories, price: Decimal(string: "39.99")!,
                summary: "A slim case in vegetable-tanned leather."),
        Product(id: "charger", name: "Travel Charger", category: .accessories, price: Decimal(string: "29.95")!,
                summary: "A two-port charger with folding pins."),
    ]
}

enum Money {
    private static let style = Decimal.FormatStyle.Currency(code: "USD", locale: Locale(identifier: "en_US"))

    static func format(_ value: Decimal) -> String {
        value.formatted(style)
    }

    /// Rounds half up to cents, as a till would.
    static func roundToCents(_ value: Decimal) -> Decimal {
        var input = value
        var result = Decimal()
        NSDecimalRound(&result, &input, 2, .plain)
        return result
    }
}

/// The shopping bag. Kept free of UI code so unit tests can check the money maths directly.
final class Cart: ObservableObject {
    static let taxRate = Decimal(string: "0.08")!
    static let maxQuantity = 10

    struct Line: Identifiable, Equatable {
        let product: Product
        var quantity: Int
        var id: String { product.id }
        var lineTotal: Decimal { product.price * Decimal(quantity) }
    }

    @Published private(set) var lines: [Line] = []

    var itemCount: Int { lines.reduce(0) { $0 + $1.quantity } }
    var subtotal: Decimal { lines.reduce(Decimal(0)) { $0 + $1.lineTotal } }
    var tax: Decimal { Money.roundToCents(subtotal * Cart.taxRate) }
    var total: Decimal { subtotal + tax }

    func add(_ product: Product, quantity: Int = 1) {
        guard quantity > 0 else { return }
        if let index = lines.firstIndex(where: { $0.id == product.id }) {
            lines[index].quantity = min(lines[index].quantity + quantity, Cart.maxQuantity)
        } else {
            lines.append(Line(product: product, quantity: min(quantity, Cart.maxQuantity)))
        }
    }

    func increment(_ productId: String) {
        guard let index = lines.firstIndex(where: { $0.id == productId }) else { return }
        lines[index].quantity = min(lines[index].quantity + 1, Cart.maxQuantity)
    }

    func decrement(_ productId: String) {
        guard let index = lines.firstIndex(where: { $0.id == productId }) else { return }
        if lines[index].quantity <= 1 {
            lines.remove(at: index)
        } else {
            lines[index].quantity -= 1
        }
    }

    func remove(_ productId: String) {
        lines.removeAll { $0.id == productId }
    }

    func clear() {
        lines.removeAll()
    }
}

enum Auth {
    static let password = "retail-123"

    /// Returns nil when the user may sign in, otherwise the message to show.
    static func check(username: String, password: String) -> String? {
        let user = username.trimmingCharacters(in: .whitespaces)
        if user.isEmpty || password.isEmpty {
            return "Enter your username and password."
        }
        if password != Auth.password || !["shopper", "locked"].contains(user) {
            return "Incorrect username or password."
        }
        if user == "locked" {
            return "This account is locked. Contact support."
        }
        return nil
    }
}

struct CheckoutForm: Equatable {
    var name = ""
    var email = ""
    var postalCode = ""

    /// Returns the first problem with the form, or nil when it can be submitted.
    func validationError() -> String? {
        if name.trimmingCharacters(in: .whitespaces).isEmpty {
            return "Enter your full name."
        }
        if email.range(of: #"^[^@\s]+@[^@\s]+\.[^@\s]+$"#, options: .regularExpression) == nil {
            return "Enter a valid email address."
        }
        if postalCode.range(of: #"^[0-9]{5,6}$"#, options: .regularExpression) == nil {
            return "Enter a valid postal code."
        }
        return nil
    }
}

enum Order {
    static func newNumber() -> String {
        "PS-" + String(format: "%06d", Int.random(in: 0...999_999))
    }
}
