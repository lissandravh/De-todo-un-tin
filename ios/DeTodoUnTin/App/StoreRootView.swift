import SwiftUI
import WebKit
import UIKit

private enum StoreTab: String, CaseIterable {
    case home = "Inicio"
    case catalog = "Catálogo"
    case taxi = "Taxi"
    case information = "Información"
}

private enum StoreRoute {
    static let home = URL(string: "https://de-todo-un-tin.vercel.app/")!
    static let cart = URL(string: "https://de-todo-un-tin.vercel.app/carrito")!
    static let transports = URL(string: "https://de-todo-un-tin.vercel.app/transportes")!
    static let payments = URL(string: "https://de-todo-un-tin.vercel.app/informacion")!
}

private extension Color {
    static let dttBlue = Color(red: 21/255, green: 94/255, blue: 239/255)
    static let dttDark = Color(red: 11/255, green: 45/255, blue: 104/255)
    static let dttSky = Color(red: 234/255, green: 242/255, blue: 1)
    static let dttInk = Color(red: 23/255, green: 36/255, blue: 59/255)
    static let dttMuted = Color(red: 107/255, green: 120/255, blue: 144/255)
    static let dttBackground = Color(red: 247/255, green: 249/255, blue: 252/255)
}

struct StoreRootView: View {
    @State private var selectedTab: StoreTab = .home
    @State private var webURL = StoreRoute.home
    @State private var webTitle = "Catálogo"
    @State private var cartCount = 0
    @State private var showCart = false

    var body: some View {
        VStack(spacing: 0) {
            header
            Group {
                switch selectedTab {
                case .home:
                    HomeScreen(
                        openCatalog: { select(.catalog) },
                        openTaxi: { select(.taxi) }
                    )
                case .catalog:
                    StoreWebScreen(url: webURL, cartCount: $cartCount, route: handleWebRoute)
                case .taxi:
                    TaxiRequestScreen()
                case .information:
                    InformationScreen(
                        openTransports: { openWeb(StoreRoute.transports, title: "Transportes") },
                        openPayments: { openWeb(StoreRoute.payments, title: "Pagos y entregas") }
                    )
                }
            }
            .frame(maxWidth: .infinity, maxHeight: .infinity)
            bottomNavigation
        }
        .background(Color.dttBackground.ignoresSafeArea())
        .sheet(isPresented: $showCart) {
            NavigationStack {
                StoreWebScreen(url: StoreRoute.cart, cartCount: $cartCount, route: handleWebRoute)
                    .navigationTitle("Mi carrito")
                    .navigationBarTitleDisplayMode(.inline)
                    .toolbar {
                        ToolbarItem(placement: .topBarTrailing) {
                            Button("Cerrar") { showCart = false }
                                .tint(.dttBlue)
                        }
                    }
            }
        }
    }

    private var header: some View {
        HStack(spacing: 11) {
            if selectedTab == .home {
                Image(systemName: "bag.fill")
                    .font(.system(size: 22, weight: .bold))
                    .foregroundStyle(Color.dttBlue)
                    .frame(width: 48, height: 48)
                    .background(Color.dttSky, in: RoundedRectangle(cornerRadius: 13))
            } else {
                Button {
                    select(.home)
                } label: {
                    Image(systemName: "chevron.left")
                        .font(.system(size: 17, weight: .bold))
                        .foregroundStyle(.white)
                        .frame(width: 40, height: 44)
                }
                .accessibilityLabel("Volver a inicio")
            }

            VStack(alignment: selectedTab == .home ? .leading : .center, spacing: 2) {
                Text(selectedTab == .home ? "De todo un Tin" : headerTitle)
                    .font(.system(size: 17, weight: .bold))
                    .foregroundStyle(selectedTab == .home ? Color.dttDark : .white)
                Text(selectedTab == .home ? "TODO LO QUE BUSCAS, MÁS CERCA" : headerSubtitle)
                    .font(.system(size: 9, weight: .semibold))
                    .tracking(1)
                    .foregroundStyle(selectedTab == .home ? Color.dttBlue : Color.white.opacity(0.82))
            }
            .frame(maxWidth: .infinity, alignment: selectedTab == .home ? .leading : .center)

            Button { showCart = true } label: {
                ZStack(alignment: .topTrailing) {
                    Image(systemName: "cart.fill")
                        .font(.system(size: 19, weight: .semibold))
                        .foregroundStyle(.white)
                        .frame(width: 48, height: 48)
                        .background(Color.dttBlue, in: Circle())
                    if cartCount > 0 {
                        Text(cartCount > 99 ? "99+" : "\(cartCount)")
                            .font(.system(size: 10, weight: .bold))
                            .foregroundStyle(.white)
                            .padding(.horizontal, 5)
                            .frame(minWidth: 19, minHeight: 19)
                            .background(Color.red, in: Capsule())
                            .overlay(Capsule().stroke(.white, lineWidth: 1.5))
                            .offset(x: 4, y: -4)
                    }
                }
            }
            .accessibilityLabel("Abrir carrito, \(cartCount) productos")
        }
        .padding(.horizontal, 16)
        .padding(.vertical, 8)
        .background(selectedTab == .home ? Color.white : Color.dttDark)
    }

