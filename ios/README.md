# De todo un Tin — iOS

Aplicación iOS nativa en SwiftUI con navegación inferior, inicio y formulario de taxi nativos. Catálogo, carrito, transportes y pagos/entregas se muestran en WKWebView para conservar la lógica comercial existente del sitio.

## Compilación de simulador

Requiere macOS y Xcode:

```bash
xcodebuild -project DeTodoUnTin.xcodeproj -scheme DeTodoUnTin -sdk iphonesimulator -configuration Debug -derivedDataPath build build
```

La compilación de simulador no es instalable en un iPhone físico. Para generar un IPA de distribución se necesita configurar firma, certificado y perfil de aprovisionamiento de Apple.
