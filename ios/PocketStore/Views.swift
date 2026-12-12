import SwiftUI

// Every element a test needs has an accessibilityIdentifier, so tests never depend on
// on-screen wording, layout or position. Values tests read (counts, prices) are exposed
// as accessibility values.

struct LoginView: View {
    @EnvironmentObject private var session: Session
    @State private var username = ""
    @State private var password = ""
    @State private var error: String?

    var body: some View {
        VStack(spacing: 16) {
            Text("PocketStore")
                .font(.largeTitle.bold())
                .accessibilityIdentifier("login.title")
            TextField("Username", text: $username)
                .textInputAutocapitalization(.never)
                .autocorrectionDisabled()
                .textFieldStyle(.roundedBorder)
                .accessibilityIdentifier("login.username")
            SecureField("Password", text: $password)
                .textFieldStyle(.roundedBorder)
                .accessibilityIdentifier("login.password")
            if let error {
                Text(error)
                    .foregroundStyle(.red)
                    .accessibilityIdentifier("login.error")
            }
            Button("Sign In") {
                error = session.signIn(username: username, password: password)
            }
            .buttonStyle(.borderedProminent)
            .accessibilityIdentifier("login.submit")
            Spacer()
        }
        .padding(.top, 60)
        .padding(.horizontal, 24)
        .frame(maxWidth: 460)
    }
}

struct BagButton: View {
    @EnvironmentObject private var cart: Cart

    var body: some View {
        NavigationLink(value: Route.bag) {
            Label("Bag", systemImage: cart.itemCount == 0 ? "bag" : "bag.fill")
        }
        .accessibilityIdentifier("nav.bag")
        .accessibilityValue("\(cart.itemCount)")
    }
}

struct CatalogView: View {
    @EnvironmentObject private var session: Session
    @EnvironmentObject private var cart: Cart
    @State private var query = ""
    @State private var filter = "All"

    private let filters = ["All"] + Category.allCases.map(\.rawValue)

    private var visibleProducts: [Product] {
        Catalog.products.filter { product in
            (filter == "All" || product.category.rawValue == filter)
                && (query.isEmpty || product.name.localizedCaseInsensitiveContains(query))
        }
    }

    var body: some View {
        List {
            Section {
                TextField("Search products", text: $query)
                    .textInputAutocapitalization(.never)
                    .autocorrectionDisabled()
                    .submitLabel(.search)
                    .accessibilityIdentifier("catalog.search")
                Picker("Category", selection: $filter) {
                    ForEach(filters, id: \.self) { Text($0).tag($0) }
                }
                .pickerStyle(.segmented)
                .accessibilityIdentifier("catalog.filter")
            }
            Section {
                ForEach(visibleProducts) { product in
                    ProductRow(product: product)
                }
                if visibleProducts.isEmpty {
                    Text("No products match your search.")
                        .accessibilityIdentifier("catalog.empty")
                }
            }
        }
        .scrollDismissesKeyboard(.immediately)
        .navigationTitle("Shop")
        .navigationBarTitleDisplayMode(.inline)
        .toolbar {
            ToolbarItem(placement: .topBarLeading) {
                Button("Sign Out") {
                    cart.clear()
                    session.signOut()
                }
                .accessibilityIdentifier("nav.signOut")
            }
            ToolbarItem(placement: .topBarTrailing) {
                BagButton()
            }
        }
    }
}

struct ProductRow: View {
    let product: Product
    @EnvironmentObject private var cart: Cart

    var body: some View {
        HStack {
            NavigationLink(value: Route.product(product)) {
                VStack(alignment: .leading) {
                    Text(product.name)
                    Text(Money.format(product.price)).foregroundStyle(.secondary)
                }
            }
            .accessibilityIdentifier("product.row.\(product.id)")
            .accessibilityLabel(product.name)
            .accessibilityValue(Money.format(product.price))
            Button("Add") { cart.add(product) }
                .buttonStyle(.borderless)
                .accessibilityIdentifier("product.add.\(product.id)")
        }
    }
}

struct ProductDetailView: View {
    let product: Product
    @EnvironmentObject private var cart: Cart
    @State private var quantity = 1
    @State private var added = false

    var body: some View {
        Form {
            Section {
                Text(product.name)
                    .font(.title2.bold())
                    .accessibilityIdentifier("detail.name")
                Text(product.summary)
                    .accessibilityIdentifier("detail.summary")
                Text(Money.format(product.price))
                    .accessibilityIdentifier("detail.price")
            }
            Section("Quantity") {
                HStack(spacing: 20) {
                    Button {
                        quantity = max(1, quantity - 1)
                    } label: {
                        Image(systemName: "minus.circle")
                    }
                    .buttonStyle(.borderless)
                    .accessibilityLabel("Decrease quantity")
                    .accessibilityIdentifier("detail.decrement")
                    Text("\(quantity)")
                        .frame(minWidth: 32)
                        .accessibilityIdentifier("detail.quantity")
                    Button {
                        quantity = min(Cart.maxQuantity, quantity + 1)
                    } label: {
                        Image(systemName: "plus.circle")
                    }
                    .buttonStyle(.borderless)
                    .accessibilityLabel("Increase quantity")
                    .accessibilityIdentifier("detail.increment")
                }
                .accessibilityElement(children: .contain)
            }
            Section {
                Button("Add to Bag") {
                    cart.add(product, quantity: quantity)
                    added = true
                }
                .accessibilityIdentifier("detail.add")
                if added {
                    Text("Added to your bag")
                        .accessibilityIdentifier("detail.added")
                }
            }
        }
        .navigationTitle(product.name)
        .navigationBarTitleDisplayMode(.inline)
        .toolbar {
            ToolbarItem(placement: .topBarTrailing) { BagButton() }
        }
    }
}