    private var headerTitle: String {
        switch selectedTab {
        case .home: return "De todo un Tin"
        case .catalog: return "Catálogo"
        case .taxi: return "Solicitar taxi"
        case .information: return "Información"
        }
    }

    private var headerSubtitle: String {
        switch selectedTab {
        case .home: return "TODO LO QUE BUSCAS, MÁS CERCA"
        case .catalog: return "DESCUBRE Y ELIGE TUS PRODUCTOS"
        case .taxi: return "TU VIAJE, MÁS FÁCIL"
        case .information: return "SERVICIOS Y DATOS DE LA TIENDA"
        }
    }

    private var bottomNavigation: some View {
        HStack(spacing: 5) {
            tabButton(.home, icon: "house.fill")
            tabButton(.catalog, icon: "bag.fill")
            tabButton(.taxi, icon: "car.fill")
            tabButton(.information, icon: "info.circle.fill")
        }
        .padding(.horizontal, 8)
        .padding(.top, 8)
        .padding(.bottom, 5)
        .background(.white.shadow(.drop(color: .black.opacity(0.08), radius: 8, y: -3)))
    }

    private func tabButton(_ tab: StoreTab, icon: String) -> some View {
        Button { select(tab) } label: {
            VStack(spacing: 4) {
                Image(systemName: icon).font(.system(size: 19, weight: .semibold))
                Text(tab.rawValue).font(.system(size: 10, weight: selectedTab == tab ? .bold : .medium))
            }
            .foregroundStyle(selectedTab == tab ? Color.dttBlue : Color.dttMuted)
            .frame(maxWidth: .infinity)
            .padding(.vertical, 8)
            .background(selectedTab == tab ? Color.dttSky : .clear, in: RoundedRectangle(cornerRadius: 15))
        }
        .buttonStyle(.plain)
    }

    private func select(_ tab: StoreTab) {
        selectedTab = tab
        if tab == .catalog { webURL = StoreRoute.home }
    }

    private func openWeb(_ url: URL, title: String) {
        webURL = url
        webTitle = title
        selectedTab = .catalog
    }

    private func handleWebRoute(_ url: URL) {
        switch url.path {
        case "/taxi": select(.taxi)
        case "/carrito", "/pedido": showCart = true
        case "/transportes": openWeb(StoreRoute.transports, title: "Transportes")
        case "/informacion": openWeb(StoreRoute.payments, title: "Pagos y entregas")
        default: break
        }
    }
}

private struct HomeScreen: View {
    let openCatalog: () -> Void
    let openTaxi: () -> Void

