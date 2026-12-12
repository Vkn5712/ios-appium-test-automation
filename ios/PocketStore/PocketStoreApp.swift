import SwiftUI
import UIKit

/// Screens the shop can navigate to.
enum Route: Hashable {
    case product(Product)
    case bag
    case checkout
    case confirmation(orderNumber: String, total: Decimal)
}

/// Who is signed in and where they are in the shop.
final class Session: ObservableObject {
    @Published var username: String?
    @Published var path: [Route] = []

    init(arguments: [String]) {
        // Test hook: start already signed in, so tests that aren't about login skip it.
        if arguments.contains("-uiTestingSignedIn") {
            username = "shopper"
        }
    }

    func signIn(username: String, password: String) -> String? {
        if let error = Auth.check(username: username, password: password) {
            return error
        }
        self.username = username.trimmingCharacters(in: .whitespaces)
        return nil
    }

    func signOut() {
        username = nil
        path = []
    }
}

@main
struct PocketStoreApp: App {
    @StateObject private var session = Session(arguments: ProcessInfo.processInfo.arguments)
    @StateObject private var cart = Cart()

    init() {
        // Test hook: no animations under test, so UI tests don't wait for or race them.
        if ProcessInfo.processInfo.arguments.contains("-uiTesting") {
            UIView.setAnimationsEnabled(false)
        }
    }

    var body: some Scene {
        WindowGroup {
            RootView()
                .environmentObject(session)
                .environmentObject(cart)
        }
    }
}

struct RootView: View {
    @EnvironmentObject private var session: Session

    var body: some View {
        if session.username == nil {
            LoginView()
        } else {
            NavigationStack(path: $session.path) {
                CatalogView()
                    .navigationDestination(for: Route.self) { route in
                        switch route {
                        case .product(let product):
                            ProductDetailView(product: product)
                        case .bag:
                            BagView()
                        case .checkout:
                            CheckoutView()
                        case .confirmation(let orderNumber, let total):
                            ConfirmationView(orderNumber: orderNumber, total: total)
                        }
                    }
            }
        }
    }
}