struct BagView: View {
    @EnvironmentObject private var cart: Cart

    var body: some View {
        List {
            if cart.lines.isEmpty {
                Text("Your bag is empty.")
                    .accessibilityIdentifier("bag.empty")
            } else {
                Section {
                    ForEach(cart.lines) { line in
                        BagRow(line: line)
                    }
                }
                Section {
                    SummaryRow(title: "Subtotal", value: cart.subtotal, id: "bag.subtotal")
                    SummaryRow(title: "Tax (8%)", value: cart.tax, id: "bag.tax")
                    SummaryRow(title: "Total", value: cart.total, id: "bag.total")
                        .fontWeight(.semibold)
                }
            }
            Section {
                NavigationLink(value: Route.checkout) {
                    Text("Check Out")
                }
                .disabled(cart.lines.isEmpty)
                .accessibilityIdentifier("bag.checkout")
            }
        }
        .navigationTitle("Bag")
        .navigationBarTitleDisplayMode(.inline)
    }
}

struct SummaryRow: View {
    let title: String
    let value: Decimal
    let id: String

    var body: some View {
        HStack {
            Text(title)
            Spacer()
            Text(Money.format(value))
                .accessibilityIdentifier(id)
        }
        .accessibilityElement(children: .contain)
    }
}

struct BagRow: View {
    let line: Cart.Line
    @EnvironmentObject private var cart: Cart

    var body: some View {
        HStack(spacing: 14) {
            VStack(alignment: .leading) {
                Text(line.product.name)
                    .accessibilityIdentifier("bag.name.\(line.id)")
                Text(Money.format(line.lineTotal))
                    .foregroundStyle(.secondary)
                    .accessibilityIdentifier("bag.lineTotal.\(line.id)")
            }
            Spacer()
            Button {
                cart.decrement(line.id)
            } label: {
                Image(systemName: "minus.circle")
            }
            .buttonStyle(.borderless)
            .accessibilityLabel("Decrease \(line.product.name)")
            .accessibilityIdentifier("bag.decrement.\(line.id)")
            Text("\(line.quantity)")
                .accessibilityIdentifier("bag.quantity.\(line.id)")
            Button {
                cart.increment(line.id)
            } label: {
                Image(systemName: "plus.circle")
            }
            .buttonStyle(.borderless)
            .accessibilityLabel("Increase \(line.product.name)")
            .accessibilityIdentifier("bag.increment.\(line.id)")
            Button(role: .destructive) {
                cart.remove(line.id)
            } label: {
                Image(systemName: "trash")
            }
            .buttonStyle(.borderless)
            .accessibilityLabel("Remove \(line.product.name)")
            .accessibilityIdentifier("bag.remove.\(line.id)")
        }
        .accessibilityElement(children: .contain)
        .accessibilityIdentifier("bag.row.\(line.id)")
    }
}

struct CheckoutView: View {
    @EnvironmentObject private var session: Session
    @EnvironmentObject private var cart: Cart
    @State private var form = CheckoutForm()
    @State private var error: String?

    var body: some View {
        Form {
            Section("Contact") {
                TextField("Full name", text: $form.name)
                    .textContentType(.name)
                    .accessibilityIdentifier("checkout.name")
                TextField("Email", text: $form.email)
                    .keyboardType(.emailAddress)
                    .textInputAutocapitalization(.never)
                    .autocorrectionDisabled()
                    .accessibilityIdentifier("checkout.email")
                TextField("Postal code", text: $form.postalCode)
                    .keyboardType(.numbersAndPunctuation)
                    .accessibilityIdentifier("checkout.postalCode")
            }
            if let error {
                Section {
                    Text(error)
                        .foregroundStyle(.red)
                        .accessibilityIdentifier("checkout.error")
                }
            }
            Section {
                SummaryRow(title: "Total", value: cart.total, id: "checkout.total")
            }
        }
        .scrollDismissesKeyboard(.immediately)
        .navigationTitle("Checkout")
        .navigationBarTitleDisplayMode(.inline)
        .toolbar {
            // In the navigation bar, so the keyboard can never cover it.
            ToolbarItem(placement: .confirmationAction) {
                Button("Place Order") { placeOrder() }
                    .accessibilityIdentifier("checkout.placeOrder")
            }
        }
    }

    private func placeOrder() {
        if let message = form.validationError() {
            error = message
            return
        }
        error = nil
        let total = cart.total
        cart.clear()
        session.path.append(.confirmation(orderNumber: Order.newNumber(), total: total))
    }
}

struct ConfirmationView: View {
    let orderNumber: String
    let total: Decimal
    @EnvironmentObject private var session: Session

    var body: some View {
        VStack(spacing: 16) {
            Image(systemName: "checkmark.circle.fill")
                .font(.system(size: 56))
                .foregroundStyle(.green)
                .accessibilityHidden(true)
            Text("Order placed")
                .font(.title.bold())
                .accessibilityIdentifier("confirmation.title")
            Text(orderNumber)
                .font(.headline.monospaced())
                .accessibilityIdentifier("confirmation.orderNumber")
            Text(Money.format(total))
                .accessibilityIdentifier("confirmation.total")
            Button("Continue Shopping") {
                session.path = []
            }
            .buttonStyle(.borderedProminent)
            .accessibilityIdentifier("confirmation.continue")
        }
        .padding()
        .navigationBarBackButtonHidden(true)
    }
}