    var body: some View {
        ScrollView(showsIndicators: false) {
            VStack(spacing: 17) {
                HStack(spacing: 0) {
                    VStack(alignment: .leading, spacing: 8) {
                        Text("¡BIENVENIDO!")
                            .font(.system(size: 11, weight: .bold))
                            .tracking(1.5)
                            .foregroundStyle(Color.dttBlue)
                        Text("¡Bienvenido!")
                            .font(.system(size: 29, weight: .heavy))
                            .foregroundStyle(Color.dttDark)
                        Text("Todo lo que buscas, más cerca de ti")
                            .font(.system(size: 15, weight: .medium))
                            .foregroundStyle(Color.dttDark)
                    }
                    .frame(maxWidth: .infinity, alignment: .leading)
                    Image(systemName: "basket.fill")
                        .font(.system(size: 72, weight: .light))
                        .foregroundStyle(Color.dttBlue, Color.dttDark)
                        .frame(width: 115, height: 145)
                }
                .padding(.horizontal, 18)
                .padding(.top, 18)
                .padding(.bottom, 8)

                HStack(spacing: 12) {
                    homeAction(title: "Explorar\nCatálogo", icon: "bag.fill", colors: [Color(red: 19/255, green: 132/255, blue: 1), Color(red: 0, green: 82/255, blue: 218/255)], action: openCatalog)
                    homeAction(title: "Solicitar\nTaxi", icon: "car.fill", colors: [Color.dttDark, Color(red: 2/255, green: 29/255, blue: 75/255)], action: openTaxi)
                }
                .padding(.horizontal, 16)

                VStack(spacing: 13) {
                    Text("⭐  ¿Por qué elegirnos?")
                        .font(.system(size: 18, weight: .bold))
                        .foregroundStyle(Color.dttDark)
                    HStack(spacing: 5) {
                        benefit("checkmark.shield.fill", "Compra\nsegura")
                        benefit("shippingbox.fill", "Entrega\nconfiable")
                        benefit("headphones", "Atención\npersonalizada")
                    }
                }
                .padding(15)
                .frame(maxWidth: .infinity)
                .background(Color.dttSky.opacity(0.95), in: RoundedRectangle(cornerRadius: 25))
                .padding(.horizontal, 16)
                Spacer(minLength: 18)
            }
            .frame(maxWidth: .infinity)
            .background(
                LinearGradient(colors: [Color.white, Color(red: 226/255, green: 239/255, blue: 1), Color(red: 190/255, green: 216/255, blue: 1)], startPoint: .topLeading, endPoint: .bottomTrailing)
            )
        }
    }

    private func homeAction(title: String, icon: String, colors: [Color], action: @escaping () -> Void) -> some View {
        Button(action: action) {
            VStack(spacing: 10) {
                Image(systemName: icon).font(.system(size: 53, weight: .medium))
                    .frame(height: 75)
                Text(title).font(.system(size: 19, weight: .bold)).multilineTextAlignment(.center)
                Image(systemName: "arrow.right")
                    .font(.system(size: 15, weight: .bold))
                    .foregroundStyle(Color.dttDark)
                    .frame(width: 37, height: 37)
                    .background(.white, in: Circle())
            }
            .foregroundStyle(.white)
            .frame(maxWidth: .infinity, minHeight: 190)
            .padding(12)
            .background(LinearGradient(colors: colors, startPoint: .topLeading, endPoint: .bottomTrailing), in: RoundedRectangle(cornerRadius: 28))
            .shadow(color: Color.dttDark.opacity(0.18), radius: 7, y: 4)
        }
        .buttonStyle(.plain)
    }

    private func benefit(_ icon: String, _ text: String) -> some View {
        VStack(spacing: 7) {
            Image(systemName: icon).font(.system(size: 25)).foregroundStyle(Color.dttBlue)
            Text(text).font(.system(size: 11, weight: .semibold)).foregroundStyle(Color.dttDark).multilineTextAlignment(.center)
        }
        .frame(maxWidth: .infinity)
    }
}

private struct InformationScreen: View {
    let openTransports: () -> Void
    let openPayments: () -> Void

    var body: some View {
        ScrollView {
            VStack(spacing: 15) {
                Text("Conoce nuestros servicios y opciones para tus compras")
                    .font(.system(size: 14))
                    .foregroundStyle(Color.dttMuted)
                    .multilineTextAlignment(.center)
                    .padding(.bottom, 8)
                infoCard(icon: "car.side.fill", title: "Transportes", detail: "Taxi, carga pesada y mudanzas", action: openTransports)
                infoCard(icon: "creditcard.fill", title: "Pagos y entregas", detail: "Métodos de pago, domicilios y recogida", action: openPayments)
                Text("Puedes consultar esta información antes de realizar tu pedido.")
                    .font(.system(size: 12))
                    .foregroundStyle(Color.dttMuted)
                    .multilineTextAlignment(.center)
                    .padding(.top, 6)
            }
            .padding(18)
        }
        .background(Color.dttBackground)
    }

    private func infoCard(icon: String, title: String, detail: String, action: @escaping () -> Void) -> some View {
        Button(action: action) {
            HStack(spacing: 15) {
                Image(systemName: icon)
                    .font(.system(size: 34))
                    .foregroundStyle(Color.dttBlue)
                    .frame(width: 76, height: 76)
                    .background(Color.dttSky, in: RoundedRectangle(cornerRadius: 17))
                VStack(alignment: .leading, spacing: 5) {
                    Text(title).font(.system(size: 16, weight: .bold)).foregroundStyle(Color.dttDark)
                    Text(detail).font(.system(size: 12)).foregroundStyle(Color.dttMuted)
                }
                Spacer()
                Image(systemName: "chevron.right").foregroundStyle(Color.dttBlue)
            }
            .padding(15)
            .background(Color.white, in: RoundedRectangle(cornerRadius: 20))
            .overlay(RoundedRectangle(cornerRadius: 20).stroke(Color.dttSky, lineWidth: 1))
        }
        .buttonStyle(.plain)
    }
}

private struct TaxiRequestScreen: View {
    @State private var origin = ""
    @State private var destination = ""
    @State private var transport = "Carro"
    @State private var people = "1"
    @State private var payment = "Efectivo"
    @State private var luggage = false
    @State private var pet = false
    @State private var notes = ""
    @State private var name = ""
    @State private var phone = ""
    @State private var alertMessage = ""
    @State private var showAlert = false

    private let blue = Color.dttBlue
    private let options = ["Carro", "Motocicleta", "Microbús", "Triciclo"]

    var body: some View {
        ScrollView {
            VStack(spacing: 14) {
                VStack(alignment: .leading, spacing: 9) {
                    Image(systemName: "car.side.fill")
                        .font(.system(size: 42))
                        .foregroundStyle(.white)
                    Text("🚕  TU VIAJE COMIENZA AQUÍ")
                        .font(.system(size: 11, weight: .bold))
                        .tracking(1)
                        .foregroundStyle(Color.white.opacity(0.85))
                    Text("Solicita tu taxi")
                        .font(.system(size: 26, weight: .bold))
                        .foregroundStyle(.white)
                    Text("Cuéntanos dónde te recogemos y a dónde vas. Revisaremos tu solicitud contigo por WhatsApp.")
                        .font(.system(size: 13))
                        .foregroundStyle(.white.opacity(0.92))
                }
                .frame(maxWidth: .infinity, alignment: .leading)
                .padding(20)
                .background(LinearGradient(colors: [Color.dttDark, blue], startPoint: .leading, endPoint: .trailing), in: RoundedRectangle(cornerRadius: 20))

                formCard("📍  Ruta del viaje", subtitle: "Indica las direcciones con el mayor detalle posible.") {
                    field("Origen *", placeholder: "Calle, número, entre calles, reparto y municipio", text: $origin)
                    field("Destino *", placeholder: "¿A dónde te llevamos?", text: $destination)
                }
                formCard("🚘  Detalles del viaje") {
                    picker("Tipo de transporte *", selection: $transport, values: options)
                    field("Cantidad de personas *", placeholder: "Ej. 2", text: $people, keyboard: .numberPad)
                    picker("Método de pago *", selection: $payment, values: ["Efectivo", "Transferencia"])
                    Toggle("Viajo con equipaje", isOn: $luggage).tint(blue)
                    Toggle("Viajo con mascota", isOn: $pet).tint(blue)
                    field("Notas o indicaciones", placeholder: "Ej. Llevo una maleta grande…", text: $notes, multiline: true)
                }
                formCard("👤  Datos de contacto", subtitle: "Necesitamos estos datos para confirmar tu viaje.") {
                    field("Nombre *", placeholder: "Tu nombre", text: $name)
                    field("Teléfono *", placeholder: "Ej. +53 5XXXXXXX", text: $phone, keyboard: .phonePad)
                }
                Text("Al continuar se abrirá WhatsApp con los datos del viaje. Revisa el mensaje y pulsa Enviar para completar la solicitud.")
                    .font(.system(size: 12))
                    .foregroundStyle(Color.dttMuted)
                Button(action: sendRequest) {
                    Text("ENVIAR SOLICITUD POR WHATSAPP  ›")
                        .font(.system(size: 14, weight: .bold))
                        .foregroundStyle(.white)
                        .frame(maxWidth: .infinity, minHeight: 54)
                        .background(blue, in: RoundedRectangle(cornerRadius: 14))
                }
                Text("El precio y la disponibilidad se confirman contigo por WhatsApp.")
                    .font(.system(size: 11))
                    .foregroundStyle(Color.dttMuted)
            }
            .padding(16)
        }
        .background(Color.dttBackground)
        .alert("Solicitud de taxi", isPresented: $showAlert) {
            Button("Aceptar", role: .cancel) {}
        } message: { Text(alertMessage) }
    }

    private func formCard<Content: View>(_ title: String, subtitle: String? = nil, @ViewBuilder content: () -> Content) -> some View {
        VStack(alignment: .leading, spacing: 12) {
            Text(title).font(.system(size: 17, weight: .bold)).foregroundStyle(Color.dttDark)
            if let subtitle { Text(subtitle).font(.system(size: 12)).foregroundStyle(Color.dttMuted) }
            content()
        }
        .padding(16)
        .frame(maxWidth: .infinity, alignment: .leading)
        .background(.white, in: RoundedRectangle(cornerRadius: 17))
        .overlay(RoundedRectangle(cornerRadius: 17).stroke(Color(red: 227/255, green: 233/255, blue: 242/255), lineWidth: 1))
    }

    private func field(_ title: String, placeholder: String, text: Binding<String>, keyboard: UIKeyboardType = .default, multiline: Bool = false) -> some View {
        VStack(alignment: .leading, spacing: 6) {
            Text(title).font(.system(size: 13, weight: .semibold)).foregroundStyle(Color.dttInk)
            if multiline {
                TextEditor(text: text)
                    .frame(minHeight: 85)
                    .padding(5)
                    .background(Color.dttBackground, in: RoundedRectangle(cornerRadius: 11))
                    .overlay(RoundedRectangle(cornerRadius: 11).stroke(Color.dttSky, lineWidth: 1))
            } else {
                TextField(placeholder, text: text)
                    .keyboardType(keyboard)
                    .textInputAutocapitalization(keyboard == .default ? .sentences : .never)
                    .padding(13)
                    .frame(minHeight: 48)
                    .background(Color.dttBackground, in: RoundedRectangle(cornerRadius: 11))
                    .overlay(RoundedRectangle(cornerRadius: 11).stroke(Color.dttSky, lineWidth: 1))
            }
        }
    }

    private func picker(_ title: String, selection: Binding<String>, values: [String]) -> some View {
        VStack(alignment: .leading, spacing: 6) {
            Text(title).font(.system(size: 13, weight: .semibold)).foregroundStyle(Color.dttInk)
            Picker(title, selection: selection) {
                ForEach(values, id: \.self) { Text($0).tag($0) }
            }
            .pickerStyle(.menu)
            .frame(maxWidth: .infinity, alignment: .leading)
            .padding(.horizontal, 8)
            .frame(minHeight: 46)
            .background(Color.dttBackground, in: RoundedRectangle(cornerRadius: 11))
        }
    }

    private func sendRequest() {
        let count = Int(people) ?? 0
        guard !origin.trimmingCharacters(in: .whitespacesAndNewlines).isEmpty else { return fail("Indica el origen.") }
        guard !destination.trimmingCharacters(in: .whitespacesAndNewlines).isEmpty else { return fail("Indica el destino.") }
        guard (1...20).contains(count) else { return fail("Indica entre 1 y 20 personas.") }
        guard !name.trimmingCharacters(in: .whitespacesAndNewlines).isEmpty else { return fail("Escribe tu nombre.") }
        guard !phone.trimmingCharacters(in: .whitespacesAndNewlines).isEmpty else { return fail("Escribe un teléfono de contacto.") }

        let message = """
        🚕 *SOLICITUD DE TAXI — DE TODO UN TIN*

        *RUTA*
        📍 Origen: \(origin)
        📍 Destino: \(destination)

        *DETALLES DEL VIAJE*
        🚕 Transporte: \(transport)
        👩🏻‍🦰 Personas: \(count)
        💳 Pago: \(payment)
        🧳 Equipaje: \(luggage ? "Sí" : "No")
        🐾 Mascota: \(pet ? "Sí" : "No")
        \(notes.isEmpty ? "" : "📝 Notas: \(notes)")

        *CONTACTO*
        Nombre: \(name)
        Teléfono: \(phone)

        Por favor, confirmar disponibilidad y precio del viaje.
        """
        guard let encoded = message.addingPercentEncoding(withAllowedCharacters: .urlQueryAllowed),
              let url = URL(string: "https://wa.me/5355133787?text=\(encoded)") else {
            return fail("No se pudo preparar el mensaje de WhatsApp.")
        }
        UIApplication.shared.open(url)
    }

    private func fail(_ message: String) {
        alertMessage = message
        showAlert = true
    }
}

private struct StoreWebScreen: UIViewRepresentable {
    let url: URL
    @Binding var cartCount: Int
    let route: (URL) -> Void

    func makeCoordinator() -> Coordinator { Coordinator(self) }

    func makeUIView(context: Context) -> WKWebView {
        let controller = WKUserContentController()
        let script = """
        (function() {
          function update() {
            try {
              var items = JSON.parse(localStorage.getItem('detodountin-cart') || '[]');
              var count = Array.isArray(items) ? items.reduce(function(total, item) {
                return total + Math.max(0, Number(item && item.quantity) || 0);
              }, 0) : 0;
              window.webkit.messageHandlers.cartCount.postMessage(count);
            } catch (e) { window.webkit.messageHandlers.cartCount.postMessage(0); }
          }
          var original = Storage.prototype.setItem;
          Storage.prototype.setItem = function(key, value) {
            original.call(this, key, value);
            if (key === 'detodountin-cart') update();
          };
          var remove = Storage.prototype.removeItem;
          Storage.prototype.removeItem = function(key) {
            remove.call(this, key);
            if (key === 'detodountin-cart') update();
          };
          var clear = Storage.prototype.clear;
          Storage.prototype.clear = function() {
            clear.call(this);
            update();
          };
          window.addEventListener('pageshow', update);
          document.addEventListener('visibilitychange', update);
          update();
        })();
        """
        controller.addUserScript(WKUserScript(source: script, injectionTime: .atDocumentEnd, forMainFrameOnly: true))
        controller.add(context.coordinator, name: "cartCount")
        let config = WKWebViewConfiguration()
        config.userContentController = controller
        let web = WKWebView(frame: .zero, configuration: config)
        web.navigationDelegate = context.coordinator
        web.scrollView.contentInsetAdjustmentBehavior = .never
        web.load(URLRequest(url: url))
        return web
    }

    func updateUIView(_ webView: WKWebView, context: Context) {
        if webView.url?.absoluteString != url.absoluteString {
            webView.load(URLRequest(url: url))
        }
        context.coordinator.parent = self
    }

    final class Coordinator: NSObject, WKNavigationDelegate, WKScriptMessageHandler {
        var parent: StoreWebScreen
        init(_ parent: StoreWebScreen) { self.parent = parent }

        func userContentController(_ userContentController: WKUserContentController, didReceive message: WKScriptMessage) {
            guard message.name == "cartCount", let count = message.body as? Int else { return }
            DispatchQueue.main.async { self.parent.cartCount = max(0, count) }
        }

        func webView(_ webView: WKWebView, decidePolicyFor navigationAction: WKNavigationAction, decisionHandler: @escaping (WKNavigationActionPolicy) -> Void) {
            guard navigationAction.navigationType == .linkActivated, let url = navigationAction.request.url else {
                decisionHandler(.allow); return
            }
            if url.host == "de-todo-un-tin.vercel.app" {
                let path = url.path
                if ["/taxi", "/carrito", "/pedido", "/transportes", "/informacion"].contains(path) {
                    parent.route(url)
                    decisionHandler(.cancel)
                    return
                }
            }
            decisionHandler(.allow)
        }
    }
}
